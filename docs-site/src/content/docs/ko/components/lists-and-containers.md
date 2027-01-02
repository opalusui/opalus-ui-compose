---
title: "목록 및 컨테이너 개요"
---

<!-- generated overview by generate-api.mjs -->

리스트 및 컨테이너는 SwiftUI의 `List`, `Table`, `DisclosureGroup`, `GroupBox`, `LabeledContent`, `ContentUnavailableView`에 대응합니다. iOS 26 HIG에 따라 콘텐츠 계층은 기본적으로 선명한 `Solid` 표면을 사용합니다.

## 컴포넌트 목록

컴포넌트 | SwiftUI | 설명 | 사용 사례
---|---|---|---
[LiquidList](../liquid-list/) | `List` | iOS 26 콘텐츠 계층 규격의 기본 `Solid` 인셋 그룹 목록. | 설정, 폼 및 옵션 목록
[LiquidSwipeActionsRow](../liquid-swipe-actions-row/) | <span class="opalus-tag opalus-tag-ext">확장</span> | 임계값 햅틱이 있는 좌우 스와이프 동작 행. | 삭제, 보관, 고정 행 제스처
[LiquidTable](../liquid-table/) | `Table` | 정렬과 행 선택을 지원하는 다중 열 데이터 테이블. | 구조화된 데이터 및 비교표
[LiquidDisclosureGroup](../liquid-disclosure-group/) | `DisclosureGroup` | 회전 화살표와 펼침 애니메이션을 갖춘 접기 패널. | 접이식 FAQ 및 고급 설정
[LiquidGroupBox](../liquid-group-box/) | `GroupBox` | 선택적 제목이 있는 둥근 그룹 카드. | 관련 필드 및 통계 묶음
[LiquidLabeledContent](../liquid-labeled-content/) | `LabeledContent` | 레이블과 값을 정렬해 보여주는 키-값 행. | 인스펙터 속성 및 상세 정보
[LiquidContentUnavailableView](../liquid-content-unavailable-view/) | `ContentUnavailableView` | 빈 상태, 검색 결과 없음 및 오류 플레이스홀더 뷰. | 빈 목록 및 오프라인 화면

---

## 구성

반투명 유리 질감이 필요하면 `surfaceStyle = LiquidGlassDefaults.regular()` 또는 `frosted()`를 전달하세요.

---

## 사용 요구 사항

- `LiquidListRow` 내부의 드래그 컨트롤(`LiquidToggle` 등)은 부모 행의 클릭 하이라이트를 오작동시키지 않습니다.
- `AppleNative`에서는 위험 행만 `Notification(Warning)`이 발생하며 일반 행은 무음입니다.
- 스와이프 동작은 `LiquidSwipeActionsRow`를 사용하며 42% 임계값 햅틱이 자동 적용됩니다.
