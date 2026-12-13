package club.xiaojiawei.controls;

import club.xiaojiawei.JavaFXUI;
import javafx.beans.DefaultProperty;
import javafx.beans.InvalidationListener;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Orientation;
import javafx.scene.control.skin.ScrollPaneSkin;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;

/**
 * 支持横向滚动并定位选中项的缩略图选择条
 *
 * @author 肖嘉威
 * @date 2026/12/13 15:30
 */
@DefaultProperty("items")
public class ThumbnailStrip extends ScrollPane {

    private final ToggleGroup group = new ToggleGroup();
    private final ObservableList<RadioButton> items = FXCollections.observableArrayList();
    private final HBox row = new HBox(8);

    public ThumbnailStrip() {
        JavaFXUI.initializeTheme(this, "thumbnail-strip-ui");
        getStyleClass().add("scroll-pane-ui");
        row.getStyleClass().add("thumbnail-row");
        row.setPadding(new Insets(4));
        row.setAlignment(Pos.CENTER_LEFT);
        setContent(row);
        setFitToHeight(true);
        setFitToWidth(true);
        setMinWidth(0);
        setVbarPolicy(ScrollBarPolicy.NEVER);
        items.addListener((ListChangeListener<RadioButton>) change -> {
            RadioButton selected = items.stream().filter(RadioButton::isSelected).findFirst().orElse(null);
            group.getToggles().setAll(items);
            row.getChildren().setAll(items);
            group.selectToggle(selected);
        });
        group.selectedToggleProperty().addListener((observable, previous, current) -> {
            if (previous != null) ((RadioButton) previous).boundsInParentProperty().removeListener(reveal);
            if (current != null) ((RadioButton) current).boundsInParentProperty().addListener(reveal);
            revealSelection();
        });
        viewportBoundsProperty().addListener((observable, oldBounds, bounds) -> {
            if (bounds.getWidth() != oldBounds.getWidth()) revealSelection();
        });
        row.widthProperty().addListener(reveal);
        addEventFilter(ScrollEvent.SCROLL, event -> {
            double overflow = row.getWidth() - getViewportBounds().getWidth();
            if (overflow <= 0 || event.getDeltaX() != 0 || event.isShortcutDown()) return;
            double target = Math.clamp(getHvalue() - event.getDeltaY() / overflow * (getHmax() - getHmin()),
                    getHmin(), getHmax());
            if (target != getHvalue()) {
                setHvalue(target);
                event.consume();
            }
        });
    }

    private final InvalidationListener reveal = observable -> revealSelection();

    /**
     * 缩略图单选项，通过 graphic 设置图片或组合内容，通过 text 设置标题。
     */
    public ObservableList<RadioButton> getItems() {
        return items;
    }

    /**
     * 当前选中项，未选择时返回 null。调用选项的 setSelected(true) 可切换选中项。
     */
    public RadioButton getSelectedItem() {
        return (RadioButton) group.getSelectedToggle();
    }

    /**
     * 监听选中项变化。
     */
    public ReadOnlyObjectProperty<Toggle> selectedItemProperty() {
        return group.selectedToggleProperty();
    }

    @Override
    public Orientation getContentBias() {
        return Orientation.HORIZONTAL;
    }

    @Override
    protected double computePrefHeight(double width) {
        double height = super.computePrefHeight(width);
        if (getHbarPolicy() == ScrollBarPolicy.AS_NEEDED && getSkin() instanceof ScrollPaneSkin skin
                && width >= 0 && width - snappedLeftInset() - snappedRightInset() < row.minWidth(-1)) {
            double barHeight = skin.getHorizontalScrollBar().prefHeight(-1);
            height = Math.max(height, row.prefHeight(-1) + snappedTopInset() + snappedBottomInset() + barHeight);
        }
        return height;
    }

    private void revealSelection() {
        RadioButton button = getSelectedItem();
        double width = getViewportBounds().getWidth();
        double overflow = row.getWidth() - width;
        double range = getHmax() - getHmin();
        if (button == null || width <= 0 || overflow <= 0 || range <= 0 || button.getWidth() <= 0) return;
        double offset = (getHvalue() - getHmin()) / range * overflow;
        double left = button.getLayoutX() - row.getInsets().getLeft();
        double right = button.getLayoutX() + button.getWidth() + row.getInsets().getRight();
        if (left >= offset && right <= offset + width) return;
        double start = left < offset || right - left > width ? left : right - width;
        setHvalue(getHmin() + Math.clamp(start / overflow, 0, 1) * range);
    }
}
