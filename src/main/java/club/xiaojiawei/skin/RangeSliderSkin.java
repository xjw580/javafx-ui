package club.xiaojiawei.skin;

import club.xiaojiawei.controls.RangeSlider;
import javafx.event.EventHandler;
import javafx.geometry.NodeOrientation;
import javafx.scene.Group;
import javafx.scene.control.SkinBase;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;

import java.util.List;

/**
 * 使用 Slider 主题的轨道与端点，按选区裁剪完整色带。
 *
 * @author 肖嘉威
 * @date 2026/12/13 13:21
 */
public class RangeSliderSkin extends SkinBase<RangeSlider> {

    private final StackPane track = new StackPane();
    private final Thumb low = new Thumb("low-thumb");
    private final Thumb high = new Thumb("high-thumb");
    private final Rectangle faded = new Rectangle();
    private final Rectangle range = new Rectangle();
    private final Rectangle painted = new Rectangle();
    private final Rectangle first = new Rectangle();
    private final Rectangle second = new Rectangle();
    private final Group selection = new Group(range, painted);
    private final EventHandler<MouseEvent> mouseHandler = this::handleMouse;
    private final EventHandler<KeyEvent> keyHandler = this::handleKey;

    private double start;
    private double length;
    private double offset;
    private double pressX;
    private Thumb active = low;
    private boolean dragging;
    private boolean overlapping;

    public RangeSliderSkin(RangeSlider control) {
        super(control);
        track.getStyleClass().add("track");
        range.getStyleClass().add("range-bar");
        faded.setOpacity(0.35);
        faded.setMouseTransparent(true);
        selection.setMouseTransparent(true);
        selection.setClip(new Group(first, second));
        getChildren().addAll(track, faded, selection, low, high);
        updatePaint();
        registerChangeListener(control.trackPaintProperty(), observable -> updatePaint());
        registerChangeListener(control.minProperty(), observable -> control.requestLayout());
        registerChangeListener(control.maxProperty(), observable -> control.requestLayout());
        registerChangeListener(control.lowValueProperty(), observable -> control.requestLayout());
        registerChangeListener(control.highValueProperty(), observable -> control.requestLayout());
        registerChangeListener(control.disabledProperty(), observable -> {
            stopDrag();
            updatePaint();
        });
        registerChangeListener(control.sceneProperty(), observable -> stopDrag());
        control.addEventFilter(MouseEvent.MOUSE_PRESSED, mouseHandler);
        control.addEventFilter(MouseEvent.MOUSE_DRAGGED, mouseHandler);
        control.addEventFilter(MouseEvent.MOUSE_RELEASED, mouseHandler);
        control.addEventFilter(KeyEvent.KEY_PRESSED, keyHandler);
    }

    private void updatePaint() {
        Paint paint = getSkinnable().isDisabled() ? null : getSkinnable().getTrackPaint();
        faded.setFill(paint);
        painted.setFill(paint);
        range.setVisible(paint == null);
    }

    @Override
    protected void layoutChildren(double x, double y, double width, double height) {
        double thumbWidth = snapSizeX(low.prefWidth(-1));
        double thumbHeight = snapSizeY(low.prefHeight(-1));
        double trackHeight = snapSizeY(track.prefHeight(-1));
        var background = track.getBackground();
        double radius = background == null || background.getFills().isEmpty() ? 0
                : background.getFills().getFirst().getRadii().getTopLeftHorizontalRadius();
        start = x + thumbWidth / 2;
        length = Math.max(0, width - thumbWidth);
        double trackX = start - radius;
        double trackY = y + snapPositionY((height - trackHeight) / 2);
        double trackWidth = length + 2 * radius;
        track.resizeRelocate(trackX, trackY, trackWidth, trackHeight);
        for (Rectangle bar : List.of(faded, range, painted)) {
            bar.setWidth(trackWidth);
            bar.setHeight(trackHeight);
            bar.setArcWidth(2 * radius);
            bar.setArcHeight(2 * radius);
        }
        faded.setX(trackX);
        faded.setY(trackY);
        selection.setLayoutX(trackX);
        selection.setLayoutY(trackY);
        double thumbY = y + snapPositionY((height - thumbHeight) / 2);
        double left = position(getSkinnable().getLowValue());
        double right = position(getSkinnable().getHighValue());
        low.resizeRelocate(x + left, thumbY, thumbWidth, thumbHeight);
        high.resizeRelocate(x + right, thumbY, thumbWidth, thumbHeight);
        boolean wraps = left > right;
        first.setX(wraps ? 0 : left + radius);
        first.setWidth(wraps ? right + radius : right - left);
        first.setHeight(trackHeight);
        second.setX(left + radius);
        second.setWidth(wraps ? trackWidth - second.getX() : 0);
        second.setHeight(trackHeight);
    }

