package club.xiaojiawei.controls;

import club.xiaojiawei.JavaFXUI;
import javafx.beans.DefaultProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.geometry.NodeOrientation;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;

/**
 * 水平单选分段选择器
 * @author 肖嘉威
 * @date 2026/12/13 15:24
 */
@DefaultProperty("segments")
public class SegmentedControl extends HBox {

    private final ToggleGroup group = new ToggleGroup();
    private final ObservableList<RadioButton> segments = FXCollections.observableArrayList();

    public SegmentedControl() {
        JavaFXUI.initializeTheme(this, "segmented-control-ui");
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        addEventFilter(KeyEvent.KEY_PRESSED, this::navigate);
        segments.addListener((ListChangeListener<RadioButton>) change -> {
            RadioButton selected = segments.stream().filter(RadioButton::isSelected).findFirst().orElse(null);
            group.getToggles().setAll(segments);
            group.selectToggle(selected);
            getChildren().setAll(segments);
        });
    }

    private void navigate(KeyEvent event) {
        if (event.isAltDown() || event.isControlDown() || event.isMetaDown() || event.isShiftDown()) return;
        boolean rtl = getEffectiveNodeOrientation() == NodeOrientation.RIGHT_TO_LEFT;
        int step = switch (event.getCode()) {
            case LEFT -> rtl ? 1 : -1;
            case RIGHT -> rtl ? -1 : 1;
            case UP -> -1;
            case DOWN -> 1;
            default -> 0;
        };
        int current = segments.indexOf(event.getTarget());
        if (step == 0 || current < 0) return;
        event.consume();
        for (int i = 1; i < segments.size(); i++) {
            RadioButton next = segments.get(Math.floorMod(current + i * step, segments.size()));
            if (next.isVisible() && !next.isDisabled()) {
                next.requestFocus();
                next.fire();
                return;
            }
        }
    }

    /**
     * 分段选项。FXML 中直接嵌套 RadioButton，使用 selected 指定初始项。
     * 选项由本控件分组，支持文字、图标、禁用和 onAction。
     */
    public ObservableList<RadioButton> getSegments() {
        return segments;
    }

    /**
     * 当前选项，未选择时为 null。调用选项的 setSelected(true) 可切换选中项。
     */
    public RadioButton getSelectedToggle() {
        return (RadioButton) group.getSelectedToggle();
    }

    /**
     * 监听当前选项变化。
     */
    public ReadOnlyObjectProperty<Toggle> selectedToggleProperty() {
        return group.selectedToggleProperty();
    }
}
