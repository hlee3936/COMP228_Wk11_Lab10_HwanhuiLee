package ca.campusbank.atm.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import ca.campusbank.atm.dao.AccountDao;
import ca.campusbank.atm.dao.TransactionDao;
import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.model.BankTransaction;

public class AtmService {
	private final AccountDao accounts = new AccountDao();
	// creating an object of AccountDao class.

	private final TransactionDao transactions = new TransactionDao();

	public Account login(String number, String pin) throws SQLException {
		return accounts.findByCredentials(number, pin);
	}

	public Account getAccount(int id) throws SQLException {
		return accounts.findById(id);
	}

	public List<BankTransaction> getRecentTransactions(int id) throws SQLException {
		return transactions.findRecentByAccountId(id);
	}

	public Account deposit(int id, BigDecimal amount) throws Exception {
		return process(id, amount, "DEPOSIT");
	}

	public Account withdraw(int id, BigDecimal amount) throws Exception {
		return process(id, amount, "WITHDRAWAL");
	}

	private Account process(int id, BigDecimal amount, String type) throws Exception {
		validate(amount);
		return accounts.updateBalance(id, amount, type);
	}

	private void validate(BigDecimal amount) throws Exception {
		Account.validateAmount(amount);
	}
}
