package com.tiansuzhong.changeConfig.view;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Config File Menu FXML Controller class
 *
 * @author Tian-Su Zhong
 */
public class ChangeConfigController implements Initializable {
    
    private final static Logger LOG = LoggerFactory.getLogger(ChangeConfigController.class);

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }
    
    @FXML
    private void onClickSave() {
        LOG.info("onClickSave clicked");
    }
    
}
