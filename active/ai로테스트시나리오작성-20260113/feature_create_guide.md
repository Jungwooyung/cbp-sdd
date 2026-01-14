# Feature 파일 구조 생성 가이드

## 배경
- Cucumber.js 프레임워크를 사용한 BDD(Behavior-Driven Development) 스타일 테스트 자동화
- Java 서비스 코드의 업무 로직을 Gherkin 문법의 Feature 파일로 변환하여 테스트
- 서비스 코드 내 @SPEC 주석이 테스트 시나리오의 원천

## 목적
서비스 코드의 @SPEC 주석을 파싱하여 Feature 파일의 기본 구조(스켈레톤)를 생성한다.

---

## 1. 입력

### 1.1 서비스 코드
- `@SPEC-START` ~ `@SPEC-END` 블록이 포함된 Java 서비스 파일
- 클래스 어노테이션: `@CbbSrvcInfo(srvcCd="DP1110", srvcNm="요구불 계좌 입금")`

### 1.2 서비스 코드 예시
```java
@CbbSrvcInfo(srvcCd="DP1110", srvcNm="요구불 계좌 입금", srvcAbrvtnNm="DP1110")
public DemandDepositDepositOutput demandDepositDepositService(...) {
    /*
     * @SPEC-START 3.1.1 거래금액 검증
     * ──────────────────────────────────────────
     * 조건: 거래금액 > 0
     * 처리: 거래금액이 0보다 큰 양수인지 확인
     * 예외: 거래금액이 0 또는 음수일 경우 예외 발생
     * @SPEC-END
     */
    if (in.getTxAmt() == null || in.getTxAmt().compareTo(BigDecimal.ZERO) <= 0) {
        throw new BizApplicationException("AAPSTE0001", new Object[] {"거래금액"});
    }
}
```

---

## 2. 출력 형식

### 2.1 Feature 파일 구조
```gherkin
@{서비스명} @{서비스코드}
Feature: {서비스한글명}

  Rule: {SPEC번호} {SPEC명}
    # 조건: {조건 내용}
    # 처리: {처리 내용}
    # 예외: {예외 내용}
    # 에러코드: {에러코드} (코드에서 추출)

  Rule: {SPEC번호} {SPEC명}
    # ...
```

### 2.2 출력 예시
```gherkin
@DemandDepositDeposit @DP1110
Feature: 요구불 계좌 입금

  Rule: 3.1.1 거래금액 검증
    # 조건: 거래금액 > 0
    # 처리: 거래금액이 0보다 큰 양수인지 확인
    # 예외: 거래금액이 0 또는 음수일 경우 예외 발생
    # 에러코드: AAPSTE0001

  Rule: 3.1.2 복합 입금 금액 검증
    # 조건: 현금입금금액 + 수표입금금액 + 대체입금금액 = 거래금액
    # 처리: 복합 입금 시 각 항목들의 합이 거래금액과 일치하는지 확인
    # 예외: 합이 일치하지 않을 경우 예외 발생
    # 에러코드: AAPSTE0002

  Rule: 3.1.3 조건부 필수값 검증
    # 조건: 대체입금금액이 있는 경우 출금계좌번호 필수
    # 처리: 대체입금금액이 있을 경우 출금계좌번호가 필수인지 확인
    # 예외: 출금계좌번호가 없을 경우 예외 발생
    # 에러코드: AAPSTE0003
    #
    # 조건: 수표입금금액이 있는 경우 수표번호, 수표발행은행코드 필수
    # 처리: 수표입금금액이 있을 경우 수표번호와 수표발행은행코드가 필수인지 확인
    # 예외: 수표번호 또는 수표발행은행코드가 없을 경우 예외 발생
    # 에러코드: AAPSTE0003
```

---

## 3. 규칙

### 3.1 태그 규칙
| 태그 유형 | 형식 | 예시 |
|-----------|------|------|
| 서비스명 태그 | @{PascalCase서비스명} | @DemandDepositDeposit |
| 서비스코드 태그 | @{서비스코드} | @DP1110 |

### 3.2 Rule 규칙
- 하나의 `@SPEC-START` ~ `@SPEC-END` 블록 = 하나의 Rule
- Rule 명은 `{SPEC번호} {SPEC명}` 형식
- SPEC 내용(조건/처리/예외)은 주석으로 보존
- 에러코드는 해당 SPEC 블록 직후의 `throw new BizApplicationException("에러코드", ...)` 에서 추출

### 3.3 SPEC 블록 내 복수 조건 처리
- 하나의 SPEC 블록에 여러 조건이 있을 경우, 모두 동일 Rule 내 주석으로 포함
- 빈 줄(`#`)로 각 조건 그룹 구분

### 3.4 Feature-level Background 금지
- Feature 레벨에 Background를 작성하지 않음
- Background는 Rule 레벨에서만 사용 (시나리오 작성 단계에서 추가)

---

## 4. SPEC 번호 체계
서비스 코드의 SPEC 번호 체계를 그대로 유지한다.

| 대분류 | 설명 |
|--------|------|
| 3.1.x | 시스템 검증 |
| 3.2.x | 승인/권한 |
| 3.3.x | 업무 처리 |
| 3.4.x | 통지/알림 |
| 3.5.x | 출력 조립 |

---

## 5. 주의사항
- 이 단계에서는 Scenario, Background를 작성하지 않음
- Rule과 SPEC 주석만 포함
- 시나리오 작성은 scenario_create_guide.md를 참조하여 별도 수행
