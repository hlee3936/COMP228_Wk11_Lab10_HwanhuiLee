package ca.campusbank.atm.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.model.BankTransaction;
import ca.campusbank.atm.service.AtmService;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.HPos;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;

public class DashboardController {
	private AtmService service;
	private Account account;
	private Label balanceLabel;
	private Label statusLabel;
	private TextField amountField;
	private Button depositButton;
	private Button withdrawButton;
	private TableView<BankTransaction> transactionTable;

	public void show(Stage stage, AtmService service, Account account, LoginController loginController) {
		this.service = service;
		this.account = account;
		Label nameLabel = new Label("Welcome, " + account.getCustomerName());
		String number = account.getAccountNumber();
		String maskedNumber = number.length() > 4 ? "****" + number.substring(number.length() - 4) : number;
		Label accountLabel = new Label("Account: " + maskedNumber);
		balanceLabel = new Label("Balance: $" + account.getBalance().toPlainString());
		amountField = new TextField();
		amountField.setPromptText("Amount (e.g. 25.00)");
		depositButton = new Button("Deposit");
		withdrawButton = new Button("Withdraw");
		Button refreshButton = new Button("Refresh Balance");
		Button historyButton = new Button("Refresh History");
		Button logoutButton = new Button("Logout");
		statusLabel = new Label("Ready");
		Label historyLabel = new Label("Recent transactions");
		Label amountLabel = new Label("Transaction amount");
		transactionTable = createTransactionTable();
		depositButton.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				runTransaction(true);
			}
		});
		withdrawButton.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				runTransaction(false);
			}
		});
		refreshButton.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				refreshBalance();
			}
		});
		historyButton.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				loadHistory();
			}
		});
		logoutButton.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				loginController.show(stage, service);
			}
		});
		GridPane pane = new GridPane();
		pane.setPadding(new Insets(20));
		pane.setHgap(10);
		pane.setVgap(10);
		pane.add(nameLabel, 0, 0, 4, 1);
		pane.add(accountLabel, 0, 1, 2, 1);
		pane.add(balanceLabel, 2, 1, 2, 1);
		pane.add(amountLabel, 0, 2);
		pane.add(amountField, 1, 2);
		pane.add(depositButton, 2, 2);
		pane.add(withdrawButton, 3, 2);
		pane.add(refreshButton, 0, 3);
		pane.add(historyButton, 1, 3);
		pane.add(logoutButton, 3, 3);
		pane.add(statusLabel, 0, 4, 4, 1);
		pane.add(historyLabel, 0, 5, 4, 1);
		pane.add(transactionTable, 0, 6, 4, 1);
		GridPane.setHalignment(nameLabel, HPos.CENTER);
		GridPane.setHalignment(logoutButton, HPos.RIGHT);
		GridPane.setValignment(transactionTable, VPos.TOP);
		GridPane.setHgrow(transactionTable, Priority.ALWAYS);
		GridPane.setVgrow(transactionTable, Priority.ALWAYS);
		amountField.setPrefColumnCount(14);
		stage.setTitle("Campus Bank ATM Dashboard");
		stage.setScene(new Scene(pane, 820, 600));
		stage.show();
		loadHistory();
	}

	private TableView<BankTransaction> createTransactionTable() {
		TableView<BankTransaction> table = new TableView<BankTransaction>();
		table.setPlaceholder(new Label("No transactions recorded."));
		TableColumn<BankTransaction, Long> idColumn = new TableColumn<BankTransaction, Long>("ID");
		idColumn.setCellValueFactory(new PropertyValueFactory<BankTransaction, Long>("transactionId"));
		TableColumn<BankTransaction, LocalDateTime> timeColumn = new TableColumn<BankTransaction, LocalDateTime>("Date / Time");
		timeColumn.setCellValueFactory(new PropertyValueFactory<BankTransaction, LocalDateTime>("transactionTime"));
		TableColumn<BankTransaction, String> typeColumn = new TableColumn<BankTransaction, String>("Type");
		typeColumn.setCellValueFactory(new PropertyValueFactory<BankTransaction, String>("transactionType"));
		TableColumn<BankTransaction, BigDecimal> amountColumn = new TableColumn<BankTransaction, BigDecimal>("Amount");
		amountColumn.setCellValueFactory(new PropertyValueFactory<BankTransaction, BigDecimal>("amount"));
		TableColumn<BankTransaction, BigDecimal> balanceColumn = new TableColumn<BankTransaction, BigDecimal>("Balance After");
		balanceColumn.setCellValueFactory(new PropertyValueFactory<BankTransaction, BigDecimal>("balanceAfter"));
		table.getColumns().add(idColumn);
		table.getColumns().add(timeColumn);
		table.getColumns().add(typeColumn);
		table.getColumns().add(amountColumn);
		table.getColumns().add(balanceColumn);
		table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
		return table;
	}

	private void runTransaction(final boolean deposit) {
		final BigDecimal amount;
		try {
			amount = new BigDecimal(amountField.getText().trim());
		} catch (Exception exception) {
			statusLabel.setText("Enter a valid amount, such as 25.00.");
			return;
		}
		try {
			Account.validateAmount(amount);
		} catch (Exception exception) {
			statusLabel.setText(exception.getMessage());
			return;
		}
		depositButton.setDisable(true);
		withdrawButton.setDisable(true);
		statusLabel.setText("Processing transaction...");
		Thread worker = new Thread(new Runnable() {
			@Override
			public void run() {
				try {
					final Account updated;
					if (deposit) {
						updated = service.deposit(account.getAccountId(), amount);
					} else {
						updated = service.withdraw(account.getAccountId(), amount);
					}
					Platform.runLater(new Runnable() {
						@Override
						public void run() {
							account = updated;
							balanceLabel.setText("Balance: $" + account.getBalance().toPlainString());
							statusLabel.setText("Transaction successful.");
							finishTransaction();
							loadHistory();
						}
					});
				} catch (final SQLException exception) {
					Platform.runLater(new Runnable() {
						@Override
						public void run() {
							statusLabel.setText(exception.getMessage().contains("Insufficient funds") ? "Withdrawal rejected: insufficient funds." : "Database error. Transaction was not completed.");
							finishTransaction();
						}
					});
				} catch (final Exception exception) {
					Platform.runLater(new Runnable() {
						@Override
						public void run() {
							statusLabel.setText(exception.getMessage());
							finishTransaction();
						}
					});
				}
			}
		});
		worker.setDaemon(true);
		worker.start();
	}

	private void finishTransaction() {
		depositButton.setDisable(false);
		withdrawButton.setDisable(false);
		amountField.clear();
	}

	private void refreshBalance() {
		statusLabel.setText("Refreshing balance...");
		Thread worker = new Thread(new Runnable() {
			@Override
			public void run() {
				try {
					final Account refreshed = service.getAccount(account.getAccountId());
					Platform.runLater(new Runnable() {
						@Override
						public void run() {
							if (refreshed != null) {
								account = refreshed;
								balanceLabel.setText("Balance: $" + account.getBalance().toPlainString());
							}
							statusLabel.setText("Balance refreshed.");
						}
					});
				} catch (final SQLException exception) {
					Platform.runLater(new Runnable() {
						@Override
						public void run() {
							statusLabel.setText("Could not refresh balance. Check the database.");
						}
					});
				}
			}
		});
		worker.setDaemon(true);
		worker.start();
	}

	private void loadHistory() {
		statusLabel.setText("Loading transaction history...");
		Thread worker = new Thread(new Runnable() {
			@Override
			public void run() {
				try {
					final List<BankTransaction> transactions = service.getRecentTransactions(account.getAccountId());
					Platform.runLater(new Runnable() {
						@Override
						public void run() {
							transactionTable.getItems().setAll(transactions);
							if (transactions.isEmpty()) {
								statusLabel.setText("No transactions yet.");
							} else {
								statusLabel.setText("Transaction history loaded.");
							}
						}
					});
				} catch (final SQLException exception) {
					Platform.runLater(new Runnable() {
						@Override
						public void run() {
							statusLabel.setText("Could not load transaction history.");
						}
					});
				}
			}
		});
		worker.setDaemon(true);
		worker.start();
	}
}
