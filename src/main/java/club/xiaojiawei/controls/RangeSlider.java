package club.xiaojiawei.controls;

import club.xiaojiawei.JavaFXUI;
import club.xiaojiawei.skin.RangeSliderSkin;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Control;
import javafx.scene.control.Skin;
import javafx.scene.paint.Paint;

/**
 * 水平双端点滑块，默认范围为 0 到 100，沿用 slider-ui 的主题、尺寸和颜色类。
 * 使用 range-slider-ui-base 或 range-slider-ui-windows 固定主题。
 * Tab 切换端点，方向键移动量程的 1%，Home 和 End 移到可达边界。
 *
 * @author 肖嘉威
 * @date 2026/12/13 13:19
 */
public class RangeSlider extends Control {

    private final DoubleProperty min = new SimpleDoubleProperty(this, "min", 0) {
        @Override
        protected void invalidated() {
            if (get() > getMax()) setMax(get());
            adjustValues();
        }
    };
    private final DoubleProperty max = new SimpleDoubleProperty(this, "max", 100) {
        @Override
        protected void invalidated() {
            if (get() < getMin()) setMin(get());
            adjustValues();
        }
    };
    private final DoubleProperty lowValue = new SimpleDoubleProperty(this, "lowValue", 0) {
        @Override
        public void set(double value) {
            super.set(Math.clamp(value, getMin(), isWrapAround() ? getMax() : getHighValue()));
        }
    };
    private final DoubleProperty highValue = new SimpleDoubleProperty(this, "highValue", 100) {
        @Override
        public void set(double value) {
            super.set(Math.clamp(value, isWrapAround() ? getMin() : getLowValue(), getMax()));
        }
    };
    private final BooleanProperty wrapAround = new SimpleBooleanProperty(this, "wrapAround") {
        @Override
        protected void invalidated() {
            adjustValues();
        }
    };
    private final BooleanProperty valueChanging = new SimpleBooleanProperty(this, "valueChanging");
    private final ObjectProperty<Paint> trackPaint = new SimpleObjectProperty<>(this, "trackPaint");

    public RangeSlider() {
        setFocusTraversable(false);
        getStyleClass().add("slider-ui");
        JavaFXUI.initializeTheme(this, "range-slider-ui");
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new RangeSliderSkin(this);
    }

    private void adjustValues() {
        setValues(getLowValue(), getHighValue());
    }

    /**
     * 同时指定两个端点，按量程截断。未启用环绕时按从小到大排列。
     */
    public final void setValues(double low, double high) {
        double start = Math.clamp(low, getMin(), getMax());
        double end = Math.clamp(high, getMin(), getMax());
        if (!isWrapAround() && start > end) {
            double swap = start;
            start = end;
            end = swap;
        }
        if (start > getHighValue()) {
            setHighValue(end);
            setLowValue(start);
        } else {
            setLowValue(start);
            setHighValue(end);
        }
    }

    public final double getMin() {
        return min.get();
    }

    public final void setMin(double value) {
        min.set(value);
    }

    public final DoubleProperty minProperty() {
        return min;
    }

    public final double getMax() {
        return max.get();
    }

    public final void setMax(double value) {
        max.set(value);
    }

    public final DoubleProperty maxProperty() {
        return max;
    }

    public final double getLowValue() {
        return lowValue.get();
    }

    public final void setLowValue(double value) {
        lowValue.set(value);
    }

    public final DoubleProperty lowValueProperty() {
        return lowValue;
    }

    public final double getHighValue() {
        return highValue.get();
    }

    public final void setHighValue(double value) {
        highValue.set(value);
    }

    public final DoubleProperty highValueProperty() {
        return highValue;
    }

    public final boolean isWrapAround() {
        return wrapAround.get();
    }

    public final void setWrapAround(boolean value) {
        wrapAround.set(value);
    }

    /**
     * 允许起点大于终点，此时选中起点到最大值和最小值到终点两段。
     */
    public final BooleanProperty wrapAroundProperty() {
        return wrapAround;
    }

    public final boolean isValueChanging() {
        return valueChanging.get();
    }

    public final void setValueChanging(boolean value) {
        valueChanging.set(value);
    }

    /**
     * 按下滑块或轨道时为 true，释放或取消拖动后恢复为 false。
     */
    public final BooleanProperty valueChangingProperty() {
        return valueChanging;
    }

    public final Paint getTrackPaint() {
        return trackPaint.get();
    }

    public final void setTrackPaint(Paint paint) {
        trackPaint.set(paint);
    }

    /**
     * 按完整量程绘制的色带，未选中部分淡显。为空时采用主题滑块颜色。
     */
    public final ObjectProperty<Paint> trackPaintProperty() {
        return trackPaint;
    }
}
