package com.example.demo;

/**
 * 동시성 문제가 해결된 안전한 은행 계좌 클래스
 * synchronized 키워드를 사용해서 쓰레드 안전성 보장
 */
public class SafeBankAccount {
    private String accountNumber;
    private double balance;
    
    public SafeBankAccount(String accountNumber, double initialBalance) {
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }
    
    // synchronized를 사용해서 동시성 문제 해결
    public synchronized void deposit(double amount) {
        double currentBalance = this.balance;
        try {
            // 쓰레드 간섭을 시뮬레이션하기 위한 지연
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        this.balance = currentBalance + amount;
    }
    
    // synchronized를 사용해서 동시성 문제 해결
    public synchronized void withdraw(double amount) {
        if (balance >= amount) {
            double currentBalance = this.balance;
            try {
                // 쓰레드 간섭을 시뮬레이션하기 위한 지연
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            this.balance = currentBalance - amount;
        }
    }
    
    public synchronized double getBalance() {
        return balance;
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
}
