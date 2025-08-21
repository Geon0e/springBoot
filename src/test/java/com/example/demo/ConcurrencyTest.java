package com.example.demo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 동시성 테스트를 위한 JUnit 테스트 클래스
 */
public class ConcurrencyTest {

    private BankAccount unsafeAccount;
    private SafeBankAccount safeAccount;
    private static final int THREAD_COUNT = 10;
    private static final int OPERATIONS_PER_THREAD = 100;

    @BeforeEach
    void setUp() {
        unsafeAccount = new BankAccount("TEST-001", 1000.0);
        safeAccount = new SafeBankAccount("TEST-002", 1000.0);
    }

    @Test
    @DisplayName("동시성 문제가 있는 계좌 테스트 - 잔액이 부정확할 수 있음")
    void testUnsafeConcurrency() throws InterruptedException {
        double initialBalance = unsafeAccount.getBalance();
        List<Thread> threads = new ArrayList<>();

        // 여러 쓰레드 생성 및 시작
        for (int i = 0; i < THREAD_COUNT; i++) {
            AccountWorker worker = new AccountWorker(unsafeAccount, "TestWorker-" + (i + 1), OPERATIONS_PER_THREAD);
            Thread thread = new Thread(worker);
            threads.add(thread);
            thread.start();
        }

        // 모든 쓰레드가 완료될 때까지 대기
        for (Thread thread : threads) {
            thread.join();
        }

        double finalBalance = unsafeAccount.getBalance();
        double expectedBalance = initialBalance + (THREAD_COUNT * OPERATIONS_PER_THREAD * 25); // 입금 100 - 출금 50 = +25

        System.out.println("🚨 동시성 문제가 있는 계좌 테스트 결과:");
        System.out.println("초기 잔액: " + initialBalance + "원");
        System.out.println("최종 잔액: " + finalBalance + "원");
        System.out.println("예상 잔액: " + expectedBalance + "원");
        System.out.println("차이: " + Math.abs(finalBalance - expectedBalance) + "원");

        // 동시성 문제로 인해 잔액이 부정확할 수 있음
        // assertNotEquals를 사용해서 차이가 있음을 확인
        assertNotEquals(expectedBalance, finalBalance, 
            "동시성 문제가 있어야 하는데 잔액이 정확합니다. 테스트 설정을 확인하세요.");
    }

    @Test
    @DisplayName("동시성 문제가 해결된 안전한 계좌 테스트 - 잔액이 정확해야 함")
    void testSafeConcurrency() throws InterruptedException {
        double initialBalance = safeAccount.getBalance();
        List<Thread> threads = new ArrayList<>();

        // 여러 쓰레드 생성 및 시작
        for (int i = 0; i < THREAD_COUNT; i++) {
            SafeAccountWorker worker = new SafeAccountWorker(safeAccount, "TestSafeWorker-" + (i + 1), OPERATIONS_PER_THREAD);
            Thread thread = new Thread(worker);
            threads.add(thread);
            thread.start();
        }

        // 모든 쓰레드가 완료될 때까지 대기
        for (Thread thread : threads) {
            thread.join();
        }

        double finalBalance = safeAccount.getBalance();
        double expectedBalance = initialBalance + (THREAD_COUNT * OPERATIONS_PER_THREAD * 25);

        System.out.println("✅ 동시성 문제가 해결된 안전한 계좌 테스트 결과:");
        System.out.println("초기 잔액: " + initialBalance + "원");
        System.out.println("최종 잔액: " + finalBalance + "원");
        System.out.println("예상 잔액: " + expectedBalance + "원");
        System.out.println("차이: " + Math.abs(finalBalance - expectedBalance) + "원");

        // synchronized를 사용해서 쓰레드 안전성이 보장되어야 함
        assertEquals(expectedBalance, finalBalance, 0.01, 
            "synchronized를 사용했는데도 잔액이 부정확합니다.");
    }

    @Test
    @DisplayName("ExecutorService를 사용한 고급 동시성 테스트")
    void testExecutorService() throws InterruptedException {
        double initialBalance = safeAccount.getBalance();
        
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<SafeAccountWorker> workers = new ArrayList<>();

        // 워커 작업들을 ExecutorService에 제출
        for (int i = 0; i < THREAD_COUNT; i++) {
            SafeAccountWorker worker = new SafeAccountWorker(safeAccount, "ExecutorTestWorker-" + (i + 1), OPERATIONS_PER_THREAD);
            workers.add(worker);
            executor.submit(worker);
        }

        // ExecutorService 종료 및 모든 작업 완료 대기
        executor.shutdown();
        boolean terminated = executor.awaitTermination(30, TimeUnit.SECONDS);
        
        if (!terminated) {
            executor.shutdownNow();
            fail("ExecutorService가 30초 내에 종료되지 않았습니다.");
        }

        double finalBalance = safeAccount.getBalance();
        double expectedBalance = initialBalance + (THREAD_COUNT * OPERATIONS_PER_THREAD * 25);

        System.out.println("🚀 ExecutorService를 사용한 고급 동시성 테스트 결과:");
        System.out.println("초기 잔액: " + initialBalance + "원");
        System.out.println("최종 잔액: " + finalBalance + "원");
        System.out.println("예상 잔액: " + expectedBalance + "원");
        System.out.println("차이: " + Math.abs(finalBalance - expectedBalance) + "원");

        // ExecutorService로 효율적인 쓰레드 관리와 동시성 제어
        assertEquals(expectedBalance, finalBalance, 0.01, 
            "ExecutorService를 사용했는데도 잔액이 부정확합니다.");
    }

    @Test
    @DisplayName("단일 쓰레드 테스트 - 동시성 문제 없음")
    void testSingleThread() {
        double initialBalance = unsafeAccount.getBalance();
        
        // 단일 쓰레드로 작업 수행
        AccountWorker worker = new AccountWorker(unsafeAccount, "SingleWorker", OPERATIONS_PER_THREAD);
        worker.run(); // 직접 실행 (새 쓰레드 생성 안함)

        double finalBalance = unsafeAccount.getBalance();
        double expectedBalance = initialBalance + (OPERATIONS_PER_THREAD * 25);

        System.out.println("📝 단일 쓰레드 테스트 결과:");
        System.out.println("초기 잔액: " + initialBalance + "원");
        System.out.println("최종 잔액: " + finalBalance + "원");
        System.out.println("예상 잔액: " + expectedBalance + "원");

        // 단일 쓰레드에서는 동시성 문제가 없어야 함
        assertEquals(expectedBalance, finalBalance, 0.01, 
            "단일 쓰레드에서도 잔액이 부정확합니다.");
    }
}
