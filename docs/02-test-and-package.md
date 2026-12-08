# 2편 · 배송비 JUnit 테스트에서 JAR까지

1편에서는 Jenkins가 GitHub의 코드를 읽는지 확인했다. 이번에는 **같은 커밋이 배송비 규칙을 만족할 때만 JAR를 만든다.** 검사의 정답은 Java 테스트에 작성하고, Jenkins에는 어떤 명령을 어떤 순서로 실행할지 적는다.

## 1. 배송비 규칙과 테스트 읽기

[ShippingFeeCalculator.java](../src/main/java/practice/shipping/ShippingFeeCalculator.java)의 규칙은 주문 금액이 30,000원 이상이면 무료 배송, 그보다 작으면 배송비 3,000원이다. [ShippingFeeCalculatorTest.java](../src/test/java/practice/shipping/ShippingFeeCalculatorTest.java)는 이 경계 양쪽과 경계값 자체를 검사한다.

| 주문 금액 | 기대 배송비 | 확인할 동작 |
| ---: | ---: | --- |
| 29,999원 | 3,000원 | 기준 바로 아래는 유료 |
| 30,000원 | 0원 | 기준과 정확히 같으면 무료 |
| 30,001원 | 0원 | 기준 바로 위는 무료 |

예를 들어 `assertEquals(0, calculator.calculate(30_000))`의 첫 값은 기대한 배송비, 두 번째 값은 실제 코드가 계산한 배송비다. 비교 연산자를 `>=`에서 `>`로 바꾸면 세 경우 중 정확히 30,000원인 테스트만 실패해야 한다.

## 2. 같은 테스트를 Gradle로 실행하기

저장소에는 Gradle Wrapper와 [JUnit 설정](../build.gradle)이 들어 있다. JDK 21이 설치된 Windows 환경에서는 저장소 루트에서 아래처럼 실행한다. Wrapper가 고정된 Gradle 버전을 받아 실행하고 Gradle이 JUnit 의존성을 준비한다.

```powershell
.\gradlew.bat clean test
```

## 3. Jenkins에서 Test → Package JAR 확인하기

기존 `jenkins-practice` 작업에서 **지금 빌드**를 누른다. [Jenkinsfile](../Jenkinsfile)의 두 단계는 다음과 같다.

1. **Test**에서 `./gradlew clean test`를 실행한다. `clean`으로 이전 작업 디렉터리의 빌드 결과를 비우므로 이전 JAR를 이번 결과로 착각하지 않는다. 성공하든 실패하든 `junit` 단계가 Gradle의 XML 보고서를 읽어 빌드 상세 화면에 테스트 결과를 남긴다.
2. **Package JAR**에서 `./gradlew jar`로 계산기 클래스가 담긴 라이브러리 JAR를 만든다. `archiveArtifacts`가 `build/libs/shipping-fee.jar`를 해당 빌드에 보관한다. 테스트 명령이 실패하면 Jenkins가 이 단계 전체를 건너뛴다.

## 4. 세 번의 실행 기록

| Jenkins 빌드 | 무료 배송 조건 | JUnit 결과 | Package JAR / 보관 결과 | 실행한 커밋 |
| --- | --- | --- | --- | --- |
| #4 정상 | `>= 30_000` | 3개 통과 | 실행, JAR 1개 | [8a5934f](https://github.com/dpyorang/jenkins-practice/commit/8a5934f004ef8df2abd19c03ad9f7bc190925fb6) |
| #5 의도적 실패 | `> 30_000` | 2개 통과, `shipsFreeAtThreshold()` 1개 실패 | 단계 생략, 이 빌드의 JAR 없음 | [c5592d8](https://github.com/dpyorang/jenkins-practice/commit/c5592d88093b6bf555312c496a218f2bbba1bb32) |
| #6 복구 | `>= 30_000` | 3개 통과 | 실행, JAR 1개 | [c708cd2](https://github.com/dpyorang/jenkins-practice/commit/c708cd2a0e5fff292b23ca83b22e9968b3ad396c) |

