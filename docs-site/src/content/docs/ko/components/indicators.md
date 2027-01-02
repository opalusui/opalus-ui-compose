---
title: "상태 표시 개요"
---

<!-- generated overview by generate-api.mjs -->

상태 표시기와 게이지 및 확장 컴포넌트(`LiquidBadge`, `LiquidPageControl`, `LiquidPullToRefreshIndicator`)는 스프링 기반 진행률 보간, 다중 그라데이션 및 선택적 글래스 플래터를 지원합니다.

## 컴포넌트 목록

컴포넌트 | SwiftUI | 설명 | 사용 사례
---|---|---|---
[LiquidProgressView](../liquid-progress-view/) | `ProgressView` | 확정/무한 루프 모드를 지원하는 선형/원형 진행률 표시기. | 다운로드 및 로딩 상태
[LiquidGauge](../liquid-gauge/) | `Gauge` | 선형, 270° 다이얼, 360° 링 그라데이션 게이지. | CPU, 배터리 및 지표 표시
[LiquidBadge](../liquid-badge/) | <span class="opalus-tag opalus-tag-ext">확장</span> | 자동 대비 텍스트를 갖춘 점/숫자/라벨 배지. | 읽지 않은 수 및 상태 표시
[LiquidPageControl](../liquid-page-control/) | <span class="opalus-tag opalus-tag-ext">확장</span> | 애니메이션 활성 점이 있는 페이지 컨트롤. | 온보딩 및 캐러셀
[LiquidPullToRefreshIndicator](../liquid-pull-to-refresh-indicator/) | <span class="opalus-tag opalus-tag-ext">확장</span> | 탄성 변형과 임계값 햅틱을 갖춘 당겨서 새로고침 표시기. | 목록 및 피드 새로고침

---

## 구성

사진이나 스크롤 목록 위에 띄울 때는 `inGlassPlatter = true`를 켜서 가독성을 확보하세요.

---

## 사용 요구 사항

- `LiquidProgressView`에 `progress = null`을 전달하면 무한 루프 로딩 모드로 전환됩니다.
- `LiquidGauge`는 스프링 오버슈트를 클램프하여 시각적으로 `0%..100%`를 벗어나지 않습니다.
- `LiquidPullToRefreshIndicator`는 `pullProgress >= 1f` 도달 시 1회 가벼운 햅틱을 발생시킵니다.
