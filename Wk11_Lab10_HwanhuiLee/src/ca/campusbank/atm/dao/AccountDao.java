package ca.campusbank.atm.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.service.PinHasher;

public class AccountDao {
	public Account findByCredentials(String number, String pin) throws SQLException {
		initializeDatabase();
		Connection connection = DatabaseConnection.getConnection();
		if (connection == null) {
			throw new SQLException("Could not connect to the database.");
		}
		String sql = "SELECT account_id, account_number, customer_name, balance FROM accounts WHERE account_number = ? AND pin_hash = ?";
		try (Connection conn = connection; PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setString(1, number.trim());
			statement.setString(2, PinHasher.sha256(pin));
			try (ResultSet result = statement.executeQuery()) {
				if (result.next()) {
					return new Account(result.getInt("account_id"), result.getString("account_number"), result.getString("customer_name"), result.getBigDecimal("balance"));
				}
			}
		}
		return null;
	}

	private void initializeDatabase() throws SQLException {
		Connection connection = DatabaseConnection.getConnection();
		if (connection == null) {
			throw new SQLException("Could not connect to the database.");
		}
		try (Connection conn = connection; java.sql.Statement statement = conn.createStatement()) {
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS accounts (account_id INT PRIMARY KEY AUTO_INCREMENT, account_number VARCHAR(20) NOT NULL UNIQUE, customer_name VARCHAR(100) NOT NULL, pin_hash VARCHAR(255) NOT NULL, balance DECIMAL(12,2) NOT NULL DEFAULT 0.00, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB");
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS transactions (transaction_id BIGINT PRIMARY KEY AUTO_INCREMENT, account_id INT NOT NULL, transaction_type VARCHAR(20) NOT NULL, amount DECIMAL(12,2) NOT NULL, balance_after DECIMAL(12,2) NOT NULL, transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (account_id) REFERENCES accounts(account_id)) ENGINE=InnoDB");
		}
	}

	public Account findById(int id) throws SQLException {
		Connection connection = DatabaseConnection.getConnection();
		if (connection == null) {
			throw new SQLException("Could not connect to the database.");
		}
		String sql = "SELECT account_id, account_number, customer_name, balance FROM accounts WHERE account_id = ?";
		try (Connection conn = connection; PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setInt(1, id);
			try (ResultSet result = statement.executeQuery()) {
				if (result.next()) {
					return new Account(result.getInt("account_id"), result.getString("account_number"), result.getString("customer_name"), result.getBigDecimal("balance"));
				}
			}
		}
		return null;
	}

	public Account updateBalance(int id, BigDecimal amount, String type) throws SQLException {
		Connection connection = DatabaseConnection.getConnection();
		if (connection == null) {
			throw new SQLException("Could not connect to the database.");
		}
		String selectSql = "SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE";
		String updateSql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
		String insertSql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after) VALUES (?, ?, ?, ?)";
		try (Connection conn = connection) {
			conn.setAutoCommit(false);
			try {
				BigDecimal balance;
				try (PreparedStatement select = conn.prepareStatement(selectSql)) {
					select.setInt(1, id);
					try (ResultSet result = select.executeQuery()) {
						if (!result.next()) {
							throw new SQLException("Account was not found.");
						}
						balance = result.getBigDecimal("balance");
					}
				}
				BigDecimal newBalance;
				if ("DEPOSIT".equals(type)) {
					newBalance = balance.add(amount);
				} else {
					if (balance.compareTo(amount) < 0) {
						throw new SQLException("Insufficient funds.");
					}
					newBalance = balance.subtract(amount);
				}
				try (PreparedStatement update = conn.prepareStatement(updateSql)) {
					update.setBigDecimal(1, newBalance);
					update.setInt(2, id);
					update.executeUpdate();
				}
				try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
					insert.setInt(1, id);
					insert.setString(2, type);
					insert.setBigDecimal(3, amount);
					insert.setBigDecimal(4, newBalance);
					insert.executeUpdate();
				}
				conn.commit();
				return findById(id);
			} catch (SQLException exception) {
				conn.rollback();
				throw exception;
			} finally {
				conn.setAutoCommit(true);
			}
		}
	}
}