    private double position(double value) {
        RangeSlider control = getSkinnable();
        double extent = control.getMax() - control.getMin();
        return extent == 0 ? 0 : (value - control.getMin()) / extent * length;
    }

    private void select(Thumb thumb) {
        active = thumb;
        thumb.requestFocus();
        low.press(thumb == low);
        high.press(thumb == high);
    }

    private void handleMouse(MouseEvent event) {
        RangeSlider control = getSkinnable();
        if (control.isDisabled()) return;
        if (event.getEventType() == MouseEvent.MOUSE_PRESSED) {
            if (event.getButton() != MouseButton.PRIMARY || length <= 0 || control.getMin() == control.getMax()) return;
            pressX = event.getX();
            double lowX = start + position(control.getLowValue());
            double highX = start + position(control.getHighValue());
            boolean nearestLow = lowX == highX ? pressX < lowX : Math.abs(pressX - lowX) < Math.abs(pressX - highX);
            double delta = pressX - (nearestLow ? lowX : highX);
            boolean onThumb = Math.abs(delta) <= low.getWidth() / 2;
            overlapping = onThumb && lowX == highX;
            offset = onThumb ? delta : 0;
            select(nearestLow ? low : high);
            dragging = true;
            control.setValueChanging(true);
            if (!onThumb) move(pressX);
        } else if (dragging && event.getEventType() == MouseEvent.MOUSE_DRAGGED) {
            if (overlapping && event.getX() != pressX) {
                select(event.getX() < pressX ? low : high);
                overlapping = false;
            }
            move(event.getX());
        } else if (dragging && event.getButton() == MouseButton.PRIMARY) {
            stopDrag();
        } else {
            return;
        }
        event.consume();
    }

    private void move(double pointer) {
        RangeSlider control = getSkinnable();
        double fraction = Math.clamp((pointer - offset - start) / length, 0, 1);
        double value = control.getMin() + fraction * (control.getMax() - control.getMin());
        changeValue(value);
    }

    private void changeValue(double value) {
        RangeSlider control = getSkinnable();
        if (active == low) control.setLowValue(value);
        else control.setHighValue(value);
    }

    private void stopDrag() {
        if (!dragging) return;
        dragging = false;
        active.press(false);
        getSkinnable().setValueChanging(false);
    }

    private void handleKey(KeyEvent event) {
        RangeSlider control = getSkinnable();
        if (control.isDisabled() || dragging) return;
        double value = active == low ? control.getLowValue() : control.getHighValue();
        double step = (control.getMax() - control.getMin()) / 100;
        boolean reversed = control.getEffectiveNodeOrientation() == NodeOrientation.RIGHT_TO_LEFT;
        switch (event.getCode()) {
            case LEFT -> changeValue(value + (reversed ? step : -step));
            case RIGHT -> changeValue(value + (reversed ? -step : step));
            case UP -> changeValue(value + step);
            case DOWN -> changeValue(value - step);
            case HOME -> changeValue(control.getMin());
            case END -> changeValue(control.getMax());
            default -> {
                return;
            }
        }
        event.consume();
    }

    @Override
    protected double computeMinWidth(double height, double top, double right, double bottom, double left) {
        return left + 2 * snapSizeX(low.prefWidth(-1)) + right;
    }

    @Override
    protected double computePrefWidth(double height, double top, double right, double bottom, double left) {
        return left + 140 + right;
    }

    @Override
    protected double computeMinHeight(double width, double top, double right, double bottom, double left) {
        return computePrefHeight(width, top, right, bottom, left);
    }

    @Override
    protected double computePrefHeight(double width, double top, double right, double bottom, double left) {
        return top + snapSizeY(Math.max(low.prefHeight(-1), track.prefHeight(-1))) + bottom;
    }

    @Override
    public void dispose() {
        stopDrag();
        RangeSlider control = getSkinnable();
        control.removeEventFilter(MouseEvent.MOUSE_PRESSED, mouseHandler);
        control.removeEventFilter(MouseEvent.MOUSE_DRAGGED, mouseHandler);
        control.removeEventFilter(MouseEvent.MOUSE_RELEASED, mouseHandler);
        control.removeEventFilter(KeyEvent.KEY_PRESSED, keyHandler);
        super.dispose();
    }

    private final class Thumb extends StackPane {
        private Thumb(String name) {
            getStyleClass().addAll("thumb", name);
            setFocusTraversable(true);
            focusedProperty().addListener((observable, previous, focused) -> {
                setViewOrder(focused ? -1 : 0);
                if (focused) active = this;
            });
        }

        private void press(boolean pressed) {
            setPressed(pressed);
        }
    }
}
