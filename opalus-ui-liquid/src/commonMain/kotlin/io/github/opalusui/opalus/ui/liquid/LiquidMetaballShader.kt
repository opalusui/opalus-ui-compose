package io.github.opalusui.opalus.ui.liquid

import androidx.compose.ui.graphics.Color
import com.kyant.backdrop.RuntimeShader
import kotlin.math.cos
import kotlin.math.sin

internal object LiquidMetaballShader {

    const val MAX_DROPLETS = 8
    const val BACKDROP_SHADER_KEY = "OpalusLiquidMetaballBackdropV1"
    const val STANDALONE_SHADER_KEY = "OpalusLiquidMetaballStandaloneV1"

    private const val COMMON_UNIFORMS_AND_SDF = """
const int MAX_DROPLETS = 8;

uniform float2 uClusterOrigin;
uniform float4 uRects[8];
uniform float4 uRadii[8];
uniform float4 uParams[8];
uniform float4 uTints[8];
uniform float4 uBridgeLo[8];
uniform float4 uBridgeHi[8];
uniform float uCount;
uniform float uSmoothK;
uniform float uBreakGap;
uniform float uOverlapDamping;

uniform float4 uSurfaceColor;
uniform float4 uBorderColor;
uniform float4 uHighlightColor;
uniform float4 uShadowColor;
uniform float4 uInnerShadowColor;
uniform float4 uOptics;
uniform float4 uHighlightParams;
uniform float4 uShadowParams;
uniform float uChromaticAberration;
uniform float uAdaptiveLuminance;

float radiusAt(float2 p, float4 radii) {
    if (p.x >= 0.0) {
        return (p.y <= 0.0) ? radii.y : radii.z;
    } else {
        return (p.y <= 0.0) ? radii.x : radii.w;
    }
}

float sdRoundedBox(float2 p, float2 halfSize, float4 radii, float curvature) {
    float maxR = min(halfSize.x, halfSize.y);
    float r = clamp(radiusAt(p, radii), 0.0, maxR);
    float2 q = abs(p) - (halfSize - float2(r));
    float sd = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
    if (curvature > 0.01 && halfSize.x > halfSize.y) {
        float nx = clamp(p.x / max(halfSize.x, 1.0), -1.0, 1.0);
        sd -= curvature * (1.0 - nx * nx) * 0.45;
    }
    return sd;
}

float pairEdgeGap(float4 rA, float4 radA, float4 rB, float4 radB) {
    float dx = abs(rA.x - rB.x);
    float dy = abs(rA.y - rB.y);
    float halfW = rA.z + rB.z;
    float halfH = rA.w + rB.w;
    float avgRa = (radA.x + radA.y + radA.z + radA.w) * 0.25;
    float avgRb = (radB.x + radB.y + radB.z + radB.w) * 0.25;
    float cornerComp = min(avgRa, min(rA.z, rA.w)) + min(avgRb, min(rB.z, rB.w));
    float qx = max(dx - (halfW - cornerComp), 0.0);
    float qy = max(dy - (halfH - cornerComp), 0.0);
    if (qx > 0.0 && qy > 0.0) {
        return length(float2(qx, qy)) - cornerComp;
    }
    return max(dx - halfW, dy - halfH);
}

float pickWeight(float4 lo, float4 hi, int idx) {
    if (idx == 0) return lo.x;
    if (idx == 1) return lo.y;
    if (idx == 2) return lo.z;
    if (idx == 3) return lo.w;
    if (idx == 4) return hi.x;
    if (idx == 5) return hi.y;
    if (idx == 6) return hi.z;
    return hi.w;
}

float sminCubic(float a, float b, float k) {
    if (k <= 0.05) return min(a, b);
    float h = max(k - abs(a - b), 0.0) / k;
    return min(a, b) - (k / 6.0) * h * h * h;
}

float computePairK(
    float4 rA, float4 radA, float smoothA,
    float4 rB, float4 radB, float smoothB,
    float bridgeW, float kContact
) {
    if (bridgeW <= 0.001) return 0.0;
    float pairGap = pairEdgeGap(rA, radA, rB, radB);
    float minSpan = 2.0 * min(min(rA.z, rA.w), min(rB.z, rB.w));
    float overlapDepth = (pairGap < 0.0) ? clamp(-pairGap / max(minSpan, 1.0), 0.0, 1.0) : 0.0;
    float nestDamp = 1.0 - uOverlapDamping * smoothstep(0.35, 0.90, overlapDepth);

    float effGap = clamp(pairGap, 0.0, uBreakGap);
    float tGap = (uBreakGap > 0.5) ? clamp(effGap / uBreakGap, 0.0, 1.0) : 0.0;
    float overGap = clamp(pairGap - uBreakGap, 0.0, uBreakGap * 0.85);
    float kBreak = uBreakGap * 3.12 + 4.0 + overGap * 1.35;
    float baseK = mix(kContact, max(kContact, kBreak), tGap) * sqrt(max(smoothA * smoothB, 0.0001));
    return baseK * nestDamp * sqrt(clamp(bridgeW, 0.0, 1.1));
}

float evalMetaballSd(float2 p) {
    float d[8];
    float minSd = 1e6;

    for (int i = 0; i < MAX_DROPLETS; i++) {
        if (float(i) >= uCount) {
            d[i] = 1e6;
            break;
        }
        float4 rect = uRects[i];
        float4 radii = uRadii[i];
        float4 prm = uParams[i];
        float alphaFade = (1.0 - clamp(prm.x, 0.0, 1.0)) * min(rect.z, rect.w) * 0.45;
        float sd = sdRoundedBox(p - rect.xy, rect.zw, radii, prm.z) + alphaFade;
        d[i] = sd;
        if (sd < minSd) {
            minSd = sd;
        }
    }

    if (uCount <= 1.5 || uSmoothK <= 0.001) {
        return minSd;
    }

    float kContact = max(uSmoothK, 0.001);

    if (uCount <= 2.5) {
        float k01 = computePairK(
            uRects[0], uRadii[0], uParams[0].y,
            uRects[1], uRadii[1], uParams[1].y,
            uBridgeLo[0].y, kContact
        );
        return sminCubic(d[0], d[1], k01);
    }

    float acc = d[0];
    for (int i = 1; i < MAX_DROPLETS; i++) {
        if (float(i) >= uCount) break;
        float4 rectI = uRects[i];
        float4 radI = uRadii[i];
        float smoothI = uParams[i].y;
        float4 wLoI = uBridgeLo[i];
        float4 wHiI = uBridgeHi[i];

        float minPrevD = 1e6;
        for (int j = 0; j < MAX_DROPLETS; j++) {
            if (j >= i) break;
            if (d[j] < minPrevD) minPrevD = d[j];
        }

        float sumWK = 0.0;
        float sumW = 0.0;
        for (int j = 0; j < MAX_DROPLETS; j++) {
            if (j >= i) break;
            float wij = pickWeight(wLoI, wHiI, j);
            float kji = computePairK(
                uRects[j], uRadii[j], uParams[j].y,
                rectI, radI, smoothI,
                wij, kContact
            );
            float wProx = exp(-max(d[j] - minPrevD, 0.0) / 8.0);
            sumWK += wProx * kji;
            sumW += wProx;
        }
        float ki = (sumW > 1e-5) ? (sumWK / sumW) : 0.0;
        acc = sminCubic(acc, d[i], ki);
    }

    return acc;
}

float4 evalBlendedSurfaceColor(float2 p) {
    if (uCount <= 1.5 || uSmoothK <= 0.001) {
        if (uParams[0].w > 0.5) {
            return uTints[0];
        }
        return uSurfaceColor;
    }

    float d[8];
    float minSd = 1e6;
    float clusterMaxW = 0.0;
    for (int i = 0; i < MAX_DROPLETS; i++) {
        if (float(i) >= uCount) {
            d[i] = 1e6;
            break;
        }
        float4 rect = uRects[i];
        float sd = sdRoundedBox(p - rect.xy, rect.zw, uRadii[i], uParams[i].z);
        d[i] = sd;
        if (sd < minSd) minSd = sd;

        float4 wLo = uBridgeLo[i];
        float4 wHi = uBridgeHi[i];
        for (int j = 0; j < MAX_DROPLETS; j++) {
            if (float(j) >= uCount) break;
            if (j == i) continue;
            clusterMaxW = max(clusterMaxW, pickWeight(wLo, wHi, j));
        }
    }

    float sigma = max(max(uSmoothK * 0.55, uBreakGap * 0.60) * clamp(clusterMaxW, 0.05, 1.0), 1.0);
    float4 accColor = float4(0.0);
    float totalW = 0.0;
    for (int i = 0; i < MAX_DROPLETS; i++) {
        if (float(i) >= uCount) break;
        float diff = max(d[i] - minSd, 0.0);
        if (diff < sigma * 6.5) {
            float4 prm = uParams[i];
            float w = exp(-diff / sigma) * clamp(prm.x, 0.05, 1.0);
            float4 c = (prm.w > 0.5) ? uTints[i] : uSurfaceColor;
            accColor += c * w;
            totalW += w;
        }
    }
    return (totalW > 0.0001) ? (accColor / totalW) : uSurfaceColor;
}
"""

