import prose from './prose-translations.json' with { type: 'json' };
import {parameterDescription} from './parameter-descriptions.mjs';
import {catalog,componentLabels,sectionMeta} from './catalog.mjs';
import {sectionOverviews} from './section-overviews.mjs';
import {guidesPart1} from './guides-part1.mjs';
import {guidesPart2} from './guides-part2.mjs';
import {guidesPart3} from './guides-part3.mjs';
import {readFileSync,writeFileSync as writeFileSyncRaw,mkdirSync,existsSync,readdirSync,unlinkSync} from 'node:fs';
const componentGuides = { ...guidesPart1, ...guidesPart2, ...guidesPart3 };
for (const entry of catalog) {
  if (!componentGuides[entry.key]) throw Error('Missing component guide: ' + entry.key);
}
for (const sec of sectionMeta) {
  if (!sectionOverviews[sec.slug]) throw Error('Missing section overview: ' + sec.slug);
}
import {resolve,dirname} from 'node:path';
import {fileURLToPath} from 'node:url';
const site=dirname(fileURLToPath(import.meta.url));
const writePause = new Int32Array(new SharedArrayBuffer(4));
function writeFileSync(path, content) {
  for (let attempt = 0; ; attempt++) {
    try { return writeFileSyncRaw(path, content); }
    catch (error) {
      if (attempt >= 5) throw error;
      Atomics.wait(writePause, 0, 0, 40 * (attempt + 1));
    }
  }
}
const input=readFileSync(resolve(site,'../docs/build/public-api.tsv'),'utf8');
const groups=new Map();
let file,pkg,item;
const slug=name=>name.replace(/([a-z0-9])([A-Z])/g,'$1-$2').replaceAll('.','-').toLowerCase();
for(const line of input.split(/\r?\n/).filter(Boolean)) {
  const [tag,...fields]=line.split('\t').map(x=>Buffer.from(x,'base64').toString());
  if(tag==='F'){[file,pkg]=fields;continue;}
  if(tag==='P'){item.params.push(fields);continue;}
  const [owner,name,kind,receiver,sig,doc,num]=fields;
  const key=owner.split('.')[0] || (receiver?`${receiver}.${name}`:name);
  if(!groups.has(key)) groups.set(key,{key,rows:[],file,pkg,path:`${kind==='fun' && /^[A-Z]/.test(name) && !receiver?'components':'api'}/${slug(key)}`});
  item={owner,name,kind,sig,doc,file,num,params:[]};
  groups.get(key).rows.push(item);
}
const all=catalog.map(({key,swift,extension,parts})=>{ const members=[key,...parts].map(name=>{if(!groups.has(name))throw Error('Unknown API: '+name);return groups.get(name)}); return {...members[0],swift,extension,members,extraMembers:[]}; });
if(!all.length || new Set(all.map(g=>g.path)).size!==all.length) throw Error('Empty API or conflicting slugs');
const headingId=label=>label.toLowerCase().replace(/[^a-z0-9\s-]/g,'').replace(/\s+/g,'-');
const topComponentKeys=new Set(all.map(g=>g.key));
for(const group of all){
  const ownKeys=new Set(group.members.map(m=>m.key));
  const scan=txt=>{
    if(!txt) return;
    for(const match of txt.matchAll(/\b([A-Za-z_][A-Za-z0-9_]*)\b/g)){
      const sym=match[1];
      if(groups.has(sym)&&!ownKeys.has(sym)&&!topComponentKeys.has(sym)){
        ownKeys.add(sym);
        group.extraMembers.push(groups.get(sym));
      }
    }
  };
  for(const r of group.members.flatMap(m=>m.rows)){
    scan(r.sig);
    for(const [,type,value] of r.params){
      scan(type);
      scan(value);
    }
  }
}
const globalTargets=new Map();
const registerTarget=(map,symbol,target)=>{ if(!map.has(symbol)) map.set(symbol,target); };
for(const group of all){
  const pageSlug=group.path.split('/').pop();
  for(const m of group.members){
    registerTarget(globalTargets,m.key,{slug:pageSlug,id:headingId(m.key)});
    for(const r of m.rows){
      const baseLabel=r.owner?`${r.owner}.${r.name}`:r.name;
      registerTarget(globalTargets,baseLabel,{slug:pageSlug,id:headingId(baseLabel)});
    }
  }
}
for(const group of all){
  const pageSlug=group.path.split('/').pop();
  for(const m of group.extraMembers){
    registerTarget(globalTargets,m.key,{slug:pageSlug,id:headingId(m.key)});
    for(const r of m.rows){
      const baseLabel=r.owner?`${r.owner}.${r.name}`:r.name;
      registerTarget(globalTargets,baseLabel,{slug:pageSlug,id:headingId(baseLabel)});
    }
  }
}
const clean=s=>s.replace(/^\/\*\*|\*\/$/g,'').replace(/^\s*\* ?/gm,'').trim();
const escHtml=s=>s.replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('|','&#124;');
const html=s=>escHtml(s).replace(/\s+/g,' ');
const inlineHtml=s=>html(s).replace(/\*\*(.+?)\*\*/g,'<strong>$1</strong>').replace(/`([^`]+)`/g,'<code class="notranslate" translate="no" dir="ltr">$1</code>');
const code=s=>`<code class="notranslate" translate="no" dir="ltr">${html(s)}</code>`;
const addSoftBreaks=escaped=>escaped.replace(/(\.|, |\(| -&gt; )/g,'$1<wbr>');
const dedent=raw=>{
  const lines=raw.replace(/\r\n/g,'\n').split('\n');
  const indents=lines.slice(1).filter(l=>l.trim().length>0).map(l=>l.match(/^\s*/)[0].length);
  const minIndent=indents.length?Math.min(...indents):0;
  return lines.map((l,idx)=>idx===0?l.trim():(l.length>=minIndent?l.slice(minIndent):l.trimStart())).join('\n').trim();
};
const linkLine=(line,localTargets,currentSlug,allowSoftBreaks)=>{
  const tokenRe=/\b([A-Za-z_][A-Za-z0-9_]*(?:\.[A-Za-z_][A-Za-z0-9_]*)?)\b/g;
  const lookup=name=>{
    if(localTargets.has(name)) return '#'+localTargets.get(name);
    const target=globalTargets.get(name);
    if(target) return (target.slug===currentSlug?'#':`../${target.slug}/#`)+target.id;
    return null;
  };
  const fmt=s=>allowSoftBreaks?addSoftBreaks(escHtml(s)):escHtml(s);
  let out='',lastIndex=0;
  for(const match of line.matchAll(tokenRe)){
    const start=match.index??0;
    const token=match[0];
    out+=fmt(line.slice(lastIndex,start));
    const direct=lookup(token);
    if(direct){
      out+=`<a href="${direct}">${fmt(token)}</a>`;
    } else if(token.includes('.')){
      const dot=token.indexOf('.');
      const head=token.slice(0,dot);
      const tail=token.slice(dot);
      const headHref=lookup(head);
      out+=headHref?`<a href="${headHref}">${escHtml(head)}</a>${fmt(tail)}`:fmt(token);
    } else {
      out+=fmt(token);
    }
    lastIndex=start+token.length;
  }
  out+=fmt(line.slice(lastIndex));
  return out;
};
const linkedCode=(rawText,localTargets,currentSlug)=>{
  if(rawText.includes('\n')){
    const lines=dedent(rawText).split('\n').map(line=>{
      const lead=line.match(/^ +/)?.[0].length??0;
      const body=linkLine(line.slice(lead),localTargets,currentSlug,false);
      return '&nbsp;'.repeat(lead)+body;
    });
    return `<code class="notranslate opalus-code-multiline" translate="no" dir="ltr">${lines.join('<br>')}</code>`;
  }
  const normalized=rawText.replace(/\s+/g,' ').trim();
  return `<code class="notranslate" translate="no" dir="ltr">${linkLine(normalized,localTargets,currentSlug,true)}</code>`;
};
const marker='<!-- generated by generate-api.mjs -->';
const overviewMarker='<!-- generated overview by generate-api.mjs -->';
const demoRoot=resolve(site,'../docs/src/commonMain/kotlin/io/github/opalusui');
const demos=new Set(['LiveComposeDemo.kt','ComponentDemo.kt'].flatMap(file=>
  [...readFileSync(resolve(demoRoot,file),'utf8').matchAll(/"([a-zA-Z][a-zA-Z0-9]*)"\s*->/g)].map(m=>m[1])));
