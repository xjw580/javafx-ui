package club.xiaojiawei.controls;

import club.xiaojiawei.JavaFXUI;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.css.PseudoClass;
import javafx.scene.AccessibleAttribute;
import javafx.scene.AccessibleRole;
import javafx.scene.layout.Region;

/**
 * 带阈值刻度的数值指示条
 *
 * @author 肖嘉威
 * @date 2026/12/13 15:26
 */
public class ThresholdBar extends Region {

    private static final PseudoClass BELOW = PseudoClass.getPseudoClass("below-threshold");
    private final Region track = new Region();
    private final Region fill = new Region();
    private final Region marker = new Region();
    private final DoubleProperty min = new SimpleDoubleProperty(this, "min", 0);
    private final DoubleProperty max = new SimpleDoubleProperty(this, "max", 1);
    private final DoubleProperty value = new SimpleDoubleProperty(this, "value", Double.NaN);
    private final DoubleProperty threshold = new SimpleDoubleProperty(this, "threshold", 0.5);

    public ThresholdBar() {
        JavaFXUI.initializeTheme(this, "threshold-bar-ui");
        setAccessibleRole(AccessibleRole.PROGRESS_INDICATOR);
        track.getStyleClass().add("track");
        fill.getStyleClass().add("fill");
        marker.getStyleClass().add("marker");
        getChildren().setAll(track, fill, marker);
        min.addListener(observable -> requestLayout());
        max.addListener(observable -> requestLayout());
        threshold.addListener(observable -> requestLayout());
        value.addListener(observable -> {
            requestLayout();
            notifyAccessibleAttributeChanged(AccessibleAttribute.VALUE);
        });
    }

    /**
     * 量程下限，默认为 0。
     */
    public DoubleProperty minProperty() {
        return min;
    }

    public double getMin() {
        return min.get();
    }

    public void setMin(double min) {
        this.min.set(min);
    }

    /**
     * 量程上限，默认为 1。
     */
    public DoubleProperty maxProperty() {
        return max;
    }

    public double getMax() {
        return max.get();
    }

    public void setMax(double max) {
        this.max.set(max);
    }

    /**
     * 当前值，NaN 表示暂无数据。
     */
    public DoubleProperty valueProperty() {
        return value;
    }

    public double getValue() {
        return value.get();
    }

    public void setValue(double value) {
        this.value.set(value);
    }

    /**
     * 阈值刻度，默认为 0.5。
     */
    public DoubleProperty thresholdProperty() {
        return threshold;
    }

    public double getThreshold() {
        return threshold.get();
    }

    public void setThreshold(double threshold) {
        this.threshold.set(threshold);
    }

    @Override
    public Object queryAccessibleAttribute(AccessibleAttribute attribute, Object... parameters) {
        return switch (attribute) {
            case VALUE -> getValue();
            case MIN_VALUE -> getMin();
            case MAX_VALUE -> getMax();
            default -> super.queryAccessibleAttribute(attribute, parameters);
        };
    }

    @Override
    protected double computePrefWidth(double height) {
        return 160 + snappedLeftInset() + snappedRightInset();
    }

    @Override
    protected double computePrefHeight(double width) {
        return 14 + snappedTopInset() + snappedBottomInset();
    }

    private double fraction(double number) {
        return Math.clamp((number - getMin()) / (getMax() - getMin()), 0, 1);
    }

    @Override
    protected void layoutChildren() {
        double x = snappedLeftInset();
        double y = snappedTopInset();
        double width = Math.max(0, getWidth() - x - snappedRightInset());
        double height = Math.max(0, getHeight() - y - snappedBottomInset());
        double barHeight = Math.min(height, 7);
        double top = snapPositionY(y + (height - barHeight) / 2);
        track.resizeRelocate(x, top, width, barHeight);
        boolean valid = getMax() > getMin() && Double.isFinite(getMax() - getMin());
        fill.setVisible(valid && Double.isFinite(getValue()));
        marker.setVisible(valid && Double.isFinite(getThreshold()));
        pseudoClassStateChanged(BELOW, fill.isVisible() && marker.isVisible() && getValue() < getThreshold());
        if (fill.isVisible()) {
            fill.resizeRelocate(x, top, width * fraction(getValue()), barHeight);
        }
        if (marker.isVisible()) {
            double size = Math.min(2, width);
            double offset = Math.clamp(width * fraction(getThreshold()) - size / 2, 0, width - size);
            marker.resizeRelocate(x + offset, y, size, height);
        }
    }
}
