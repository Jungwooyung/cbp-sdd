# cucumber에서 작동하는 테스트시나리오 작성

| 항목 | 내용 |
|------|------|
| 작성자 | @wooyung.jung |
| 작성일 | 2026-01-13 |

## 변경 이력

| 날짜 | 작성자 | 내용 |
|------|--------|------|
| 2026-01-13 | @wooyung.jung | 최초 작성 |


## 문맥
- 거래를 구현한 서비스프로그램과 하위 호출구조까지 포함하여 업무처리 정당성을 확인하는 cucumber test framework 기반 테스트자동화
- cucumber.js
- LLM: qwen3-coder-30b-awq
- 작업툴: vs code + continue


## 문제의 정의
서비스에서 처리하는 spec에 대한 테스트시나리오 coverage가 부족하다. 
qwen3-coder의 성능 상 서비스 단위의 시나리오를 모두 도출하는 것은 context가 부족한 것 같다. 

## 