    private const val LIGHTING_AND_COMPOSITE_TAIL = """
    // 外部投影 (基于位移后整体融球 SDF 解析衰减)
    float shadowR = max(uShadowParams.x, 0.001);
    float shadowSd = evalMetaballSd(p - uShadowParams.yz);
    float shFalloff = 1.0 - smoothstep(-shadowR * 0.35, shadowR, shadowSd);
    float shAlpha = uShadowColor.a * shFalloff * shFalloff;
    float4 shadowPremul = float4(uShadowColor.rgb * shAlpha, shAlpha);

    if (sd > 1.0) {
        return half4(shadowPremul);
    }

    // 4-tap 有限差分法线与梯度模长距离校正，消除液桥鞍点处高光/描边向内三角形白尖与折射撕裂
    float eps = 0.75;
    float sdX1 = evalMetaballSd(p + float2(eps, 0.0));
    float sdX0 = evalMetaballSd(p - float2(eps, 0.0));
    float sdY1 = evalMetaballSd(p + float2(0.0, eps));
    float sdY0 = evalMetaballSd(p - float2(0.0, eps));
    float2 rawGrad = float2(sdX1 - sdX0, sdY1 - sdY0) / (2.0 * eps);
    float gradLen = length(rawGrad);

    float distPx = sd / clamp(gradLen, 0.25, 1.25);
    float bodyMask = smoothstep(0.75, -0.75, distPx);
    if (bodyMask <= 0.001) {
        return half4(shadowPremul);
    }

    float2 smoothNormal = rawGrad / max(gradLen, 0.45);

    float4 surfCol = evalBlendedSurfaceColor(p);
    float3 glassRgb = float3(0.0);
    float glassA = 0.0;
    """

