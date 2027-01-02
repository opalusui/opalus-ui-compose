import { sidebar } from './catalog.mjs';
import starlight from '@astrojs/starlight';
import { defineConfig } from 'astro/config';

function rehypeNoTranslateCode() {
  const visit = (node) => {
    if (!node || typeof node !== 'object') return;
    if (node.type === 'element' && (node.tagName === 'code' || node.tagName === 'pre')) {
      node.properties = node.properties || {};
      node.properties.translate = 'no';
      node.properties.dir = 'ltr';
      const existing = node.properties.className;
      if (Array.isArray(existing)) {
        if (!existing.includes('notranslate')) existing.push('notranslate');
      } else if (typeof existing === 'string') {
        if (!existing.split(/\s+/).includes('notranslate')) node.properties.className = `${existing} notranslate`;
      } else {
        node.properties.className = ['notranslate'];
      }
    }
    if (Array.isArray(node.children)) {
      for (const child of node.children) visit(child);
    }
  };
  return (tree) => visit(tree);
}

export default defineConfig({
  site: 'https://opalusui.github.io/opalus-ui-compose/',
  base: '/opalus-ui-compose',
  trailingSlash: 'always',
  markdown: {
    rehypePlugins: [rehypeNoTranslateCode],
  },
  integrations: [starlight({
    title: 'Opalus UI Compose',
    description: 'Compose Multiplatform Liquid UI documentation with live examples.',
    favicon: '/favicon.svg',
    logo: {
      src: './src/assets/compose-cube.svg',
      alt: 'Opalus UI Compose',
    },
    components: {
      SocialIcons: './src/components/SocialIcons.astro',
    },
    head: [
      { tag: 'link', attrs: { rel: 'preconnect', href: 'https://fonts.googleapis.com' } },
      { tag: 'link', attrs: { rel: 'preconnect', href: 'https://fonts.gstatic.com', crossorigin: true } },
      { tag: 'link', attrs: { rel: 'stylesheet', href: 'https://fonts.googleapis.com/css2?family=Noto+Sans+Hebrew:wght@400..700&family=Noto+Sans+JP:wght@400..700&family=Noto+Sans+SC:wght@400..700&display=swap' } },
    ],
    defaultLocale: 'root',
    locales: {
      root: { label: 'English', lang: 'en' },
      zh: { label: '简体中文', lang: 'zh-CN' },
      ja: { label: '日本語' },
      ko: { label: '한국어' },
      fr: { label: 'Français', lang: 'fr' },
      he: { label: 'עברית', lang: 'he', dir: 'rtl' },
    },
    customCss: ['./src/styles/custom.css'],
    social: [{ icon: 'github', label: 'GitHub', href: 'https://github.com/opalusui/opalus-ui-compose' }],
    sidebar: [
      {
        label: 'Getting started',
        translations: {
          'zh-CN': '开始使用',
          ja: 'はじめに',
          ko: '시작하기',
          fr: 'Démarrage',
          he: 'התחלת עבודה',
        },
        items: ['index', 'installation', 'architecture', 'build'],
      },
      {
        label: 'Migration & Releases',
        translations: {
          'zh-CN': '迁移与发布',
          ja: 'マイグレーションとリリース',
          ko: '마이그레이션 및 릴리스',
          fr: 'Migration et versions',
          he: 'שדרוג וגרסאות',
        },
        items: [
          'migration/05-to-06',
        ],
      },
      {
        label: 'Core systems',
        translations: {
          'zh-CN': '核心系统',
          ja: 'コアシステム',
          ko: '핵심 시스템',
          fr: 'Systèmes principaux',
          he: 'מערכות ליבה',
        },
        items: [
          'guides/liquid-glass',
          'guides/haptics',
          'guides/layout-effects',
          'guides/surface-dialogs',
        ],
      },
      {
        label: 'Transitions & Animations',
        translations: {
          'zh-CN': '转场与动画系统',
          ja: 'トランジション・アニメーション',
          ko: '트랜지션 및 애니메이션',
          fr: 'Transitions et animations',
          he: 'מעברים ואנימציות',
        },
        items: [
          'transitions/overview',
          'transitions/architecture',
          'transitions/custom-transitions',
          'transitions/ios-transitions',
          'transitions/material3-transitions',
          'transitions/depth-and-utility-transitions',
          'transitions/gestures-and-handoff',
        ],
      },
      ...sidebar,
      { label: 'API', autogenerate: { directory: 'api' }, collapsed: true },
    ],
  })],
});
