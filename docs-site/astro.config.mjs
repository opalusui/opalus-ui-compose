import { sidebar } from './catalog.mjs';
import starlight from '@astrojs/starlight';
import { defineConfig } from 'astro/config';

export default defineConfig({
  site: 'https://opalusui.github.io/opalus-ui-compose/',
  base: '/opalus-ui-compose',
  trailingSlash: 'always',
  integrations: [starlight({
    title: 'Opalus UI Compose',
    description: 'Compose Multiplatform Liquid UI documentation with live examples.',
    defaultLocale: 'root',
    locales: {
      root: { label: 'English', lang: 'en' },
      zh: { label: '简体中文', lang: 'zh-CN' },
      ja: { label: '日本語' },
      ko: { label: '한국어' },
    },
    customCss: ['./src/styles/custom.css'],
    social: [{ icon: 'github', label: 'GitHub', href: 'https://github.com/opalusui/opalus-ui-compose' }],
    sidebar: [
      { label: 'Getting started', translations: { 'zh-CN': '开始使用', ja: 'はじめに', ko: '시작하기' }, items: ['index', 'architecture', 'build'] },
      ...sidebar,
      { label: 'API', autogenerate: { directory: 'api' }, collapsed: true },
    ],
  })],
});

