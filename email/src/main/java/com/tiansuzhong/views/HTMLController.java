package com.tiansuzhong.views;

import java.sql.SQLException;
import java.util.ResourceBundle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.tiansuzhong.persistence.EmailDAO;
import javafx.application.Platform;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.web.HTMLEditor;

/**
 * This controller began its life as part of a standalone display of a container
 * with a menu, tool bar and HTML editor. It is now part of another container.
 * Nothing was changed when added to the new program.
 *
 * i18n added
 *
 * Added drag and drop
 *
 * @author Ken Fogel
 * @version 1.2
 *
 */
public class HTMLController {

    private final static Logger LOG = LoggerFactory.getLogger(HTMLController.class);

    private EmailDAO emailDAO;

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
     * This just displays the contents of the HTMLEditor
     */
    @FXML
    private void handleSave() {
        System.out.println(HTMLEditor.getHtmlText());
    }

    /**
     * Opens an about dialog.
     */
    @FXML
    private void handleAbout() {
        
        Alert dialog = new Alert(AlertType.INFORMATION);
        dialog.setTitle(resources.getString("AboutTitle"));
        dialog.setHeaderText(resources.getString("AboutText"));
        dialog.setContentText(resources.getString("AboutSubtext"));
        dialog.show();
    }

    /**
     * Closes the application.
     */
    @FXML
    private void handleExit() {
        Platform.exit();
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
     * Displays html that contains an embedded image
     */
    public void displayOtherHTML() {
        String other = "<html><META http-equiv=Content-Type content=\"text/html; charset=utf-8\">"
                + "<body><h1>Here is my photograph embedded in this email.</h1><img src=\""
                + getClass().getResource("/FreeFall.jpg") + "\"><h2>I'm flying!</h2></body></html>";

        HTMLEditor.setHtmlText(other);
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
