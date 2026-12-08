module Wk11_Lab10_HwanhuiLee {
	requires javafx.controls;
	requires java.sql;
	
	opens ca.campusbank.atm to javafx.graphics, javafx.fxml;
	opens ca.campusbank.atm.model to javafx.base;
}
