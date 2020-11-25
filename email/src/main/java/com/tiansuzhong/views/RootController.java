package com.tiansuzhong.views;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ResourceBundle;

import com.tiansuzhong.views.HTMLController;
import com.tiansuzhong.views.TableController;
import com.tiansuzhong.views.TreeController;
import com.tiansuzhong.main.MainAppFX;
import com.tiansuzhong.persistence.EmailDAO;
import com.tiansuzhong.persistence.EmailDAOImpl;
import javafx.application.Platform;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.layout.AnchorPane;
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

    public RootController() {
        emailDAO = new EmailDAOImpl();
    }

    @FXML
    private void initialize() {

        initUpperLeftLayout();
        initUpperRightLayout();
        initLowerLayout();

        // Tell the tree about the table
        setTableControllerToTree();

        try {
            treeController.displayTree();
            tableController.displayTheTable();
        } catch (SQLException ex) {
            LOG.error("initialize error", ex);
            errorAlert("initialize()");
            Platform.exit();
        }
    }

    /**
     * Send the reference to the tableController to the
 treeController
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

            LOG.info("here1");
            
            loader.setLocation(RootController.class
                    .getResource("src/main/resources/fxml/TreeLayout.fxml"));
            
            LOG.info("here2");
            
            AnchorPane treeView = (AnchorPane) loader.load();
            
            LOG.info("here3");

            // Give the controller the data object.
            treeController = loader.getController();
            treeController.setEmailDAO(emailDAO);
            
            LOG.info("here4");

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
