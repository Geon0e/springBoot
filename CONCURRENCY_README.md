# 🚀 Java 동시성 제어 테스트 프로그램

이 프로그램은 Java에서 쓰레드를 사용한 동시성 제어를 테스트하고 학습할 수 있는 예제입니다.

## 📋 프로그램 구성

### 1. **BankAccount.java** - 동시성 문제가 있는 계좌 클래스
- `synchronized` 키워드 없음
- 여러 쓰레드가 동시에 접근할 때 잔액이 부정확할 수 있음
- 동시성 문제를 시연하기 위한 의도적인 지연 포함

### 2. **SafeBankAccount.java** - 동시성 문제가 해결된 안전한 계좌 클래스
- `synchronized` 키워드 사용
- 쓰레드 안전성 보장
- 동시성 문제 해결 방법 시연

### 3. **AccountWorker.java** - 계좌 작업을 수행하는 워커 쓰레드
- 입금과 출금을 번갈아가며 수행
- 각 작업마다 짧은 지연으로 쓰레드 간섭 시뮬레이션

### 4. **SafeAccountWorker.java** - 안전한 계좌용 워커 쓰레드
- `SafeBankAccount`와 함께 사용
- 동일한 작업 수행

### 5. **ConcurrencyTestController.java** - 웹 테스트 컨트롤러
- `/test-unsafe` - 동시성 문제가 있는 계좌 테스트
- `/test-safe` - 동시성 문제가 해결된 안전한 계좌 테스트
- `/test-executor` - ExecutorService를 사용한 고급 동시성 테스트

### 6. **ConcurrencyTest.java** - JUnit 테스트 클래스
- 자동화된 테스트로 동시성 문제 검증
- 다양한 시나리오 테스트

## 🧪 테스트 방법

### **웹 브라우저에서 테스트**

1. **동시성 문제가 있는 계좌 테스트:**
   ```
   http://localhost:8080/test-unsafe?threadCount=5&operationsPerThread=10
   ```

2. **동시성 문제가 해결된 안전한 계좌 테스트:**
   ```
   http://localhost:8080/test-safe?threadCount=5&operationsPerThread=10
   ```

3. **ExecutorService를 사용한 고급 동시성 테스트:**
   ```
   http://localhost:8080/test-executor?threadCount=5&operationsPerThread=10
   ```

### **JUnit 테스트 실행**

```bash
# Maven으로 테스트 실행
.\mvnw.cmd test

# 특정 테스트 클래스만 실행
.\mvnw.cmd test -Dtest=ConcurrencyTest
```

## 🔍 동시성 문제 시연

### **문제 상황:**
- 여러 쓰레드가 동시에 `deposit()` 또는 `withdraw()` 메서드 호출
- 각 메서드에서 `Thread.sleep(10)`으로 지연 발생
- 이 지연 동안 다른 쓰레드가 같은 변수에 접근
- 결과적으로 잔액이 부정확해짐

### **해결 방법:**
1. **synchronized 키워드 사용**
   ```java
   public synchronized void deposit(double amount) {
       // 메서드 전체가 동기화됨
   }
   ```

2. **ExecutorService 사용**
   - 쓰레드 풀 관리
   - 작업 큐와 스케줄링
   - 효율적인 리소스 관리

## 📊 예상 결과

### **동시성 문제가 있는 계좌:**
- 초기 잔액: 1000원
- 예상 최종 잔액: 1000 + (5 × 10 × 25) = 2250원
- 실제 최종 잔액: 2250원과 다를 수 있음 (동시성 문제)

### **동시성 문제가 해결된 안전한 계좌:**
- 초기 잔액: 1000원
- 예상 최종 잔액: 1000 + (5 × 10 × 25) = 2250원
- 실제 최종 잔액: 2250원 (정확함)

## 🎯 학습 포인트

1. **동시성 문제의 원인 이해**
   - Race Condition
   - Critical Section
   - 쓰레드 간섭

2. **해결 방법 학습**
   - `synchronized` 키워드
   - `volatile` 키워드
   - `Lock` 인터페이스
   - `AtomicInteger` 등

3. **고급 동시성 제어**
   - `ExecutorService`
   - `CompletableFuture`
   - `CountDownLatch`
   - `CyclicBarrier`

## 🚀 실행 방법

1. **Spring Boot 애플리케이션 실행:**
   ```bash
   .\mvnw.cmd spring-boot:run
   ```

2. **웹 브라우저에서 테스트:**
   - `http://localhost:8080/hello` - 기본 테스트
   - `http://localhost:8080/test-unsafe` - 동시성 문제 테스트
   - `http://localhost:8080/test-safe` - 안전한 동시성 테스트

3. **JUnit 테스트 실행:**
   ```bash
   .\mvnw.cmd test
   ```

## 💡 추가 개선 사항

- `ReentrantLock` 사용한 테스트 추가
- `AtomicInteger` 사용한 테스트 추가
- `CompletableFuture` 사용한 비동기 테스트 추가
- 성능 측정 및 비교 테스트 추가
- 데드락 시연 및 방지 방법 테스트 추가

---

**Happy Concurrency Testing! 🎉**
