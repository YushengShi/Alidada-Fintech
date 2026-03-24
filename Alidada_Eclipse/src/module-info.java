/**
 * 
 */
/**
 * 
 */
module Alidada_Eclipse {
	requires java.desktop;
	requires java.logging;
	requires java.sql;
	requires javafx.fxml;
	requires javafx.controls;
	opens app to javafx.graphics;
	opens ui.login_system to javafx.fxml;
	opens ui.homePage to javafx.fxml;
	opens ui.transactionPage to javafx.fxml;
	
	opens ui.accountPage to javafx.fxml;
	exports ui.accountPage;
	
	opens ui.sendrequestPage to javafx.fxml;
	exports ui.sendrequestPage;
	
	opens model to javafx.base, javafx.fxml;
	requires javafx.graphics;
	
	opens ui.offerPage to javafx.fxml;
	requires java.prefs;
}
