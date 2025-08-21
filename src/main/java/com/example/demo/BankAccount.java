package com.example.demo;

/**
 * 동시성 문제가 있는 은행 계좌 클래스
 * 여러 쓰레드가 동시에 접근할 때 잔액이 부정확할 수 있음
 */
public class BankAccount {
    private String accountNumber;
    private double balance;
    
    public BankAccount(String accountNumber, double initialBalance) {
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }
    
    // 동시성 문제가 있는 메서드 (synchronized 없음)
    public void deposit(double amount) {
        double currentBalance = this.balance;
        try {
            // 쓰레드 간섭을 시뮬레이션하기 위한 지연
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        this.balance = currentBalance + amount;
    }
    
    // 동시성 문제가 있는 메서드 (synchronized 없음)
    public void withdraw(double amount) {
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
    
    public double getBalance() {
        return balance;
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
}