    val BACKDROP_SHADER_STRING = """
uniform shader content;
$COMMON_UNIFORMS_AND_SDF

float4 sampleRefractedBackdrop(float2 coord, float distPx, float2 smoothNormal) {
    float refractH = uOptics.x;
    float refractAmt = uOptics.y;
    float depthEff = uOptics.z;

    if (refractH <= 0.01 || refractAmt <= 0.01 || -distPx >= refractH) {
        return float4(content.eval(coord));
    }

    float clampedSd = min(distPx, 0.0);
    float normDist = clamp(1.0 - (-clampedSd / refractH), 0.0, 1.0);
    float d = (1.0 - sqrt(max(1.0 - normDist * normDist, 0.0))) * refractAmt;
    float2 dir = smoothNormal * (1.0 + depthEff * 0.20);
    float2 refractedCoord = coord - d * dir;

    if (uChromaticAberration <= 0.001) {
        return float4(content.eval(refractedCoord));
    }

    float2 disp = dir * d * uChromaticAberration * 0.35;
    float4 rCol = float4(content.eval(refractedCoord + disp));
    float4 gCol = float4(content.eval(refractedCoord));
    float4 bCol = float4(content.eval(refractedCoord - disp));
    return float4(rCol.r, gCol.g, bCol.b, (rCol.a + gCol.a + bCol.a) / 3.0);
}

half4 main(float2 coord) {
    float2 p = coord + uClusterOrigin;
    float sd = evalMetaballSd(p);

    float maxShadowExt = uShadowParams.x + length(uShadowParams.yz) + 2.0;
    if (sd > maxShadowExt) {
        return half4(0.0);
    }

$LIGHTING_AND_COMPOSITE_TAIL

    float4 bg = sampleRefractedBackdrop(coord, distPx, smoothNormal);
    float lightAdapt = 0.0;
    if (uAdaptiveLuminance > 0.5 && bg.a > 0.001) {
        float3 bgStraight = clamp(bg.rgb / max(bg.a, 0.001), 0.0, 1.0);
        float bgLuma = dot(bgStraight, float3(0.2126, 0.7152, 0.0722));
        // Vibrancy: 还原 AndroidLiquidGlass vibrancy() 色彩鲜活度
        bgStraight = clamp(mix(float3(bgLuma), bgStraight, 1.35), 0.0, 1.0);
        bg.rgb = bgStraight * bg.a;

        // 明暗自适应表面与对比度插值（保留彩色 tint 本色，仅自适应中性液态玻璃）
        lightAdapt = smoothstep(0.32, 0.72, bgLuma) * bg.a;
        float chroma = max(surfCol.r, max(surfCol.g, surfCol.b)) - min(surfCol.r, min(surfCol.g, surfCol.b));
        float neutralMask = 1.0 - smoothstep(0.06, 0.20, chroma);
        float3 adaptiveSurf = mix(float3(0.11, 0.12, 0.14), float3(0.96, 0.97, 0.99), lightAdapt);
        surfCol.rgb = mix(surfCol.rgb, adaptiveSurf, neutralMask * 0.58);
    }

    float sA = surfCol.a;
    glassRgb = bg.rgb * (1.0 - sA) + surfCol.rgb * sA;
    glassA = bg.a * (1.0 - sA) + sA;

    // 内阴影：在玻璃边缘内侧形成立体曲率凹陷深度感
    float innerR = uShadowParams.w;
    if (innerR > 0.01 && uInnerShadowColor.a > 0.001) {
        float innerT = clamp(1.0 - (-min(distPx, 0.0) / innerR), 0.0, 1.0);
        float inAmt = clamp(uInnerShadowColor.a * innerT * innerT, 0.0, 1.0);
        glassRgb = glassRgb * (1.0 - inAmt) + uInnerShadowColor.rgb * inAmt * glassA;
    }

    // 统一边缘镜面高光 (沿着融合后的完整曲面法线顺滑流淌，亮背景自动柔化眩光)
    float hlWidth = max(uHighlightParams.w, 0.5);
    float rimMask = smoothstep(hlWidth, 0.0, abs(distPx + hlWidth * 0.32));
    float2 lightDir = uHighlightParams.xy;
    float ndl = dot(smoothNormal, lightDir);
    float spec = pow(clamp(abs(ndl), 0.0, 1.0), uHighlightParams.z) * (0.32 + 0.68 * step(0.0, ndl));
    float hlGain = mix(1.0, 0.72, lightAdapt);
    float hlAmt = clamp(uHighlightColor.a * hlGain * spec * rimMask, 0.0, 1.0);
    glassRgb = glassRgb * (1.0 - hlAmt * 0.25) + uHighlightColor.rgb * hlAmt;
    glassA = clamp(glassA + hlAmt * (1.0 - glassA), 0.0, 1.0);

    // 精细外圈玻璃描边（亮背景自动增强冷深描边对比度）
    float borderW = uOptics.w;
    if (borderW > 0.01 && uBorderColor.a > 0.001) {
        float bMask = smoothstep(borderW, 0.0, abs(distPx + borderW * 0.45));
        float3 borderRgb = mix(uBorderColor.rgb, float3(0.08, 0.10, 0.14), lightAdapt * 0.45);
        float borderAlpha = clamp(uBorderColor.a * mix(1.0, 1.25, lightAdapt), 0.0, 1.0);
        float bAmt = clamp(borderAlpha * bMask, 0.0, 1.0);
        glassRgb = glassRgb * (1.0 - bAmt) + borderRgb * bAmt;
        glassA = clamp(glassA + bAmt * (1.0 - glassA), 0.0, 1.0);
    }

    glassRgb = min(glassRgb, float3(glassA));
    float4 bodyPremul = float4(glassRgb, glassA) * bodyMask;
    return half4(bodyPremul + shadowPremul * (1.0 - bodyMask));
}
"""

