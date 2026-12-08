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

## 블로그에 남길 질문

29,999원과 30,001원만 테스트했다면 #5의 버그를 발견할 수 있었을까? 전체 작업 화면에 보이는 ‘마지막 성공 결과물’이 어느 빌드 번호에서 왔는지도 확인해 보자.

[전체 학습 계획으로 돌아가기](../README.md)
