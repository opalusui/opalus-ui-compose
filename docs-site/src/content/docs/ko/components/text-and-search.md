---
title: "텍스트 및 검색 개요"
---

<!-- generated overview by generate-api.mjs -->

텍스트 입력 및 검색 컴포넌트는 SwiftUI의 `TextField`, `SecureField`, `TextEditor`, `.searchable`에 대응하며 Compose 1.13 상태 기반 입력과 양방향 메타볼 검색 애니메이션을 지원합니다.

## 컴포넌트 목록

컴포넌트 | SwiftUI | 설명 | 사용 사례
---|---|---|---
[LiquidTextField](../liquid-text-field/) | `TextField` | 굴절 유리 한 줄/여러 줄 텍스트 입력창(Compose 1.13 상태 API). | 폼, 이메일 및 설정 입력
[LiquidSecureField](../liquid-secure-field/) | `SecureField` | `BasicSecureTextField` 기반 보안 비밀번호 입력창. | 비밀번호 및 토큰 입력
[LiquidTextEditor](../liquid-text-editor/) | `TextEditor` | 글자 수 표시를 지원하는 여러 줄 유리 편집기. | 메모, 소개 및 댓글 작성
[LiquidSearchBar](../liquid-search-bar/) | `.searchable` | 양방향 메타볼 취소 분리, 토큰 및 범위 필터 검색 창. | 목록 검색 및 필터링

---

## 구성

`LiquidBackdropBox`로 공유 배경을 제공하면 플로팅 입력창과 추천 검색어 팝오버에 굴절이 적용됩니다. `LiquidTheme(renderQuality = ...)`로 `Liquid` / `Frosted` / `Solid`를 전환할 수 있습니다.

---

## 사용 요구 사항

- `LiquidTextField`는 deprecated된 `VisualTransformation` 대신 `OutputTransformation?`을 사용합니다.
- `LiquidSecureField`는 `BasicSecureTextField` 기반으로 표시/숨기기 토글을 내장합니다.
- `LiquidSearchBar`에서 범위 막대나 추천 검색어를 사용할 경우 하단에 세로 공간을 확보하세요.
