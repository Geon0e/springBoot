package com.example.demo;

/**
 * 안전한 계좌에 입출금 작업을 수행하는 워커 쓰레드 클래스
 */
public class SafeAccountWorker implements Runnable {
    private SafeBankAccount account;
    private String workerName;
    private int operationCount;
    
    public SafeAccountWorker(SafeBankAccount account, String workerName, int operationCount) {
        this.account = account;
        this.workerName = workerName;
        this.operationCount = operationCount;
    }
    
    @Override
    public void run() {
        for (int i = 0; i < operationCount; i++) {
            // 입금과 출금을 번갈아가며 수행
            if (i % 2 == 0) {
                account.deposit(100);
                System.out.println(workerName + " - 입금: 100원, 잔액: " + account.getBalance());
            } else {
                account.withdraw(50);
                System.out.println(workerName + " - 출금: 50원, 잔액: " + account.getBalance());
            }
            
            try {
                Thread.sleep(5); // 작업 간 짧은 지연
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
