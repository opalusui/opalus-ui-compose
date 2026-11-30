package io.github.opalusui

import androidx.compose.ui.unit.dp
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballDefaults
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballEvents
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballGroupState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class LiquidMetaballTest {

    @Test
    fun groupStateDefaultsAndTokensAreConsistent() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val state = LiquidMetaballGroupState(
            animationScope = scope,
            initialSpacing = 28.dp,
            initialColors = LiquidMetaballDefaults.colors(isDark = true),
            initialOptics = LiquidMetaballDefaults.optics(isDark = true, chromaticAberration = true),
            initialPhysics = LiquidMetaballDefaults.physics(bridgeStrength = 0.8f),
            initialEvents = LiquidMetaballEvents()
        )

        assertEquals(28.dp, state.spacing)
        assertEquals(0.8f, state.physics.bridgeStrength)
        assertEquals(0, state.activeDropletCount)
        assertEquals(0, state.clusterCount)
        assertEquals(0f, state.mergeProgress("a", "b"))
        assertFalse(state.isMerged("a", "b"))
    }
}
