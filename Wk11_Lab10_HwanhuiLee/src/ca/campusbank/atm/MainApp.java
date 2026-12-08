package ca.campusbank.atm;

import ca.campusbank.atm.controller.LoginController;
import ca.campusbank.atm.service.AtmService;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp {
	public static void main(String[] args) {
		Application.launch(AtmWindow.class, args);
	}

	public static class AtmWindow extends Application {
		@Override
		public void start(Stage stage) {
			new LoginController().show(stage, new AtmService());
		}
	}
}
