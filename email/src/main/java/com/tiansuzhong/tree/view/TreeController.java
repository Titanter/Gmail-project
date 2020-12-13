package com.tiansuzhong.tree.view;

import java.sql.SQLException;
import java.util.ResourceBundle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.image.ImageView;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

import com.tiansuzhong.table.view.TableController;
import com.tiansuzhong.theRoot.properties.FolderTreeFXBean;
import com.tiansuzhong.theRoot.persistence.EmailDAO;
import java.util.logging.Level;
import javafx.event.EventHandler;
import javafx.scene.input.DragEvent;
import javafx.scene.input.MouseEvent;

/**
 * Folder Tree FXML Controller
 *
 * @author Tian-Su Zhong
 *
 */
public class TreeController {

    private final static Logger LOG = LoggerFactory.getLogger(TreeController.class);

    private EmailDAO emailDAO;

    private TableController tableController;

    @FXML
    private TreeView<FolderTreeFXBean> treeView;

    @FXML
    private ResourceBundle resources;

    /**
     * Initializes the controller class. This method is automatically called
     * after the fxml file has been loaded.
     */
    @FXML
    private void initialize() {

        FolderTreeFXBean rootFolder = new FolderTreeFXBean();

        rootFolder.setFolderName(resources.getString("Folders"));

        treeView.setRoot(new TreeItem<>(rootFolder));

        treeView.setCellFactory((e) -> new TreeCell<FolderTreeFXBean>() {
            @Override
            protected void updateItem(FolderTreeFXBean item, boolean empty) {
                super.updateItem(item, empty);
                if (item != null) {
                    setText(item.getFolderName());
                    setGraphic(getTreeItem().getGraphic());
                    addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
                        @Override
                        public void handle(MouseEvent event) {
                            try {
                                showFolderEmails(item);
                            } catch (SQLException ex) {
                                java.util.logging.Logger.getLogger(TreeController.class.getName()).log(Level.SEVERE, null, ex);
                            }
                        }
                    });
                } else {
                    setText("");
                    setGraphic(null);
                }
            }
        });

    }

    /**
     * When a drag is detected the control at the start of the drag is accessed
     * to determine what will be dragged.
     *
     * SceneBuilder writes the event as ActionEvent that you must change to the
     * proper event type that in this case is DragEvent
     *
     * @param event
     */
    @FXML
    private void dragDropped(DragEvent event) {
        LOG.debug("Tree Drag Drop");
        Dragboard db = event.getDragboard();
        boolean success = false;
        if (event.getDragboard().hasString()) {
            String text = db.getString();
            LOG.debug("Table ID: " + text);
            success = true;
        }
        event.setDropCompleted(success);
        event.consume();
    }

    /**
     * Supports dragging from another component
     *
     * @param event
     */
    @FXML
    private void dragOver(DragEvent event) {
        /* data is dragged over the target */
        LOG.debug("onDragOver");

        // Accept it only if it is not dragged from the same control and if it
        // has a string data
        if (event.getGestureSource() != treeView && event.getDragboard().hasString()) {
            // allow for both copying and moving, whatever user chooses
            event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
        }
        event.consume();
    }

    /**
     * The RootLayoutController calls this method to provide a reference to the
     * EmailDAO object.
     *
     * @param emailDAO
     */
    public void setEmailDAO(EmailDAO emailDAO) {
        this.emailDAO = emailDAO;
    }

    /**
     * The RootLayoutController calls this method to provide a reference to the
     * TableController from which it can request a reference to the TreeView.
     * With theTreeView reference it can change the selection in the TableView.
     *
     * @param tableController
     */
    public void setTableController(TableController tableController) {
        this.tableController = tableController;
    }

    /**
     * Build the tree from the database
     *
     * @throws SQLException
     */
    public void displayTree() throws SQLException {

        // Retrieve the list of folders
        ObservableList<FolderTreeFXBean> folders = emailDAO.findAllFolders();

        // Build an item for each folder and add it to the root
        if (folders != null) {
            folders.stream().map((fd) -> new TreeItem<>(fd)).map((item) -> {
                item.setGraphic(new ImageView(getClass().getResource("/images/folderimg.png").toExternalForm()));
                return item;
            }).forEachOrdered((item) -> {
                treeView.getRoot().getChildren().add(item);
            });
        }

        // Open the tree
        treeView.getRoot().setExpanded(true);
    }

    private void showFolderEmails(FolderTreeFXBean bean) throws SQLException {
        if (bean.getFolderName().equals("Inbox")) {
            LOG.info("onClickInbox clicked");
            this.tableController.displayInboxTable();
        } else if (bean.getFolderName().equals("Sent")) {
            LOG.info("onClickSent clicked");
            this.tableController.displaySentTable();
        } else if (bean.getFolderName().equals("Drafts")) {
            LOG.info("onClickDrafts clicked");
            this.tableController.displayDraftsTable();
        } else if (bean.getFolderName().equals("Deleted")) {
            LOG.info("onClickDeleted clicked");
            this.tableController.displayDeletedTable();
        }
    }
}
