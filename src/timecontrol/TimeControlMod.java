package timecontrol;

import arc.Core;
import arc.input.KeyCode;
import arc.math.Mathf;
import arc.scene.event.DragListener;
import arc.scene.event.InputEvent;
import arc.scene.ui.Label;
import arc.scene.ui.Slider;
import arc.scene.ui.Table;
import arc.scene.ui.TextButton;
import arc.scene.ui.layout.Cell;
import arc.util.Time;
import mindustry.Vars;
import mindustry.game.EventType.ClientLoadEvent;
import mindustry.game.EventType.Trigger;
import mindustry.mod.Mod;

/** Adds a draggable, live-game speed panel. */
public class TimeControlMod extends Mod {
    private static final float MIN_EXPONENT = -8f;
    private static final float MAX_EXPONENT = 8f;
    private static final float EXPONENT_STEP = 0.125f;

    private Table panel;
    private Label speedLabel;
    private Slider speedSlider;
    private float selectedSpeed = 1f;
    private boolean paused;
    private boolean wasInGame;

    @Override
    public void init() {
        mindustry.game.Events.on(ClientLoadEvent.class, event -> buildPanel());
        mindustry.game.Events.run(Trigger.update, this::updatePanel);
    }

    private void buildPanel() {
        if (panel != null) return;

        panel = new Table();
        panel.setBackground(arc.Core.atlas.find("button"));
        panel.defaults().pad(4f);
        panel.setSize(250f, 138f);

        Table header = new Table();
        header.add("TIME CONTROL").left().growX();
        header.add("↕").right();
        header.addListener(new DragListener() {
            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                panel.moveBy(getDeltaX(), getDeltaY());
                clampPanel();
            }
        });
        panel.add(header).growX().row();

        speedLabel = new Label("1x");
        panel.add(speedLabel).left().growX().row();

        speedSlider = new Slider(MIN_EXPONENT, MAX_EXPONENT, EXPONENT_STEP, false);
        speedSlider.setValue(0f);
        speedSlider.addListener(event -> {
            selectedSpeed = Mathf.pow(2f, speedSlider.getValue());
            paused = false;
            applySpeed();
            updateLabel();
            return false;
        });
        panel.add(speedSlider).growX().row();

        Table buttons = new Table();
        buttons.defaults().growX().height(34f).pad(2f);
        buttons.button("−", () -> adjustSpeed(-1f));
        buttons.button("Pause / Resume", this::togglePause);
        buttons.button("+", () -> adjustSpeed(1f));
        panel.add(buttons).growX().row();

        Label rangeLabel = new Label("Range: 1/256x to 256x");
        panel.add(rangeLabel).left().growX();

        panel.setPosition(20f, 180f);
        panel.setVisible(false);
        Vars.ui.hudGroup.addChild(panel);
    }

    private void updatePanel() {
        if (panel == null || Vars.state == null) return;

        boolean inGame = Vars.state.isGame();
        if (inGame && !wasInGame) {
            selectedSpeed = 1f;
            paused = false;
            Time.timeScale = 1f;
            speedSlider.setValue(0f);
            updateLabel();
        } else if (!inGame && wasInGame) {
            // Avoid leaving the next screen or match at a modified time scale.
            paused = false;
            selectedSpeed = 1f;
            Time.timeScale = 1f;
        }

        wasInGame = inGame;
        panel.setVisible(inGame);
        if (inGame) {
            boolean allowed = !Vars.net.active() || Vars.net.server();
            panel.setTouchable(allowed ? arc.scene.event.Touchable.enabled : arc.scene.event.Touchable.disabled);
            updateLabel();
        }
    }

    private void adjustSpeed(float direction) {
        if (!canControl()) return;
        float exponent = Mathf.clamp(Mathf.log(2f, selectedSpeed) + direction, MIN_EXPONENT, MAX_EXPONENT);
        selectedSpeed = Mathf.pow(2f, exponent);
        paused = false;
        speedSlider.setValue(exponent);
        applySpeed();
        updateLabel();
    }

    private void togglePause() {
        if (!canControl()) return;
        paused = !paused;
        applySpeed();
        updateLabel();
    }

    private boolean canControl() {
        return !Vars.net.active() || Vars.net.server();
    }

    private void applySpeed() {
        Time.timeScale = paused ? 0f : selectedSpeed;
    }

    private void updateLabel() {
        if (speedLabel == null) return;
        String speed = String.format(java.util.Locale.ROOT, "%.4gx", selectedSpeed);
        speedLabel.setText(paused ? "Paused (" + speed + ")" : speed);
    }

    private void clampPanel() {
        if (panel == null || Core.scene == null) return;
        float maxX = Core.graphics.getWidth() - panel.getWidth();
        float maxY = Core.graphics.getHeight() - panel.getHeight();
        panel.setPosition(Mathf.clamp(panel.getX(), 0f, maxX), Mathf.clamp(panel.getY(), 0f, maxY));
    }
}
