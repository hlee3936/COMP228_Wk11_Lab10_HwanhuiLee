package ca.campusbank.atm.model;

import java.math.BigDecimal;

public class Account {
	private int accountId;
	private String accountNumber;
	private String customerName;
	private BigDecimal balance;

	public Account(int accountId, String accountNumber, String customerName, BigDecimal balance) {
		this.accountId = accountId;
		this.accountNumber = accountNumber;
		this.customerName = customerName;
		this.balance = balance;
	}

	public int getAccountId() {
		return accountId;
	}

	public void setAccountId(int accountId) {
		this.accountId = accountId;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}

	public static void validateAmount(BigDecimal amount) throws Exception {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new Exception("Enter an amount greater than zero.");
		}
		if (amount.scale() > 2) {
			throw new Exception("Enter no more than two decimal places.");
		}
	}
}