const aliases={LiquidButton:'button', LiquidStepper:'stepper', LiquidToggle:'toggle', LiquidSlider:'slider', LiquidSheet:'sheet', LiquidTheme:'LiquidTheme', LiquidTabBar:'LiquidTabItem'};
const surfaceDemoKeys=new Set([
  'LiquidAlert','LiquidConfirmationDialog','LiquidSheet','LiquidPopover',
  'LiquidMenu','LiquidColorPicker','LiquidDatePicker','LiquidPicker',
]);
const extraDemos={
  LiquidPopover:[
    {
      id:'LiquidPopoverSurfaceMorph',
      title:'Surface API Morph|Surface API Morph 展开|Surface API モーフ展開|Surface API 모프 열기|Morphing via l’API Surface|מורפינג דרך Surface API',
      iframeTitle:'LiquidPopover Surface API Morph',
    },
    {
      id:'LiquidPopoverMorph',
      title:'Morph from primary text trigger|主色文字触发 Morph 展开|プライマリテキストからのモーフ展開|프라이머리 텍스트 트리거 모프 열기|Morphing depuis un déclencheur texte principal|מורפינג מטריגר טקסט ראשי',
      iframeTitle:'LiquidPopover Morph',
    },
  ],
};
const missing=all.flatMap(g=>g.members).filter(g=>g.path.startsWith('components/')&&!demos.has(aliases[g.key]??g.key));
if(missing.length) throw Error('Missing Compose demo: '+missing.map(g=>g.key).join(', '));
const missingExtra=Object.values(extraDemos).flat().filter(e=>!demos.has(e.id));
if(missingExtra.length) throw Error('Missing extra Compose demo: '+missingExtra.map(e=>e.id).join(', '));
const locales = ['','zh','ja','ko','fr','he'];
const nonEnLocales = ['zh','ja','ko','fr','he'];
for(const [i,lang] of locales.entries()) {
  const t=s=>{
    const parts=s.split('|');
    if (parts[i] === undefined) throw Error(`Missing translation slot ${i} (${lang}) for: ${s}`);
    return parts[i];
  };
  const root=resolve(site,'src/content/docs',lang);
  const generated=new Set();
  // Generate 8 category overview pages per locale
  for (const sec of sectionMeta) {
    const ov = sectionOverviews[sec.slug];
    const target = resolve(root, 'components', sec.slug + '.md');
    generated.add(target);
    mkdirSync(dirname(target), { recursive: true });
    const secLabel = sec.labels[i];
    const pageTitle = i === 0
      ? `${secLabel} Overview`
      : i === 1
        ? `${secLabel}总览`
        : i === 2
          ? `${secLabel}概要`
          : i === 3
            ? `${secLabel} 개요`
            : i === 4
              ? `Aperçu : ${secLabel}`
              : `סקירה כללית: ${secLabel}`;
    const compHeading = t('Components|组件列表|コンポーネント一覧|컴포넌트 목록|Composants|רכיבים');
    const colComp = t('Component|组件|コンポーネント|컴포넌트|Composant|רכיב');
    const colSwift = t('SwiftUI|对应 SwiftUI|SwiftUI|SwiftUI|SwiftUI|מקביל ב-SwiftUI');
    const colDesc = t('Description|说明|説明|설명|Description|תיאור');
    const colUse = t('Use case|适用场景|用途|사용 사례|Cas d’usage|מקרה שימוש');
    const extBadge = t('Extension|扩展|拡張|확장|Extension|הרחבה');
    const cfgHeading = t('Configuration|配置|設定|구성|Configuration|תצורה');
    const reqHeading = t('Usage requirements|使用要求|使用要件|사용 요구 사항|Prérequis d’utilisation|דרישות שימוש');
    const rows = sec.entries.map(({ key, swift, extension, slug: compSlug }) => {
      const g = componentGuides[key];
      const swiftCell = extension ? `<span class="opalus-tag opalus-tag-ext">${extBadge}</span>` : `\`${swift}\``;
      return `[${key}](../${compSlug}/) | ${swiftCell} | ${g.shortDesc[i]} | ${g.useCase[i]}`;
    }).join('\n');
    const bullets = ov.requirements[i].map(b => `- ${b}`).join('\n');
    const overviewPage = [
      `---\ntitle: "${pageTitle.replaceAll('"', '\\"')}"\n---`,
      overviewMarker,
      ov.intro[i],
      `## ${compHeading}`,
      `${colComp} | ${colSwift} | ${colDesc} | ${colUse}\n---|---|---|---\n${rows}`,
      `---\n\n## ${cfgHeading}\n\n${ov.setup[i]}`,
      `---\n\n## ${reqHeading}\n\n${bullets}`,
    ].join('\n\n') + '\n';
    const prev = existsSync(target) ? readFileSync(target, 'utf8') : '';
    if (prev !== overviewPage) writeFileSync(target, overviewPage);
  }
  for(const group of all){
    const {key,path,swift,extension,members}=group;
    const guide = componentGuides[key];
    const target=resolve(root,path+'.md'); generated.add(target);
    mkdirSync(dirname(target),{recursive:true});
    const old=existsSync(target)?readFileSync(target,'utf8'):'';
    const localizedName=lang && componentLabels[key]?.[nonEnLocales.indexOf(lang)] || key;
    const pageTitle=lang ? `${localizedName} (${key})` : key;
    const counterpartLabel=extension
      ? t('Opalus extension|Opalus 扩展|Opalus 拡張|Opalus 확장|Extension Opalus|הרחבת Opalus')
      : t('SwiftUI counterpart|对应 SwiftUI|SwiftUI の対応 API|SwiftUI 대응 API|Équivalent SwiftUI|מקביל ב-SwiftUI');
    const swiftSuffix=extension?'':` · \`${swift}\``;
    const extTagLine = extension
      ? `<p class="opalus-page-badges"><span class="opalus-tag opalus-tag-ext">${t('Opalus Extension|Opalus 扩展|Opalus 拡張|Opalus 확장|Extension Opalus|הרחבת Opalus')}</span></p>\n\n`
      : '';
    const breakingMeta = {
      LiquidSheet: {
        anchor: 'liquid-sheet-is-presented',
        msg: 'The `visible` parameter was renamed to `isPresented` in **0.6.0**.|在 **0.6.0** 中，`visible` 参数已重命名为 `isPresented`。|**0.6.0** で `visible` パラメータは `isPresented` に変更されました。|**0.6.0**에서 `visible` 매개변수가 `isPresented`로 변경되었습니다.|Dans **0.6.0**, le paramètre `visible` a été renommé en `isPresented`.|בגרסה **0.6.0**, הפרמטר `visible` שונה לשם `isPresented`.'
      },
      LiquidAlert: {
        anchor: 'liquid-alert-is-presented',
        msg: 'The `visible` parameter was renamed to `isPresented` in **0.6.0**.|在 **0.6.0** 中，`visible` 参数已重命名为 `isPresented`。|**0.6.0** で `visible` パラメータは `isPresented` に変更されました。|**0.6.0**에서 `visible` 매개변수가 `isPresented`로 변경되었습니다.|Dans **0.6.0**, le paramètre `visible` a été renommé en `isPresented`.|בגרסה **0.6.0**, הפרמטר `visible` שונה לשם `isPresented`.'
      },
      LiquidConfirmationDialog: {
        anchor: 'liquid-confirmation-dialog-is-presented',
        msg: 'The `visible` parameter was renamed to `isPresented` in **0.6.0**.|在 **0.6.0** 中，`visible` 参数已重命名为 `isPresented`。|**0.6.0** で `visible` パラメータは `isPresented` に変更されました。|**0.6.0**에서 `visible` 매개변수가 `isPresented`로 변경되었습니다.|Dans **0.6.0**, le paramètre `visible` a été renommé en `isPresented`.|בגרסה **0.6.0**, הפרמטר `visible` שונה לשם `isPresented`.'
      },
      LiquidInspector: {
        anchor: 'liquid-inspector-is-presented',
        msg: 'The `visible` parameter was renamed to `isPresented` in **0.6.0**.|在 **0.6.0** 中，`visible` 参数已重命名为 `isPresented`。|**0.6.0** で `visible` パラメータは `isPresented` に変更されました。|**0.6.0**에서 `visible` 매개변수가 `isPresented`로 변경되었습니다.|Dans **0.6.0**, le paramètre `visible` a été renommé en `isPresented`.|בגרסה **0.6.0**, הפרמטר `visible` שונה לשם `isPresented`.'
      },
      LiquidColorPicker: {
        anchor: 'liquid-color-picker-supports-opacity',
        msg: 'The `supportsAlpha` parameter was renamed to `supportsOpacity` in **0.6.0**.|在 **0.6.0** 中，`supportsAlpha` 参数已重命名为 `supportsOpacity`。|**0.6.0** で `supportsAlpha` パラメータは `supportsOpacity` に変更されました。|**0.6.0**에서 `supportsAlpha` 매개변수가 `supportsOpacity`로 변경되었습니다.|Dans **0.6.0**, le paramètre `supportsAlpha` a été renommé en `supportsOpacity`.|בגרסה **0.6.0**, הפרמטר `supportsAlpha` שונה לשם `supportsOpacity`.'
      },
      LiquidNavigationBar: {
        anchor: 'liquid-navigation-bar-title-display-mode',
        msg: 'The `titleMode` parameter was renamed to `titleDisplayMode` in **0.6.0**.|在 **0.6.0** 中，`titleMode` 参数已重命名为 `titleDisplayMode`。|**0.6.0** で `titleMode` パラメータは `titleDisplayMode` に変更されました。|**0.6.0**에서 `titleMode` 매개변수가 `titleDisplayMode`로 변경되었습니다.|Dans **0.6.0**, le paramètre `titleMode` a été renommé en `titleDisplayMode`.|בגרסה **0.6.0**, הפרמטר `titleMode` שונה לשם `titleDisplayMode`.'
      }
    }[key];
    const breakingCallout = breakingMeta
      ? `:::caution[${t('Breaking Change · 0.6.0|破坏性改动 · 0.6.0|破壊的変更 · 0.6.0|호환성 깨짐 · 0.6.0|Changement majeur · 0.6.0|שינוי שובר תאימות · 0.6.0')}]\n${t(breakingMeta.msg)} [${t('See the 0.5.0 → 0.6.0 Migration Guide|查看 0.5.0 → 0.6.0 迁移指南|0.5.0 → 0.6.0 移行ガイドを見る|0.5.0 → 0.6.0 마이그레이션 가이드 보기|Consulter le guide de migration 0.5.0 → 0.6.0|צפה במדריך השדרוג 0.5.0 ← 0.6.0')}](/opalus-ui-compose/${lang ? lang + '/' : ''}migration/0.5-to-0.6/#${breakingMeta.anchor})\n:::\n\n`
      : '';
    const safePageTitle = lang === 'he' ? pageTitle.replace(/\(([A-Za-z][A-Za-z0-9_. /&-]*)\)/g, '(\u2066$1\u2069)') : pageTitle;
    let intro = `---\ntitle: "${safePageTitle.replaceAll('"', '\\"')}"\n---\n\n${extTagLine}${breakingCallout}${guide.summary[i]}`;
    if (path.startsWith('components/')) {
      const id = aliases[key] ?? key;
      const height=/DatePicker|ColorPicker|SplitView|Inspector|Sidebar/.test(key)?640:/Alert|Menu|Popover|ConfirmationDialog|Picker|Sheet/.test(key)?480:340;
      const hint={
        LiquidContextMenu:'Long press the label.|长按文字打开菜单。|ラベルを長押しします。|텍스트를 길게 누르세요.|Appuyez longuement sur le libellé.|לחץ לחיצה ארוכה על התווית.',
        LiquidSwipeActionsRow:'Swipe left to reveal the action.|向左滑动显示操作。|左にスワイプします。|왼쪽으로 미세요.|Balayez vers la gauche pour afficher l’action.|החלק שמאלה כדי לחשוף את הפעולה.',
        LiquidGlassPrewarm:'Prewarming runs behind the button.|预热在按钮背后运行，本身不可见。|ボタンの背後で事前準備を行います。|버튼 뒤에서 미리 준비합니다.|Le préchauffage s’exécute derrière le bouton.|החימום המוקדם פועל מאחורי הכפתור ואינו גלוי.',
        LiquidMetaballContainer:'Drag the slider to change the spacing.|拖动滑块改变间距。|スライダーで間隔を変えます。|슬라이더로 간격을 조절하세요.|Faites glisser le curseur pour modifier l’espacement.|גרור את המחוון כדי לשנות את הריווח.'
      }[key];
      const src=`${lang?'../../../':'../../'}compose/index.html?id=${id}${lang?'&amp;lang='+lang:''}`;
      const highlightsTitle = t('Key highlights|核心特性|主な特長|주요 특징|Points clés|מאפיינים עיקריים');
      const demoTitle=t('Live demo|交互演示|デモ|데모|Démo interactive|הדגמה אינטראקטיבית');
      const normalTitle=t('Declarative usage|声明式调用|宣言的な使い方|선언형 사용|Utilisation déclarative|שימוש דקלרטיבי');
      const surfaceTitle=t('Surface API usage|Surface API 调用|Surface API の使い方|Surface API 사용|Utilisation de l’API Surface|שימוש ב-Surface API');
      const usageTitle=t('Usage|用法示例|使い方|사용법|Exemple d’utilisation|דוגמת שימוש');
      const surfaceSrc=`${lang?'../../../':'../../'}compose/index.html?id=${key}Surface${lang?'&amp;lang='+lang:''}`;
      const bullets = guide.highlights[i].map(b => `- ${b}`).join('\n');
      const extraSections=(extraDemos[key]??[]).map(extra=>{
        const extraSrc=`${lang?'../../../':'../../'}compose/index.html?id=${extra.id}${lang?'&amp;lang='+lang:''}`;
        return `\n\n### ${t(extra.title)}\n\n<div class="compose-demo" style="height: ${height}px"><iframe src="${extraSrc}" title="${extra.iframeTitle}" loading="lazy"></iframe></div>`;
      }).join('');
      const demo=surfaceDemoKeys.has(key)
        ? `## ${demoTitle}\n\n${hint?t(hint)+'\n\n':''}### ${normalTitle}\n\n<div class="compose-demo" style="height: ${height}px"><iframe src="${src}" title="${key}" loading="lazy"></iframe></div>\n\n### ${surfaceTitle}\n\n<div class="compose-demo" style="height: ${height}px"><iframe src="${surfaceSrc}" title="${key} Surface API" loading="lazy"></iframe></div>${extraSections}`
        : `## ${demoTitle}\n\n${hint?t(hint)+'\n\n':''}<div class="compose-demo" style="height: ${height}px"><iframe src="${src}" title="${key}" loading="lazy"></iframe></div>${extraSections}`;
      intro += `\n\n## ${highlightsTitle}\n\n${bullets}\n\n${demo}\n\n## ${usageTitle}\n\n\u0060\u0060\u0060kotlin\n${guide.usage}\n\u0060\u0060\u0060`;
    }
    let page=intro+`\n\n${marker}\n\n**${counterpartLabel}**${swiftSuffix}\n\n## API · ${key}\n\n\`${group.file.split('/')[0]}\` · \`${group.pkg}\`\n\n`;
    const currentSlug=path.split('/').pop();
    const localTargets=new Map();
    for(const m of [...group.members,...group.extraMembers]){
      if(!localTargets.has(m.key)) localTargets.set(m.key,headingId(m.key));
      for(const r of m.rows){
        const baseLabel=r.owner?`${r.owner}.${r.name}`:r.name;
        if(!localTargets.has(baseLabel)) localTargets.set(baseLabel,headingId(baseLabel));
      }
    }
    // Member declarations belong to the SwiftUI component page. Keep the
    // declaration's real Kotlin name in the heading and use a plain overload
    // marker for repeated signatures instead of an unexplained number.
    const seenLabels=new Map();
    const renderMembers=(members,isExtra)=>{
      let out='';
      for(const r of members.flatMap(m=>m.rows)){
        const baseLabel=r.owner?`${r.owner}.${r.name}`:r.name;
        const count=(seenLabels.get(baseLabel)||0)+1;
        seenLabels.set(baseLabel,count);
        const label=count===1?baseLabel:`${baseLabel} ${t('overload|重载|オーバーロード|오버로드|surcharge|עומס יתר')}`;
        out+=`### ${label}\n\n`;
        if(r.doc) {
          const source=clean(r.doc);
          const localized=lang==='ja'?prose[source]?.[0]:lang==='ko'?prose[source]?.[1]:lang==='fr'?prose[source]?.[2]:lang==='he'?prose[source]?.[3]:null;
          const cjkCount=(source.match(/[\u4e00-\u9fff]/g)||[]).length;
          const nativeChinese=lang==='zh'&&cjkCount/source.length>0.08;
          const translation=nativeChinese?source:localized;
          const isPrimaryMember = !r.owner && r.name === key;
          const fallback = isPrimaryMember
            ? guide.summary[i]
            : !lang
              ? source
              : isExtra
                ? `${baseLabel}${t(': Auxiliary API type and configuration.|：附属参数类型与配置说明。|：関連パラメータ型・設定。|: 관련 매개변수 타입 및 설정.| : type d’API auxiliaire et configuration.|: טיפוס API נלווה ותצורה.')}`
                : lang==='zh'
                  ? `${localizedName}组件 API：说明组件配置与交互行为。`
                  : lang==='ja'
                    ? `${localizedName} コンポーネント API：設定と操作方法を説明します。`
                    : lang==='ko'
                      ? `${localizedName} 컴포넌트 API: 설정 및 상호 작용을 설명합니다.`
                      : lang==='fr'
                        ? `API du composant ${localizedName} : définit sa configuration et son comportement interactif.`
                        : lang==='he'
                          ? `ממשק ה-API של הרכיב ${localizedName}: מגדיר את התצורה וההתנהגות האינטראקטיבית.`
                          : source;
          if(lang && !translation && !fallback) throw Error(`Missing ${lang} API description for ${r.owner}.${r.name}: ${source}`);
          out+=`<p>${inlineHtml(translation||fallback||source)}</p>\n\n`;
        }
        out+=`[${r.file.split('/').pop()}:${r.num}](https://github.com/opalusui/opalus-ui-compose/blob/main/${r.file}#L${r.num})\n\n\u0060\u0060\u0060kotlin\n${r.sig}\n\u0060\u0060\u0060\n\n`;
        if(!r.params.length)continue;
        out+=t('Parameter|参数|引数|매개변수|Paramètre|פרמטר')+' | '+t('Type|类型|型|타입|Type|טיפוס')+' | '+t('Default|默认值|既定値|기본값|Par défaut|ברירת מחדל')+' | '+t('Description|说明|説明|설명|Description|תיאור')+'\n---|---|---|---\n';
        for(const [name,type,value,doc] of r.params){
          const detail=clean(doc)||clean(r.doc).match(new RegExp(`@(?:param|property) ${name} (.*)`))?.[1];
          const typeCell=linkedCode(type,localTargets,currentSlug);
          const defaultCell=value?linkedCode(value,localTargets,currentSlug):t('Required|必填|必須|필수|Requis|נדרש');
          out+=`${code(name)} | ${typeCell} | ${defaultCell} | ${html(parameterDescription(name,i,detail))}\n`;
        }
        out+='\n';
      }
      return out;
    };
    page+=renderMembers(group.members,false);
    if(group.extraMembers.length){
      page+=`## ${t('Related types & defaults|附属类型与默认配置|関連型・デフォルト設定|관련 타입 및 기본값|Types associés et valeurs par défaut|טיפוסים נלווים וערכי ברירת מחדל')}\n\n`;
      page+=renderMembers(group.extraMembers,true);
    }
    page=page.trimEnd()+'\n';
    if(old!==page)writeFileSync(target,page);
  }
  for(const dir of ['components','api']){
    const dirPath=resolve(root,dir);
    if(!existsSync(dirPath)) continue;
    for(const name of readdirSync(dirPath)){
      const f=resolve(dirPath,name);
      if(!generated.has(f)&&name.endsWith('.md')){
        const old=readFileSync(f,'utf8');
        if(old.includes(overviewMarker)||(old.includes(marker)&&old.split(marker)[0].trim().match(/^---\ntitle: "?[\w.()（） ]+"?\n---$/))) unlinkSync(f);
      }
    }
  }
}
console.log(all.length,'API pages per locale;',all.filter(g=>g.path.startsWith('components/')).length,'component pages;',sectionMeta.length,'overview pages');