    val STANDALONE_SHADER_STRING = """
$COMMON_UNIFORMS_AND_SDF

half4 main(float2 coord) {
    float2 p = coord + uClusterOrigin;
    float sd = evalMetaballSd(p);

    float maxShadowExt = uShadowParams.x + length(uShadowParams.yz) + 2.0;
    if (sd > maxShadowExt) {
        return half4(0.0);
    }

$LIGHTING_AND_COMPOSITE_TAIL

    float sA = surfCol.a;
    glassRgb = surfCol.rgb * sA;
    glassA = sA;

    float innerR = uShadowParams.w;
    if (innerR > 0.01 && uInnerShadowColor.a > 0.001) {
        float innerT = clamp(1.0 - (-min(distPx, 0.0) / innerR), 0.0, 1.0);
        float inAmt = clamp(uInnerShadowColor.a * innerT * innerT, 0.0, 1.0);
        glassRgb = glassRgb * (1.0 - inAmt) + uInnerShadowColor.rgb * inAmt * glassA;
    }

    float hlWidth = max(uHighlightParams.w, 0.5);
    float rimMask = smoothstep(hlWidth, 0.0, abs(distPx + hlWidth * 0.32));
    float2 lightDir = uHighlightParams.xy;
    float ndl = dot(smoothNormal, lightDir);
    float spec = pow(clamp(abs(ndl), 0.0, 1.0), uHighlightParams.z) * (0.32 + 0.68 * step(0.0, ndl));
    float hlAmt = clamp(uHighlightColor.a * spec * rimMask, 0.0, 1.0);
    glassRgb = glassRgb * (1.0 - hlAmt * 0.25) + uHighlightColor.rgb * hlAmt;
    glassA = clamp(glassA + hlAmt * (1.0 - glassA), 0.0, 1.0);

    float borderW = uOptics.w;
    if (borderW > 0.01 && uBorderColor.a > 0.001) {
        float bMask = smoothstep(borderW, 0.0, abs(distPx + borderW * 0.45));
        float bAmt = clamp(uBorderColor.a * bMask, 0.0, 1.0);
        glassRgb = glassRgb * (1.0 - bAmt) + uBorderColor.rgb * bAmt;
        glassA = clamp(glassA + bAmt * (1.0 - glassA), 0.0, 1.0);
    }

    glassRgb = min(glassRgb, float3(glassA));
    float4 bodyPremul = float4(glassRgb, glassA) * bodyMask;
    return half4(bodyPremul + shadowPremul * (1.0 - bodyMask));
}
"""

