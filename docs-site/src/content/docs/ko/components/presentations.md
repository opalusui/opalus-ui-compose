---
title: "대화상자 및 패널 개요"
---

<!-- generated overview by generate-api.mjs -->

대화상자 및 패널은 SwiftUI의 `.alert`, `.confirmationDialog`, `.sheet`, `.popover`, `.inspector`와 `LiquidToast`, `LiquidTipView` 확장을 제공하며 선언형 API와 코루틴 기반 `SurfaceController.showLiquid*`를 모두 지원합니다.

## 컴포넌트 목록

컴포넌트 | SwiftUI | 설명 | 사용 사례
---|---|---|---
[LiquidAlert](../liquid-alert/) | `.alert` | 선언형 및 코루틴 Surface API 지원 경고 대화상자. | 확인 및 중요 경고
[LiquidConfirmationDialog](../liquid-confirmation-dialog/) | `.confirmationDialog` | 분리된 취소 캡슐이 있는 하단 확인 대화상자. | 위험 작업 확인 및 옵션 시트
[LiquidSheet](../liquid-sheet/) | `.sheet` | 3단계 높이 및 아래로 끌어 닫기 지원 모달 시트. | 편집 패널, 필터 및 상세 시트
[LiquidPopover](../liquid-popover/) | `.popover` | 부드러운 그림자 전환과 Surface API를 갖춘 팝오버. | 앵커 도구 카드 및 중첩 메뉴
[LiquidInspector](../liquid-inspector/) | `.inspector` | 데스크톱/태블릿용 오른쪽 속성 인스펙터 패널. | 문서 속성 및 편집 사이드 패널
[LiquidToast](../liquid-toast/) | <span class="opalus-tag opalus-tag-ext">확장</span> | 시맨틱 햅틱을 갖춘 플로팅 토스트 알림. | 저장 완료, 경고 및 오류 알림
[LiquidTipView](../liquid-tip-view/) | <span class="opalus-tag opalus-tag-ext">확장</span> | `visible` 열기/닫기 애니메이션을 지원하는 TipKit 팁 카드. | 기능 안내 및 인라인 팁

---

## 구성

앱 루트를 `SurfaceHost`로 감싸면 `useSurface().showLiquidPopover`, `showLiquidAlert` 등의 suspend API를 사용할 수 있습니다. 자세한 내용은 [비동기 다이얼로그 및 SurfaceHost](../../guides/surface-dialogs/)를 참고하세요.

---

## 사용 요구 사항

- `LiquidPopover`와 `LiquidMenu`는 `LiquidSurfaceMorph`와 `ModulateAlpha`로 사각형 그림자 잘림 없이 부드럽게 전환됩니다.
- `LiquidToast`는 표시 시 `tone`에 따라 `Success` / `Warning` / `Error` 알림 햅틱을 자동 실행합니다.
- `LiquidTipView`는 `visible: Boolean = true`로 iOS TipKit 스타일 열기/닫기 애니메이션을 제공합니다.
