package com.tiansuzhong.newEmail.view;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * New Email Menu FXML Controller class
 *
 * @author Tian-Su Zhong
 */
public class NewEmailController implements Initializable {
    
    private final static Logger LOG = LoggerFactory.getLogger(NewEmailController.class);

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }
    
    @FXML
    private void onClickSaveDraft() {
        LOG.info("onClickSave clicked");
    }
    
    @FXML
    private void onClickAddAttach() {
        LOG.info("onClickAddAttach clicked");
    }
    
    @FXML
    private void onClickSaveAttach() {
        LOG.info("onClickSaveAttach clicked");
    }
    
    @FXML
    private void onClickSend() {
        LOG.info("onClickSend clicked");
    }
    
}
