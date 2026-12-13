package club.xiaojiawei.controls;

import club.xiaojiawei.JavaFXUI;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.TitledPane;

/**
 * 可折叠的属性分组，标题右侧可通过 graphic 放置操作控件
 *
 * @author 肖嘉威
 * @date 2026/12/13 15:28
 */
public class PropertySection extends TitledPane {

    public PropertySection() {
        JavaFXUI.initializeTheme(this, "property-section-ui");
        setContentDisplay(ContentDisplay.RIGHT);
        setGraphicTextGap(10);
        setAnimated(false);
    }
}
