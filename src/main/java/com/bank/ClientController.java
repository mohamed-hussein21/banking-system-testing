package com.bank;

public class ClientController {

    private AccountService accountService;
    private double dailyTransferLimit = 1000.0;

    public ClientController(AccountService accountService) {
        this.accountService = accountService;
    }

    public String handleDeposit(String accountNumber, double amount) {
        if (accountService.processDeposit(accountNumber, amount)) {
            return "Deposit successful";
        }
        return "Deposit failed: Invalid amount or account closed";
    }

    public String handleWithdrawal(String accountNumber, double amount) {
        if (accountService.processWithdrawal(accountNumber, amount)) {
            return "Withdrawal successful";
        }
        return "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount";
    }

    public String handleTransfer(String sourceAccountNumber,
                                 String targetAccountNumber,
                                 double amount) {

        Account source = accountService.findAccount(sourceAccountNumber);
        Account target = accountService.findAccount(targetAccountNumber);

        if (source == null || target == null) {
            return "Transfer failed: Account not found";
        }

        if (source.transfer(target, amount, dailyTransferLimit)) {
            return "Transfer successful";
        }

        return "Transfer failed: Check status, balance, or transfer limit ($"
                + dailyTransferLimit + ")";
    }
}