#5의 테스트 보고서에서 기대값은 0원, 실제값은 3,000원이었다. 콘솔에는 다음 두 줄이 남았다.

```text
3 tests completed, 1 failed
Stage "Package JAR" skipped due to earlier failure(s)
```

#6에서 복구한 JAR를 열어 `practice/shipping/ShippingFeeCalculator.class`가 들어 있는 것도 확인했다. Jenkins에서 다시 볼 때는 **#5 → 테스트 결과**에서 실패한 단언을, **#6 → 빌드 결과물**에서 복구한 JAR를 확인한다.

## 5. 어떤 상황에서 무엇을 검사할까?

빌드 #4~#6에서 직접 확인한 것은 **배송비 계산 결과**다. 주문 서비스에서는 계산이 맞아도 DB에 다른 값이 저장되거나, 최종 화면에 잘못된 금액이 표시될 수 있다. 아래 첫 행은 이번 실습이고, 나머지 네 행은 같은 규칙을 주문 서비스로 확장했을 때의 예시다.

| 검사와 실행 시점 | 실행 방법과 통과 기준 | 이 검사로 발견할 수 있는 문제 |
| --- | --- | --- |
| **단위 테스트** · 배송비 규칙을 바꾼 커밋이나 PR을 검사할 때 | JUnit에서 계산기에 29,999원, 30,000원, 30,001원을 넣는다. 결과가 각각 3,000원, 0원, 0원이면 통과한다. | 빌드 #5처럼 `>=`를 `>`로 바꿔 정확히 30,000원인 주문에 배송비가 붙는다. |
| **DB 통합 테스트** · 주문 저장 코드나 테이블 구조를 바꿨을 때 | 테스트용 DB에 30,000원 주문을 저장하고 주문 ID로 다시 조회한다. DB에서 읽은 배송비가 0원인지 확인한다. 이 검사도 JUnit으로 작성할 수 있다. | 계산기는 0원을 반환했지만 저장 코드에서 배송비 필드를 빠뜨려 DB 기본값 3,000원이 들어간다. |
| **API 테스트** · 배송비 조회 API를 바꿨을 때 | 테스트 서버에 주문 금액 30,000원으로 배송비를 조회한다. HTTP 상태가 `200`이고, 응답 JSON의 `shippingFee` 값이 숫자 `0`인지 확인한다. | 계산값은 맞지만 응답 필드명이 바뀌어 기존 프런트엔드가 배송비를 읽지 못한다. |
| **브라우저 E2E 테스트** · 장바구니나 결제 화면을 바꿨을 때 | Playwright로 상품을 담아 합계를 30,000원으로 맞추고 결제 화면까지 이동한다. 사용자가 보는 배송비가 ‘무료 배송’인지 확인한다. | API는 0원을 보냈지만 화면이 숫자 0을 빈 값으로 처리해 기본 배송비를 표시한다. |
| **스모크 테스트** · 새 버전을 테스트 서버에 배포한 직후 | 배포된 주소의 `/health`에 요청한다. 정해진 준비 시간 안에 `200`을 반환해야 운영 배포 단계로 진행한다. | 테스트는 통과했지만 서버의 필수 환경변수가 빠져 앱이 시작 직후 종료된다. |

JUnit은 검사를 **작성하고 실행하는 도구**다. 단위·통합·E2E라는 이름은 **어디까지 함께 확인하는지**를 나타낸다. Jenkins는 그 검사에 맞는 명령을 파이프라인의 적절한 시점에 실행한다. 예를 들어 계산 오류는 JAR를 만들기 전에 잡을 수 있고, 배포된 서버의 기동 여부는 그 서버에 새 버전을 올린 뒤 확인할 수 있다.

## 블로그에 남길 질문

29,999원과 30,001원만 테스트했다면 #5의 버그를 발견할 수 있었을까? 전체 작업 화면에 보이는 ‘마지막 성공 결과물’이 어느 빌드 번호에서 왔는지도 확인해 보자.

[전체 학습 계획으로 돌아가기](../README.md)
