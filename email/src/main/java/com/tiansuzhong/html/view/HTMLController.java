package com.tiansuzhong.html.view;

import com.tiansuzhong.table.view.TableController;
import java.sql.SQLException;
import java.util.ResourceBundle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.tiansuzhong.theRoot.persistence.EmailDAO;
import com.tiansuzhong.theRoot.properties.EmailTableFXBean;
import javafx.application.Platform;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextField;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.web.HTMLEditor;

/**
 * Email Viewer FXML Controller class
 * 
 * @author Tian-Su Zhong
 *
 */
public class HTMLController {

    private final static Logger LOG = LoggerFactory.getLogger(HTMLController.class);

    private EmailDAO emailDAO;
    
    @FXML
    private TextField htmlFrom;
    
    @FXML
    private TextField htmlCC;
    
    @FXML
    private TextField htmlDate;
    
    @FXML
    private TextField htmlSubject;

    @FXML
    private HTMLEditor HTMLEditor;

    @FXML
    private ResourceBundle resources;

    /**
     * This method prevents dropping the value on anything but the
     * FXHTMLEditor,
     *
     * SceneBuilder writes the event as ActionEvent that you must change to the
     * proper event type that in this case is DragEvent
     *
     * @param event
     */
    @FXML
    private void dragOver(DragEvent event) {
        /* data is dragged over the target */
        LOG.debug("onDragOver");

        // Accept it only if it is not dragged from the same control and if it
        // has a string data
        if (event.getGestureSource() != HTMLEditor && event.getDragboard().hasString()) {
            // allow for both copying and moving, whatever user chooses
            event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
        }
        event.consume();
    }

    /**
     * When the mouse is released over the FXHTMLEditor the value is written to
     * the editor.
     *
     * SceneBuilder writes the event as ActionEvent that you must change to the
     * proper event type that in this case is DragEvent
     *
     * @param event
     */
    @FXML
    private void dragDropped(DragEvent event) {
        LOG.debug("onDragDropped");
        Dragboard db = event.getDragboard();
        boolean success = false;
        if (db.hasString()) {
            HTMLEditor.setHtmlText(db.getString());
            success = true;
        }
        //let the source know whether the string was successfully transferred
        // and used
        event.setDropCompleted(success);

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
     * Displays the email information of the selection
     */
    public void displayEmail(EmailTableFXBean emailTableData) {
        
        htmlFrom.setText(emailTableData.getFrom());
        htmlCC.setText(emailTableData.getFrom());
        htmlDate.setText(emailTableData.getSendDate());
        htmlSubject.setText(emailTableData.getSubject());
        
        /*
        String other = "<html><META http-equiv=Content-Type content=\"text/html; charset=utf-8\">"
                + "<body><h1>Here is my photograph embedded in this email.</h1><img src=\""
                + getClass().getResource("/FreeFall.jpg") + "\"><h2>I'm flying!</h2></body></html>";

        HTMLEditor.setHtmlText(other);
        */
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
