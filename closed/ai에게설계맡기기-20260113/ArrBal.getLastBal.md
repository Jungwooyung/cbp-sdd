# BaseAPI Method Spec: ArrBal.getLastBal

## 메타데이터

**API 클래스**: `ArrBal`
**메소드명**: `getLastBal`
**패키지**: `bankware.cloud.rbs.settlement.arrangementbalance.interfaces`
**분류**: 조회 API

---

## 시그니처

```java
BigDecimal getLastBal()
```

---

## 설명

계약 잔액의 최종 잔액(Last Balance)을 조회합니다.
특정 금액 유형(원금, 이자 등)의 현재 잔액을 반환합니다.
거래 후 잔액 출력, 잔액 검증 등에 사용됩니다.

---

## 입력 파라미터

파라미터 없음

---

## 반환값

**타입**: `BigDecimal`
**설명**: 최종 잔액

**Null 가능성**: No (잔액이 0인 경우 BigDecimal.ZERO 반환)

---

## 예외

예외 없음 (조회 메소드)

---

## 사용 예시

### 예시 1: 입금 후 계좌 잔액 조회

```java
// DpstDpstSvc에서 입금 후 계좌 잔액 출력 (Line 829)

// 1. 거래 생성 후 계약과 통화 코드 준비
ArrReal arr = tx.getArr();
String crncyCd = in.getCrncyCd();

// 2. 원금 잔액 조회
ArrBal arrBal = arrBalMngr.getArrPrincipalBal(arr, crncyCd);

// 3. 최종 잔액 조회
BigDecimal lastBal = arrBal.getLastBal();

// 4. 출력 객체에 설정
out.setAcctBal(lastBal);
```

---

## 관련 API

- [ArrBalMngr.getArrPrincipalBal](ArrBalMngr.getArrPrincipalBal.md) - 계약 원금 잔액 객체 조회
- [ArrTx.getTxAfBal](ArrTx.getTxAfBal.md) - 거래 후 잔액 조회

---

## ArrBal 객체 조회 방법

잔액 객체는 ArrBalMngr를 통해 조회합니다:

```java
// 1. 원금 잔액 조회
ArrBal principalBal = arrBalMngr.getArrPrincipalBal(arr, crncyCd);
BigDecimal bal = principalBal.getLastBal();

// 2. 특정 금액 유형 잔액 조회
ArrBal specificBal = arrBalMngr.getArrBal(arr, crncyCd, amtTpCd);
BigDecimal bal2 = specificBal.getLastBal();
```

---

## 잔액 유형

계약에는 여러 유형의 잔액이 관리됩니다:
- **원금 잔액** (PRNCPL): 기본 원금
- **이자 잔액** (INT): 미지급 이자
- **수수료 잔액** (FEE): 미납 수수료
- 기타 금액 유형별 잔액

---

## 주의사항

- ArrBal 객체는 ArrBalMngr를 통해 먼저 조회해야 합니다
- 반환값은 BigDecimal 타입이므로 금액 연산 시 적절한 메소드를 사용해야 합니다
- 잔액은 통화별로 관리되므로 통화 코드를 함께 지정해야 합니다
- 최종 잔액은 최신 거래까지 반영된 값입니다
