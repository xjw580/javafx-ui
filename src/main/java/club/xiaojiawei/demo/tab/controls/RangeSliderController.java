package club.xiaojiawei.demo.tab.controls;

import club.xiaojiawei.controls.RangeSlider;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.util.Locale;

/**
 * 实时显示双端点滑块的选区数值。
 *
 * @author 肖嘉威
 * @date 2026/12/13 13:41
 */
public class RangeSliderController {

    @FXML
    private RangeSlider range;

    @FXML
    private RangeSlider gradient;

    @FXML
    private RangeSlider hue;

    @FXML
    private Label rangeValues;

    @FXML
    private Label gradientValues;

    @FXML
    private Label hueValues;

    @FXML
    private void initialize() {
        bindValues(rangeValues, range, "%.1f – %.1f");
        bindValues(gradientValues, gradient, "%.1f%% – %.1f%%");
        bindValues(hueValues, hue, "%.1f° → %.1f°");
    }

    private void bindValues(Label label, RangeSlider slider, String format) {
        label.textProperty().bind(Bindings.format(Locale.ROOT, format, slider.lowValueProperty(), slider.highValueProperty()));
    }
}
