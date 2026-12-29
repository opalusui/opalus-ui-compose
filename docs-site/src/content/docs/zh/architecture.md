---
title: 文档架构
---

Starlight 将 Markdown 转为静态页面。每个 iframe 通过 `id` 选择真实的 Compose Wasm 组件，通过 `lang` 指定语言。切换材质只改变渲染效果，交互状态由 Compose 保存。

```html
<iframe src="../../../compose/index.html?id=toggle&amp;lang=zh" title="LiquidToggle"></iframe>
```
