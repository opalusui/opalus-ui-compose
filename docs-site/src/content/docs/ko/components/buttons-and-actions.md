---
title: "버튼 및 동작 개요"
---

<!-- generated overview by generate-api.mjs -->

동작 컴포넌트는 SwiftUI의 버튼, 메뉴, 컨텍스트 메뉴와 `LiquidIconButton` 원형 유리 오브 확장을 제공하며 iOS 26/27 리퀴드 글래스 질감, 탄성 누름 변형 및 네이티브 `AppleNative` 햅틱 라우팅을 지원합니다.

## 컴포넌트 목록

컴포넌트 | SwiftUI | 설명 | 사용 사례
---|---|---|---
[LiquidButton](../liquid-button/) | `Button` | 7가지 재질 스타일과 스프링 누름 물리를 갖춘 리퀴드 글래스 버튼. | 주요 및 보조 동작
[LiquidIconButton](../liquid-icon-button/) | <span class="opalus-tag opalus-tag-ext">확장</span> | 도구 모음 및 탐색 모음용 원형 유리 아이콘 버튼. | 뒤로, 추가, 닫기 원형 버튼
[LiquidEditButton](../liquid-edit-button/) | `EditButton` | 단일 캡슐 색상과 콘텐츠가 부드럽게 전환되는 편집 토글 버튼. | 목록 편집 모드 전환
[LiquidPasteButton](../liquid-paste-button/) | `PasteButton` | 시맨틱 클립보드 붙여넣기 버튼. | 빠른 붙여넣기
[LiquidLink](../liquid-link/) | `Link` | 외부 링크 아이콘이 포함된 시맨틱 링크 버튼. | 외부 URL 및 문서 열기
[LiquidShareLink](../liquid-share-link/) | `ShareLink` | iOS 공유 아이콘이 포함된 공유 버튼. | 공유 시트 및 내보내기
[LiquidControlGroup](../liquid-control-group/) | `ControlGroup` | 연관 동작을 하나의 유리 캡슐에 묶는 컨트롤 그룹. | 복사/공유 등 묶음 동작
[LiquidMenu](../liquid-menu/) | `Menu` | 버튼에서 액체처럼 펼쳐지며 섹션과 서브메뉴를 지원하는 메뉴. | 동작 및 정렬 드롭다운
[LiquidContextMenu](../liquid-context-menu/) | `.contextMenu` | 길게 누르기/우클릭 시 대상을 들어 올려 메뉴를 표시. | 카드 및 행 컨텍스트 동작

---

## 구성

`opalus-ui-liquid`을 추가하고 `LiquidTheme` 및 `LiquidBackdropBox`로 화면을 감싸 실시간 배경을 샘플링합니다. 재질 프리셋은 [LiquidGlassSurface](../liquid-glass-surface/)를 참고하세요.

---

## 사용 요구 사항

- 버튼과 컨트롤 그룹은 일반 `Row`, `Column`, `Box`에 바로 배치할 수 있습니다.
- 기본 `AppleNative` 햅틱에서는 일반 버튼이 무음이며 `Destructive`, `LiquidMenu` 트리거, `LiquidContextMenu` 길게 누르기 시 네이티브 햅틱이 발생합니다.
- 명령형 `SurfaceController.showLiquidPopover` 호출에는 루트 `SurfaceHost`가 필요합니다.
