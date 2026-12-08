package ca.campusbank.atm.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import ca.campusbank.atm.model.BankTransaction;

public class TransactionDao {
	public List<BankTransaction> findRecentByAccountId(int id) throws SQLException {
		List<BankTransaction> transactions = new ArrayList<BankTransaction>();
		Connection connection = DatabaseConnection.getConnection();
		if (connection == null) {
			throw new SQLException("Could not connect to the database.");
		}
		String sql = "SELECT transaction_id, transaction_type, amount, balance_after, transaction_time FROM transactions WHERE account_id = ? ORDER BY transaction_time DESC, transaction_id DESC";
		try (Connection conn = connection; PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setInt(1, id);
			try (ResultSet result = statement.executeQuery()) {
				while (result.next()) {
					Timestamp time = result.getTimestamp("transaction_time");
					transactions.add(new BankTransaction(result.getLong("transaction_id"), result.getString("transaction_type"), result.getBigDecimal("amount"), result.getBigDecimal("balance_after"), time.toLocalDateTime()));
				}
			}
		}
		return transactions;
	}
}
