package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@RestController
public class ConcurrencyTestController {

    /**
     * 동시성 문제가 있는 계좌 테스트
     * 여러 쓰레드가 동시에 입출금을 수행할 때 잔액이 부정확할 수 있음
     */
    @GetMapping("/test-unsafe")
    public String testUnsafeConcurrency(@RequestParam(defaultValue = "5") int threadCount,
                                       @RequestParam(defaultValue = "10") int operationsPerThread) {
        BankAccount account = new BankAccount("12345", 1000.0);
        double initialBalance = account.getBalance();
        
        List<Thread> threads = new ArrayList<>();
        
        // 여러 쓰레드 생성 및 시작
        for (int i = 0; i < threadCount; i++) {
            AccountWorker worker = new AccountWorker(account, "Worker-" + (i + 1), operationsPerThread);
            Thread thread = new Thread(worker);
            threads.add(thread);
            thread.start();
        }
        
        // 모든 쓰레드가 완료될 때까지 대기
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        double finalBalance = account.getBalance();
        double expectedBalance = initialBalance + (threadCount * operationsPerThread * 25); // 입금 100 - 출금 50 = +25
        
        return String.format("""
            🚨 동시성 문제가 있는 계좌 테스트 결과:
            
            초기 잔액: %.2f원
            최종 잔액: %.2f원
            예상 잔액: %.2f원
            차이: %.2f원
            
            💡 동시성 문제로 인해 잔액이 부정확합니다!
            """, initialBalance, finalBalance, expectedBalance, Math.abs(finalBalance - expectedBalance));
    }

    /**
     * 동시성 문제가 해결된 안전한 계좌 테스트
     * synchronized를 사용해서 쓰레드 안전성 보장
     */
    @GetMapping("/test-safe")
    public String testSafeConcurrency(@RequestParam(defaultValue = "5") int threadCount,
                                     @RequestParam(defaultValue = "10") int operationsPerThread) {
        SafeBankAccount account = new SafeBankAccount("67890", 1000.0);
        double initialBalance = account.getBalance();
        
        List<Thread> threads = new ArrayList<>();
        
        // 여러 쓰레드 생성 및 시작
        for (int i = 0; i < threadCount; i++) {
            SafeAccountWorker worker = new SafeAccountWorker(account, "SafeWorker-" + (i + 1), operationsPerThread);
            Thread thread = new Thread(worker);
            threads.add(thread);
            thread.start();
        }
        
        // 모든 쓰레드가 완료될 때까지 대기
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        double finalBalance = account.getBalance();
        double expectedBalance = initialBalance + (threadCount * operationsPerThread * 25); // 입금 100 - 출금 50 = +25
        
        return String.format("""
            ✅ 동시성 문제가 해결된 안전한 계좌 테스트 결과:
            
            초기 잔액: %.2f원
            최종 잔액: %.2f원
            예상 잔액: %.2f원
            차이: %.2f원
            
            🎉 synchronized를 사용해서 쓰레드 안전성이 보장됩니다!
            """, initialBalance, finalBalance, expectedBalance, Math.abs(finalBalance - expectedBalance));
    }

    /**
     * ExecutorService를 사용한 고급 동시성 테스트
     */
    @GetMapping("/test-executor")
    public String testExecutorService(@RequestParam(defaultValue = "5") int threadCount,
                                    @RequestParam(defaultValue = "10") int operationsPerThread) {
        SafeBankAccount account = new SafeBankAccount("11111", 1000.0);
        double initialBalance = account.getBalance();
        
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<SafeAccountWorker> workers = new ArrayList<>();
        
        // 워커 작업들을 ExecutorService에 제출
        for (int i = 0; i < threadCount; i++) {
            SafeAccountWorker worker = new SafeAccountWorker(account, "ExecutorWorker-" + (i + 1), operationsPerThread);
            workers.add(worker);
            executor.submit(worker);
        }
        
        // ExecutorService 종료 및 모든 작업 완료 대기
        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        
        double finalBalance = account.getBalance();
        double expectedBalance = initialBalance + (threadCount * operationsPerThread * 25);
        
        return String.format("""
            🚀 ExecutorService를 사용한 고급 동시성 테스트 결과:
            
            초기 잔액: %.2f원
            최종 잔액: %.2f원
            예상 잔액: %.2f원
            차이: %.2f원
            
            💪 ExecutorService로 효율적인 쓰레드 관리와 동시성 제어!
            """, initialBalance, finalBalance, expectedBalance, Math.abs(finalBalance - expectedBalance));
    }
}