    private fun RuntimeShader.setStraightColorUniform(name: String, color: Color) {
        val srgb = color.convert(androidx.compose.ui.graphics.colorspace.ColorSpaces.Srgb)
        setFloatUniform(name, srgb.red, srgb.green, srgb.blue, srgb.alpha)
    }

    fun bindUniforms(
        shader: RuntimeShader,
        clusterOriginX: Float,
        clusterOriginY: Float,
        rectsBuffer: FloatArray,
        radiiBuffer: FloatArray,
        paramsBuffer: FloatArray,
        tintsBuffer: FloatArray,
        bridgeLoBuffer: FloatArray,
        bridgeHiBuffer: FloatArray,
        count: Int,
        smoothKPx: Float,
        breakGapPx: Float,
        overlapDamping: Float,
        colors: LiquidMetaballColors,
        optics: LiquidMetaballOptics,
        densityPx: Float
    ) {
        shader.setFloatUniform("uClusterOrigin", clusterOriginX, clusterOriginY)
        shader.setFloatUniform("uRects", rectsBuffer)
        shader.setFloatUniform("uRadii", radiiBuffer)
        shader.setFloatUniform("uParams", paramsBuffer)
        shader.setFloatUniform("uTints", tintsBuffer)
        shader.setFloatUniform("uBridgeLo", bridgeLoBuffer)
        shader.setFloatUniform("uBridgeHi", bridgeHiBuffer)
        shader.setFloatUniform("uCount", count.toFloat())
        shader.setFloatUniform("uSmoothK", smoothKPx)
        shader.setFloatUniform("uBreakGap", breakGapPx.coerceAtLeast(0f))
        shader.setFloatUniform("uOverlapDamping", overlapDamping.coerceIn(0f, 1f))

        shader.setStraightColorUniform("uSurfaceColor", colors.surfaceColor)
        shader.setStraightColorUniform("uBorderColor", colors.borderColor)
        shader.setStraightColorUniform(
            "uHighlightColor",
            colors.highlightColor.copy(alpha = optics.highlightAlpha.coerceIn(0f, 1f))
        )
        shader.setStraightColorUniform(
            "uShadowColor",
            colors.shadowColor.copy(alpha = optics.shadowAlpha.coerceIn(0f, 1f))
        )
        shader.setStraightColorUniform(
            "uInnerShadowColor",
            colors.innerShadowColor.copy(alpha = optics.innerShadowAlpha.coerceIn(0f, 1f))
        )

        shader.setFloatUniform(
            "uOptics",
            optics.refractionHeight.value * densityPx,
            optics.refractionAmount.value * densityPx,
            optics.depthEffect,
            optics.borderWidth.value * densityPx
        )

        val rad = optics.highlightAngleDegrees * (kotlin.math.PI.toFloat() / 180f)
        shader.setFloatUniform(
            "uHighlightParams",
            cos(rad),
            sin(rad),
            optics.highlightFalloff.coerceAtLeast(0.5f),
            optics.highlightWidth.value * densityPx
        )

        shader.setFloatUniform(
            "uShadowParams",
            optics.shadowRadius.value * densityPx,
            0f,
            optics.shadowOffsetY.value * densityPx,
            optics.innerShadowRadius.value * densityPx
        )

        shader.setFloatUniform(
            "uChromaticAberration",
            if (optics.chromaticAberration) optics.chromaticAberrationAmount else 0f
        )
        shader.setFloatUniform(
            "uAdaptiveLuminance",
            if (optics.adaptiveLuminance) 1f else 0f
        )
    }
}
