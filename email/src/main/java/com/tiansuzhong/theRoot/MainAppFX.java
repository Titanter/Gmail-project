package com.tiansuzhong.theRoot;

import java.io.IOException;
import java.util.Locale;
import java.util.ResourceBundle;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 
 * Starts the application
 *
 * @author Tian-Su Zhong
 */
public class MainAppFX extends Application{
    
    private final static Logger LOG = LoggerFactory.getLogger(MainAppFX.class);

    private Stage primaryStage;
    private Parent rootLayout;
    private Locale currentLocale;

    @Override
    public void start(Stage primaryStage) throws Exception {
        this.primaryStage = primaryStage;

        initRootLayout();

        this.primaryStage.setTitle(ResourceBundle.getBundle("MessagesBundle").getString("Title"));

        Scene scene = new Scene(rootLayout);
        primaryStage.setScene(scene);
        primaryStage.show();
        LOG.info("Program started");
    }

    /**
     * Load the layout and controller. When the RootLayoutController runs its
     * initialize method all the other containers are created.
     */
    public void initRootLayout() {

        currentLocale = Locale.getDefault();
        LOG.debug("Locale = " + currentLocale);
        // currentLocale = new Locale("fr", "CA");
        // currentLocale = Locale.CANADA_FRENCH;
        try {
            // Load root layout from fxml file.
            FXMLLoader loader = new FXMLLoader();
            loader.setResources(ResourceBundle.getBundle("MessagesBundle")); //, currentLocale));

            loader.setLocation(MainAppFX.class
                    .getResource("/fxml/RootLayout.fxml"));
            rootLayout = (AnchorPane) loader.load();

        } catch (IOException ex) {
            LOG.error(null, ex);
            errorAlert("initRootLayout()");
            Platform.exit();
        }
    }

    /**
     * Error message popup dialog
     *
     * @param msg
     */
    private void errorAlert(String msg) {
        Alert dialog = new Alert(Alert.AlertType.ERROR);
        dialog.setTitle(ResourceBundle.getBundle("MessagesBundle", currentLocale).getString("sqlError"));
        dialog.setHeaderText(ResourceBundle.getBundle("MessagesBundle", currentLocale).getString("sqlError"));
        dialog.setContentText(ResourceBundle.getBundle("MessagesBundle", currentLocale).getString(msg));
        dialog.show();
    }

    /**
     * Where it all begins
     *
     * @param args
     */
    public static void main(String[] args) {
        launch(args);
        System.exit(0);
    }
}
