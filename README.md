# Sparta Commerce Project

## 프로젝트 개요
- 프로젝트 목적: 객체지향 설계와 자바 공부를 위한 장난감 커머스 시스템

## 기술 스택
- Language: Java 17
- IDE: IntelliJ IDEA

## 주요 기능
- 상품 선택및 장바구니 구매

## 실행

Main 클래스에서 main 메소드를 실행하시면 됩니다.

실행을 할시 로그인 할 것을 요구합니다.

회원 가입 기능이 아직 없기에 테스트 용도로 사용자가 추가되어 있습니다.

- `id_1`
- `id_2`
- `id_3`
- `id_4`

## 패키지 구조
```

──src
 └───commerce // 백엔드
     │
     │   CommerceSystem.java // business logic 담당
     │   IO.java // io 담당
     │   Menu.java // UI interface
     │
     └───menus // UI

```

## Formatter

Formatter는 [google-java-format](https://github.com/google/google-java-format)을 사용합니다. 저는 간단한 batch파일을 이용해서 포맷합니다.

(fmt.bat 참고)

## git convention

- FEAT:     feature 추가
- FIX:      버그 수정
- REFACTOR: refactoring
- MISC:     기타

## TODO

- 소스코드 안에 있는 TODO들
- 파일에 상품 목록과 고객 정보들을 불러오고 저장하기
- 관리자 기능 추가
- 필터 기능 추가
