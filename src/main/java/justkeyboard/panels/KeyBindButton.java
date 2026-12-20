package justkeyboard.panels;

import basemod.IUIElement;
import basemod.ModPanel;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import justkeyboard.config.KeyBindings;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class KeyBindButton implements IUIElement {

    private static final float LABEL_WIDTH = 230.0f;
    private static final float GAP = 20.0f;
    private static final float BOX_WIDTH = 230.0f;
    private static final float BOX_HEIGHT = 44.0f;

    private static final Color BOX_FILL = new Color(0.12f, 0.12f, 0.12f, 0.85f);
    private static final Color BOX_BORDER = new Color(0.75f, 0.68f, 0.55f, 1.0f);

    private static KeyBindButton active;

    private final String label;
    private final String pressKeyText;
    private final String conflictText;
    private final ModPanel parent;
    private final boolean playAction;
    private final IntSupplier getter;
    private final IntConsumer setter;
    private final Hitbox hb;
    private final float labelCenterX;
    private final float boxX;
    private final float boxWidth;
    private final float boxHeight;
    private float boxY;

    private boolean conflict;

    public KeyBindButton(String label, String pressKeyText, String conflictText, ModPanel parent,
                         float x, boolean playAction, IntSupplier getter, IntConsumer setter) {
        this.label = label;
        this.pressKeyText = pressKeyText;
        this.conflictText = conflictText;
        this.parent = parent;
        this.playAction = playAction;
        this.getter = getter;
        this.setter = setter;

        labelCenterX = (x + LABEL_WIDTH / 2.0f) * Settings.scale;
        boxX = (x + LABEL_WIDTH + GAP) * Settings.scale;
        boxY = 0.0f;
        boxWidth = BOX_WIDTH * Settings.scale;
        boxHeight = BOX_HEIGHT * Settings.scale;
        hb = new Hitbox(boxX, boxY, boxWidth, boxHeight);
    }

    public static void cancelCapture() {
        if (active != null) {
            active.conflict = false;
            active = null;
        }
    }

    @Override
    public void update() {
        if (active == this && !parent.isUp) {
            cancel();
            return;
        }

        hb.update();

        if (hb.justHovered) {
            CardCrawlGame.sound.play("UI_HOVER");
        }

        if (hb.hovered && InputHelper.justClickedLeft) {
            hb.clickStarted = true;
        }

        if (hb.clicked) {
            hb.clicked = false;
            active = this;
            conflict = false;
            CardCrawlGame.sound.play("UI_CLICK_1");
            return;
        }

        if (active != this) {
            return;
        }

        if (InputHelper.pressedEscape || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            InputHelper.pressedEscape = false;
            cancel();
            return;
        }

        for (int key = 0; key <= KeyBindings.MAX_KEY_CODE; key++) {
            if (key == Input.Keys.UNKNOWN || key == Input.Keys.ESCAPE) {
                continue;
            }
            if (!Gdx.input.isKeyJustPressed(key) || isModifierKey(key)) {
                continue;
            }

            if (KeyBindings.isKeyAllowed(key, playAction)) {
                setter.accept(key);
                cancel();
            } else {
                conflict = true;
            }
            return;
        }
    }

    private void cancel() {
        conflict = false;
        if (active == this) {
            active = null;
        }
    }

    private static boolean isModifierKey(int key) {
        return key == Input.Keys.SHIFT_LEFT || key == Input.Keys.SHIFT_RIGHT
                || key == Input.Keys.CONTROL_LEFT || key == Input.Keys.CONTROL_RIGHT
                || key == Input.Keys.ALT_LEFT || key == Input.Keys.ALT_RIGHT
                || key == Input.Keys.SYM;
    }

    @Override
    public void render(SpriteBatch sb) {
        Color keyColor = active == this ? Settings.GOLD_COLOR : (hb.hovered ? Color.CYAN : Settings.CREAM_COLOR);
        FontHelper.renderFontCentered(sb, FontHelper.buttonLabelFont, label, labelCenterX, boxY + boxHeight / 2.0f, keyColor);

        sb.setColor(active == this ? Settings.GOLD_COLOR : (hb.hovered ? Color.CYAN : BOX_BORDER));
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, boxX, boxY, boxWidth, boxHeight);

        float border = 2.0f * Settings.scale;
        sb.setColor(BOX_FILL);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, boxX + border, boxY + border, boxWidth - border * 2.0f, boxHeight - border * 2.0f);
        sb.setColor(Color.WHITE);

        String text;
        Color textColor = Settings.CREAM_COLOR;
        if (active == this) {
            text = conflict ? conflictText : pressKeyText;
            if (conflict) {
                textColor = Settings.RED_TEXT_COLOR;
            }
        } else {
            text = KeyBindings.getKeyName(getter.getAsInt());
        }
        FontHelper.renderFontCentered(sb, FontHelper.buttonLabelFont, text, boxX + boxWidth / 2.0f, boxY + boxHeight / 2.0f, textColor);
    }

    @Override
    public int renderLayer() {
        return ModPanel.MIDDLE_LAYER;
    }

    @Override
    public int updateOrder() {
        return ModPanel.DEFAULT_UPDATE;
    }

    @Override
    public void setY(float yPos) {
        boxY = yPos * Settings.scale;
        hb.translate(boxX, boxY);
    }

    @Override
    public float getY() {
        return boxY / Settings.scale;
    }
}
