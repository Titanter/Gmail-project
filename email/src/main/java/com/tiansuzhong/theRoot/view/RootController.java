package com.tiansuzhong.theRoot.view;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ResourceBundle;

import com.tiansuzhong.html.view.HTMLController;
import com.tiansuzhong.table.view.TableController;
import com.tiansuzhong.tree.view.TreeController;
import com.tiansuzhong.theRoot.persistence.EmailDAO;
import com.tiansuzhong.theRoot.persistence.EmailDAOImpl;
import javafx.application.Platform;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RootController {

    private final static Logger LOG = LoggerFactory.getLogger(RootController.class);

    @FXML
    private AnchorPane upperLeftSplit;

    @FXML
    private AnchorPane upperRightSplit;

    @FXML
    private AnchorPane lowerSplit;

    @FXML
    private ResourceBundle resources;

    private final EmailDAO emailDAO;
    private TreeController treeController;
    private TableController tableController;
    private HTMLController HTMLController;

    public RootController() throws IOException {
        emailDAO = new EmailDAOImpl();
    }

    @FXML
    private void initialize() {

        initUpperLeftLayout();
        initUpperRightLayout();
        initLowerLayout();

        // Tell the tree about the table
        setTableControllerToTree();
        
        tableController.setHTMLController(HTMLController);

        try {
            treeController.displayTree();
            tableController.displayFullTable();
        } catch (SQLException ex) {
            LOG.error("initialize error", ex);
            errorAlert("initialize()");
            Platform.exit();
        }
    }

    /**
     * Send the reference to the tableController to the treeController
     */
    private void setTableControllerToTree() {
        treeController.setTableController(tableController);
    }

    /**
     * The TreeView Layout
     */
    private void initUpperLeftLayout() {
        try {

            FXMLLoader loader = new FXMLLoader();
            loader.setResources(resources);

            loader.setLocation(RootController.class
                    .getResource("/fxml/TreeLayout.fxml"));

            AnchorPane treeView = (AnchorPane) loader.load();

            // Give the controller the data object.
            treeController = loader.getController();
            treeController.setEmailDAO(emailDAO);

            upperLeftSplit.getChildren().add(treeView);
        } catch (IOException ex) {
            LOG.error("initUpperLeftLayout error", ex);
            errorAlert("initUpperLeftLayout()");
            Platform.exit();
        }
    }

    /**
     * The TableView Layout
     */
    private void initUpperRightLayout() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setResources(resources);

            loader.setLocation(RootController.class
                    .getResource("/fxml/TableLayout.fxml"));
            AnchorPane tableView = (AnchorPane) loader.load();

            // Give the controller the data object.
            tableController = loader.getController();
            tableController.setEmailDAO(emailDAO);

            upperRightSplit.getChildren().add(tableView);
        } catch (SQLException | IOException ex) {
            LOG.error("initUpperRightLayout error", ex);
            errorAlert("initUpperRightLayout()");
            Platform.exit();
        }
    }

    /**
     * The HTMLEditor Layout
     */
    private void initLowerLayout() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setResources(resources);

            loader.setLocation(RootController.class
                    .getResource("/fxml/HTMLLayout.fxml"));
            AnchorPane htmlView = (AnchorPane) loader.load();

            // Give the controller the data object.
            HTMLController = loader.getController();
            HTMLController.setEmailDAO(emailDAO);

            lowerSplit.getChildren().add(htmlView);
        } catch (IOException ex) {
            LOG.error("initLowerRightLayout error", ex);
            errorAlert("initLowerRightLayout()");
            Platform.exit();
        }
    }

    private void initChangeConfig() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setResources(resources);
            
            loader.setLocation(RootController.class
                    .getResource("/fxml/ChangeConfigLayout.fxml"));
            Parent changeConfigView = (Parent) loader.load();
            
            Stage stage = new Stage();
            stage.setTitle(ResourceBundle.getBundle("MessagesBundle").getString("ChangeConfig"));
            stage.setScene(new Scene(changeConfigView));
            stage.show();
            
        } catch (IOException ex) {
            LOG.error(null, ex);
            errorAlert("initChangeConfig()");
            Platform.exit();
        }
    }

    private void initNewEmail() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setResources(resources);

            loader.setLocation(RootController.class
                    .getResource("/fxml/NewEmailLayout.fxml"));
            Parent newEmailView = (Parent) loader.load();

            Stage stage = new Stage();
            stage.setTitle(ResourceBundle.getBundle("MessagesBundle").getString("NewEmail"));
            stage.setScene(new Scene(newEmailView));
            stage.show();
            
        } catch (IOException ex) {
            LOG.error(null, ex);
            errorAlert("initNewEmail()");
            Platform.exit();
        }
    }

    @FXML
    private void handleNewEmail() {
        LOG.info("handleNewEmail called");
        initNewEmail();
    }

    @FXML
    private void handleChangeConfig() {
        LOG.info("handleChangeConfig called");
        initChangeConfig();
    }

    /**
     * Closes the application.
     */
    @FXML
    private void handleExit() {
        Platform.exit();
    }

    @FXML
    private void handleSaveAttachment() {
        LOG.info("handleSaveAttachment called");
    }

    /**
     * Opens an about dialog.
     */
    @FXML
    private void handleAbout() {

        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle(resources.getString("AboutTitle"));
        dialog.setHeaderText(resources.getString("AboutText"));
        dialog.setContentText(resources.getString("AboutSubtext"));
        dialog.show();
    }

    /**
     * Error message popup dialog
     *
     * @param msg
     */
    private void errorAlert(String msg) {
        Alert dialog = new Alert(Alert.AlertType.ERROR);
        dialog.setTitle(resources.getString("sqlError"));
        dialog.setHeaderText(resources.getString("sqlError"));
        dialog.setContentText(resources.getString(msg));
        dialog.show();
    }

}
