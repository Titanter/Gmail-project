package com.tiansuzhong.table.view;

import java.sql.SQLException;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;

import com.tiansuzhong.theRoot.properties.EmailTableFXBean;
import com.tiansuzhong.theRoot.persistence.EmailDAO;
import javafx.event.EventHandler;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * This controller began its life as part of a standalone display of a container
 * with a menu, tool bar and HTML editor. It is now part of another container.
 *
 * A method was added to allow access to the TreeView object.
 *
 * I18N is added but the HTMLEditor will only appear in a target language if the
 * program runs on an OS in that language.
 *
 * @author Ken Fogel
 * @version 1.1
 *
 */
public class TableController {
    
    private final static Logger LOG = LoggerFactory.getLogger(TableController.class);

    private EmailDAO emailDAO;

    @FXML
    private ResourceBundle resources;

    @FXML
    private AnchorPane emailFXTable;

    @FXML
    private TableView<EmailTableFXBean> emailDataTable;

    @FXML
    private TableColumn<EmailTableFXBean, Number> idColumn;

    @FXML
    private TableColumn<EmailTableFXBean, String> fromColumn;

    @FXML
    private TableColumn<EmailTableFXBean, String> subjectColumn;

    @FXML
    private TableColumn<EmailTableFXBean, String> sendDateColumn;

    /**
     * Initializes the controller class. This method is automatically called
     * after the fxml file has been loaded.
     */
    @FXML
    public void initialize() {

        // Connects the property in the EmailTableFXBean object to the column in the
        // table
        idColumn.setCellValueFactory(cellData -> cellData.getValue()
                .idProperty());
        fromColumn.setCellValueFactory(cellData -> cellData.getValue()
                .fromProperty());
        subjectColumn.setCellValueFactory(cellData -> cellData.getValue()
                .subjectProperty());
        sendDateColumn.setCellValueFactory(cellData -> cellData.getValue()
                .sendDateProperty());

        adjustColumnWidths();

        // Listen for selection changes and show the emailDataTable details when
        // changed.
        emailDataTable
                .getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, oldValue, newValue) -> showEmailTableDetails(newValue));
    }

    /**
     * When you select and drag a row this method is called and places the ID in
     * the Clipboard
     *
     * @param event
     */
    @FXML
    private void dragDetected(MouseEvent event) {
        String selected = "" + emailDataTable.getSelectionModel().getSelectedItem().getId();
        LOG.debug("Selected row ID: " + selected);
        if (selected != null) {
            Dragboard db = emailDataTable.startDragAndDrop(TransferMode.ANY);
            ClipboardContent content = new ClipboardContent();
            content.putString(selected);
            db.setContent(content);
            event.consume();
        }

    }

    /**
     * The RootLayoutController calls this method to provide a reference to the
     * EmailDAO object.
     *
     * @param emailDAO
     * @throws SQLException
     */
    public void setEmailDAO(EmailDAO emailDAO) throws SQLException {
        this.emailDAO = emailDAO;
    }

    /**
     * The table displays the emailTable data
     *
     * @throws SQLException
     */
    public void displayTheTable() throws SQLException {
        // Add observable list data to the table
        emailDataTable.setItems(this.emailDAO.findAllEmails());
    }

    /**
     * The TreeController needs a reference to the this controller. With
     * that reference it can call this method to retrieve a reference to the
     * TableView and change its selection
     *
     * @return
     */
    public TableView<EmailTableFXBean> getEmailTable() {
        return emailDataTable;
    }

    /**
     * Sets the width of the columns based on a percentage of the overall width
     *
     * This needs to enhanced so that it uses the width of the anchor pane it is
     * in and then changes the width as the table grows.
     */
    private void adjustColumnWidths() {
        // Get the current width of the table
        double width = emailFXTable.getPrefWidth();
        // Set width of each column
        idColumn.setPrefWidth(width * .05);
        fromColumn.setPrefWidth(width * .15);
        subjectColumn.setPrefWidth(width * .15);
        sendDateColumn.setPrefWidth(width * .05);
    }

    /**
     * To be able to test the selection handler for the table, this method
     * displays the EmailTableFXBean object that corresponds to the selected row.
     *
     * @param emailTableData
     */
    private void showEmailTableDetails(EmailTableFXBean emailTableData) {
        LOG.info("showEmailTableDetails\n" + emailTableData);
    }

}
