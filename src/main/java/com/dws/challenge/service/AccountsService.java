package com.dws.challenge.service;

import com.dws.challenge.domain.Account;
import com.dws.challenge.repository.AccountsRepository;
import jakarta.validation.ValidationException;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
public class AccountsService {

  @Getter
  private final AccountsRepository accountsRepository;

  @Autowired
  NotificationService notificationService;

  @Autowired
  public AccountsService(AccountsRepository accountsRepository) {
    this.accountsRepository = accountsRepository;
  }

  public void createAccount(Account account) {
    this.accountsRepository.createAccount(account);
  }

  public Account getAccount(String accountId) {
    return this.accountsRepository.getAccount(accountId);
  }

  public void transfer(String senderAccountNumber, String payeeAccountNumber, BigDecimal amount) {

    if (senderAccountNumber == null ||
            senderAccountNumber.trim().isEmpty() ||
            payeeAccountNumber == null ||
            payeeAccountNumber.trim().isEmpty()) {
      throw new ValidationException("Both sender and payee account ids must be provided");
    }
    if (amount == null) {
      throw new ValidationException("Amount must be provided");
    }
    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new ValidationException("Transfer amount must be positive");
    }
    if (senderAccountNumber.equals(payeeAccountNumber)) {
      throw new ValidationException("Sender and payee must be different accounts");
    }

    Account sender = accountsRepository.getAccount(senderAccountNumber);
    Account payee = accountsRepository.getAccount(payeeAccountNumber);

    if (sender == null) {
      throw new ValidationException("Sender account not found for account Number: " + senderAccountNumber);
    }
    if (payee == null) {
      throw new ValidationException("Payee account not found for account Number: " + payeeAccountNumber);
    }

    BigDecimal senderBalance = sender.getBalance() == null ? BigDecimal.ZERO : sender.getBalance();

    if (senderBalance.compareTo(amount) < 0) {
      throw new RuntimeException("Insufficient balance in sender account: " + sender.getAccountId());
    }

    sender.setBalance(senderBalance.subtract(amount));
    BigDecimal payeeBalance = payee.getBalance() == null ? BigDecimal.ZERO : payee.getBalance();
    payee.setBalance(payeeBalance.add(amount));

    try {
      notificationService.notifyAboutTransfer(sender,
              String.format("Transferred %s to account %s", amount, payeeAccountNumber));
    } catch (Exception e) {
      log.warn("Failed to notify sender {}: {}", senderAccountNumber, e.getMessage());
    }

    try {
      notificationService.notifyAboutTransfer(payee,
              String.format("Received %s from account %s", amount, senderAccountNumber));
    } catch (Exception e) {
      log.warn("Failed to notify payee {}: {}", payeeAccountNumber, e.getMessage());
    }
  }
}
