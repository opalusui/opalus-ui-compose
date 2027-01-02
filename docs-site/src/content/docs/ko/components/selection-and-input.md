---
title: "선택 및 입력 개요"
---

<!-- generated overview by generate-api.mjs -->

선택 및 연속 입력 컴포넌트(`LiquidSegmentedControl`, `LiquidChip` 확장 포함)는 4서브스텝 스프링 관성과 광학 렌즈 썸을 제공하며 상태 전환, 눈금 이동, 끝점 충돌 시 `AppleNative` Taptic 햅틱을 자동 실행합니다.

## 컴포넌트 목록

컴포넌트 | SwiftUI | 설명 | 사용 사례
---|---|---|---
[LiquidToggle](../liquid-toggle/) | `Toggle` | 굴절 드래그 렌즈가 적용된 iOS 26/27 와이드 캡슐 스위치. | 켜기/끄기 설정 전환
[LiquidSlider](../liquid-slider/) | `Slider` | 눈금과 끝점 충돌 햅틱을 갖춘 리퀴드 슬라이더. | 음량, 밝기 및 연속 조절
[LiquidStepper](../liquid-stepper/) | `Stepper` | 순환 및 길게 누름 반복을 지원하는 유리 스테퍼. | 수량, 타이머 및 수치 조절
[LiquidPicker](../liquid-picker/) | `Picker` | 메뉴, 세그먼트, 휠 스타일을 지원하는 피커. | 목록에서 단일 항목 선택
[LiquidSegmentedControl](../liquid-segmented-control/) | <span class="opalus-tag opalus-tag-ext">확장</span> | `LiquidTabBar` 기반 드래그형 세그먼트 컨트롤. | 보기 전환 및 기간 선택
[LiquidChip](../liquid-chip/) | <span class="opalus-tag opalus-tag-ext">확장</span> | 선택 강조와 탄성 누름이 있는 유리 필터 칩. | 필터, 태그 및 빠른 전환
[LiquidDatePicker](../liquid-date-picker/) | `DatePicker` | 콤팩트, 고정 높이 달력 격자 및 휠 날짜/시간 선택기. | 일정 날짜 및 시간 선택
[LiquidColorPicker](../liquid-color-picker/) | `ColorPicker` | 그리드, 스펙트럼, 슬라이더를 갖춘 색상 선택기. | 테마 및 그리기 색상 선택

---

## 구성

`LiquidTheme`(기본 `hapticsPolicy = LiquidHapticsPolicy.AppleNative`)과 `LiquidBackdropBox`로 감싸세요. 개별 햅틱 조정은 `withOverrides(...)` 또는 `Modifier.liquidSensoryFeedback(...)`를 사용합니다.

---

## 사용 요구 사항

- `LiquidToggle`과 `LiquidSlider`는 누름 시 `prepare()`를 호출해 iOS Taptic 지연을 최소화합니다.
- `LiquidDatePicker`(`Graphical`)는 최대 너비 `340.dp`와 고정 6주 격자로 월 변경 시 높이 점프를 방지합니다.
- `LiquidColorPicker`는 선언형 팝오버와 `SurfaceController.showLiquidPopover`를 모두 지원합니다.
