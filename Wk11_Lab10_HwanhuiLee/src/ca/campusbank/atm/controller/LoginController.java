package ca.campusbank.atm.controller;

import java.sql.SQLException;

import ca.campusbank.atm.model.Account;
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
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class LoginController {
	public void show(final Stage stage, final AtmService service) {
		Label title = new Label("Campus Bank ATM");
		Label accountLabel = new Label("Account number");
		final TextField accountField = new TextField();
		accountField.setPromptText("Enter account number");
		Label pinLabel = new Label("PIN");
		final PasswordField pinField = new PasswordField();
		pinField.setPromptText("Enter PIN");
		final Button loginButton = new Button("Login");
		final Label status = new Label("Ready");
		loginButton.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				final String number = accountField.getText().trim();
				final String pin = pinField.getText();
				if (number.length() == 0 || pin.length() == 0) {
					status.setText("Enter both account number and PIN.");
					return;
				}
				loginButton.setDisable(true);
				status.setText("Processing login...");
				Thread worker = new Thread(new Runnable() {
					@Override
					public void run() {
						try {
							final Account account = service.login(number, pin);
							Platform.runLater(new Runnable() {
								@Override
								public void run() {
									loginButton.setDisable(false);
									if (account == null) {
										status.setText("Account number or PIN is incorrect.");
									} else {
										new DashboardController().show(stage, service, account, LoginController.this);
									}
								}
							});
						} catch (final SQLException exception) {
							Platform.runLater(new Runnable() {
								@Override
								public void run() {
									loginButton.setDisable(false);
									status.setText("Database error. Check MySQL and try again.");
								}
							});
						} catch (final Exception exception) {
							Platform.runLater(new Runnable() {
								@Override
								public void run() {
									loginButton.setDisable(false);
									status.setText("Login could not be completed.");
								}
							});
						}
					}
				});
				worker.setDaemon(true);
				worker.start();
			}
		});
		GridPane pane = new GridPane();
		pane.setPadding(new Insets(24));
		pane.setHgap(12);
		pane.setVgap(12);
		pane.add(title, 0, 0, 2, 1);
		pane.add(accountLabel, 0, 1);
		pane.add(accountField, 1, 1);
		pane.add(pinLabel, 0, 2);
		pane.add(pinField, 1, 2);
		pane.add(loginButton, 0, 3, 2, 1);
		pane.add(status, 0, 4, 2, 1);
		GridPane.setHalignment(title, HPos.CENTER);
		GridPane.setHalignment(loginButton, HPos.CENTER);
		GridPane.setValignment(status, VPos.CENTER);
		accountField.setPrefColumnCount(22);
		pinField.setPrefColumnCount(22);
		stage.setTitle("Campus Bank ATM");
		stage.setScene(new Scene(pane, 520, 300));
		stage.show();
	}

}
