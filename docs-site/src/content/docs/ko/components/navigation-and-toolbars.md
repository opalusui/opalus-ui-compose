---
title: "탐색 및 도구 막대 개요"
---

<!-- generated overview by generate-api.mjs -->

탐색 및 도구 막대 컴포넌트(`LiquidNavigationBar`, `LiquidTabSearchOrb` 확장 포함)는 삼중 백드롭 렌즈 확대와 잔상 방지 컷아웃으로 iOS 26/27 플로팅 탭 바, 분할 보기, 사이드바, 하단 도구 모음을 구현합니다.

## 컴포넌트 목록

컴포넌트 | SwiftUI | 설명 | 사용 사례
---|---|---|---
[LiquidTabBar](../liquid-tab-bar/) | `TabView` | 삼중 백드롭 렌즈 확대가 적용된 플로팅 탭 바. | 앱 최상위 탭 탐색
[LiquidTabSearchOrb](../liquid-tab-search-orb/) | <span class="opalus-tag opalus-tag-ext">확장</span> | 원형 오브에서 검색 창과 취소 오브로 확장되는 컴포넌트. | 탭 바 옆 독립 검색 오브
[LiquidNavigationSplitView](../liquid-navigation-split-view/) | `NavigationSplitView` | 태블릿/데스크톱용 사이드바 + 상세 분할 보기. | 마스터-디테일 화면 구조
[LiquidNavigationBar](../liquid-navigation-bar/) | <span class="opalus-tag opalus-tag-ext">확장</span> | 인라인 및 큰 제목 모드를 지원하는 플로팅 탐색 모음. | 화면 상단 헤더 및 뒤로 버튼
[LiquidFloatingToolbar](../liquid-floating-toolbar/) | `.toolbar` | 배지와 강조 버튼을 포함한 하단 플로팅 도구 모음. | 하단 빠른 작업 막대

---

## 구성

`LiquidBackdropBox`로 스크롤 배경을 전달하면 `LiquidTabBar`와 도구 모음이 하단 콘텐츠를 실시간으로 굴절시킵니다. 자세한 설정은 [리퀴드 글래스 시스템](../../guides/liquid-glass/) 및 [네이티브 햅틱 시스템](../../guides/haptics/)을 참고하세요.

---

## 사용 요구 사항

- `LiquidTabBar`는 액적 확대와 오버드래그를 위해 주변 여백을 유지합니다.
- 탭을 가로지를 때 `TabBarCross`(`Selection`), 놓을 때 `TabBarCommit`(`Light`) 햅틱이 발생합니다.
- `LiquidNavigationSplitView`는 화면 너비에 맞춰 모바일/태블릿/데스크톱 레이아웃을 전환합니다.
