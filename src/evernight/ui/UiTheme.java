package evernight.ui;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.input.KeyCode;
import arc.scene.style.BaseDrawable;
import arc.scene.style.Drawable;
import arc.scene.ui.Dialog;
import arc.scene.ui.ImageButton;
import arc.scene.ui.Label;
import arc.scene.ui.ScrollPane;
import arc.scene.ui.Slider;
import arc.scene.ui.TextButton;
import arc.scene.ui.TextField;
import arc.scene.ui.layout.Cell;
import arc.scene.ui.layout.Scl;
import arc.util.Align;
import mindustry.gen.Tex;
import mindustry.ui.Fonts;

public final class UiTheme{
    public static final Color primary = Color.valueOf("FF007F");
    public static final Color accent = Color.valueOf("5DDDFF");
    public static final Color header = Color.valueOf("FF0052B9");
    public static final Color background = Color.valueOf("00000078");
    public static final Color backdrop = Color.valueOf("0000008C");
    public static final Color enabledText = Color.valueOf("FF0052");
    public static final Color disabledText = Color.white;
    public static final Color bind = Color.white;
    public static final Color hintContrast = Color.valueOf("00000032");
    public static final Color settingDisabled = Color.valueOf("9B9B9B");
    public static final Color checkboxOutline = Color.valueOf("000000DB");
    public static final Color checkboxBackground = Color.valueOf("242424");
    public static final Color divider = Color.valueOf("FFFFFF90");
    public static final Color sliderTrack = Color.valueOf("505050CC");
    public static final Color tooltipBackground = Color.valueOf("0000007F");
    public static final Color grayWhite = Color.valueOf("C6C6C6");
    public static final Color subtleGray = Color.valueOf("8C8C8C");

    public static final float panelWidth = 180f;
    public static final float panelHeaderHeight = 30f;
    public static final float panelBorder = 2.5f;
    public static final float panelBottomMargin = 2.5f;
    public static final float contentSpacing = 2.5f;
    public static final float contentInset = 2.5f;
    public static final float rowHeight = 32.5f;
    public static final float rowPadding = 7.5f;
    public static final float textInset = panelBorder + contentInset + rowPadding;
    public static final float bindGap = 10f;
    public static final float settingSliderHeight = 2.5f;
    public static final float sliderKnobSize = 16f;
    public static final float controlHeight = rowHeight - contentInset * 2f;
    public static final float resetSize = 25f;
    public static final float resetIconSize = 17f;
    public static final float columnGap = 9f;
    private static final float fieldPadding = 5f;
    public static final float moduleFontScale = 0.85f;
    public static final float bindFontScale = 0.527f;
    public static final float titleFontScale = 0.85f;
    public static final float settingFontScale = 0.75f;
    public static final float descriptionFontScale = 0.62f;
    public static final float watermarkFontScale = 0.8f;
    public static final float moduleHoverSpeed = 36f;
    public static final float settingHoverSpeed = 14f;
    public static final float toggleHoverTint = 0.35f;
    public static final float closeButtonSize = 34f;
    public static final float groupAnimationDuration = 0.2f;
    public static final float checkboxSize = 21f;
    public static final float checkboxBorder = 1.5f;
    public static final float checkboxInset = 4f;
    public static final float dividerHeight = 1f;
    public static final float triangleSize = 13f;
    public static final float menuMargin = 24f;
    public static final float menuSpacing = 8f;
    public static final float blurRadius = 4f;
    private static final float cursorWidth = 1.5f;

    private UiTheme(){
    }

    public static float scl(float value){
        return Scl.scl(value);
    }

    public static Dialog.DialogStyle dialogStyle(){
        Dialog.DialogStyle style = new Dialog.DialogStyle();
        style.background = null;
        style.stageBackground = null;
        style.titleFont = Fonts.def;
        style.titleFontColor = Color.white;
        return style;
    }

    public static Label.LabelStyle labelStyle(Color color){
        return new Label.LabelStyle(Fonts.def, color);
    }

    static String bindText(KeyCode key){
        String text = "[" + key.getName() + "]";
        return Fonts.def.getData().markupEnabled ? text.replace("[", "[[") : text;
    }

    public static ScrollPane.ScrollPaneStyle scrollPaneStyle(){
        ScrollPane.ScrollPaneStyle style = new ScrollPane.ScrollPaneStyle();
        style.vScroll = solid(hintContrast);
        style.vScrollKnob = solid(header);
        style.vScrollKnob.setMinWidth(scl(panelBorder));
        style.vScrollKnob.setMinHeight(scl(rowHeight));
        style.hScroll = solid(hintContrast);
        style.hScrollKnob = solid(header);
        style.hScrollKnob.setMinHeight(scl(panelBorder));
        style.hScrollKnob.setMinWidth(scl(rowHeight));
        return style;
    }

    private static TextButton.TextButtonStyle closeButtonStyle(){
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        Drawable transparent = new BaseDrawable();
        style.up = transparent;
        style.over = transparent;
        style.down = transparent;
        style.checked = transparent;
        style.font = Fonts.def;
        style.fontColor = Color.white;
        style.overFontColor = accent;
        style.downFontColor = primary;
        style.checkedFontColor = Color.white;
        style.disabledFontColor = settingDisabled;
        return style;
    }

    public static TextField.TextFieldStyle fieldStyle(){
        TextField.TextFieldStyle style = new TextField.TextFieldStyle();
        style.font = Fonts.def;
        style.fontColor = Color.white;
        style.focusedFontColor = Color.white;
        style.disabledFontColor = settingDisabled;
        style.background = controlBox(checkboxOutline);
        style.focusedBackground = controlBox(accent);
        for(Drawable background : new Drawable[]{style.background, style.focusedBackground}){
            background.setLeftWidth(scl(fieldPadding));
            background.setRightWidth(scl(fieldPadding));
        }
        style.invalidBackground = solid(Color.valueOf("FF000032"));
        style.cursor = solid(primary);
        style.cursor.setMinWidth(scl(cursorWidth));
        style.selection = solid(header);
        style.messageFont = Fonts.def;
        style.messageFontColor = subtleGray;
        return style;
    }

    private static Drawable controlBox(Color border){
        return new BaseDrawable(){
            @Override
            public void draw(float x, float y, float width, float height){
                float edge = scl(checkboxBorder), alpha = Draw.getColor().a;
                fill(x, y, width, height, border, alpha);
                fill(x + edge, y + edge, width - edge * 2, height - edge * 2, checkboxBackground, alpha);
            }
        };
    }

    static ImageButton.ImageButtonStyle resetStyle(){
        ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
        style.up = controlBox(checkboxOutline);
        style.over = controlBox(accent);
        style.down = controlBox(primary);
        style.imageUpColor = disabledText;
        style.imageOverColor = accent;
        style.imageDownColor = primary;
        style.imageUp = new BaseDrawable(){
            @Override
            public void draw(float x, float y, float width, float height){
                float cx = x + width / 2f, cy = y + height / 2f;
                float radius = width * 0.41f;
                float stroke = Lines.getStroke();
                Lines.stroke(width * 0.11f);
                Lines.arc(cx, cy, radius, 0.82f, 45f);
                Lines.stroke(stroke);
                Fill.tri(cx + radius, cy + radius * 0.35f, cx + radius, cy + radius * 1.2f,
                    cx + radius * 0.15f, cy + radius * 0.35f);
            }
        };
        style.imageUp.setMinWidth(scl(resetIconSize));
        style.imageUp.setMinHeight(scl(resetIconSize));
        return style;
    }

    static Slider.SliderStyle sliderStyle(){
        Slider.SliderStyle style = new Slider.SliderStyle();
        style.background = new BaseDrawable();
        style.knobBefore = solid(primary);
        style.knobAfter = solid(sliderTrack);
        style.knobBefore.setMinHeight(scl(settingSliderHeight));
        style.knobAfter.setMinHeight(scl(settingSliderHeight));
        style.knob = new BaseDrawable(){
            @Override
            public void draw(float x, float y, float width, float height){
                Draw.color(primary, Draw.getColor().a);
                Fill.circle(x + width / 2f, y + height / 2f, width / 2f);
                Draw.color();
            }
        };
        style.knob.setMinWidth(scl(sliderKnobSize));
        style.knob.setMinHeight(scl(sliderKnobSize));
        return style;
    }

    public static Drawable solid(Color color){
        return new BaseDrawable(){
            @Override
            public void draw(float x, float y, float width, float height){
                float alpha = Draw.getColor().a;
                Draw.color(color.r, color.g, color.b, color.a * alpha);
                Tex.whiteui.draw(x, y, width, height);
                Draw.color();
            }
        };
    }

    public static void fill(float x, float y, float width, float height, Color color){
        fill(x, y, width, height, color, 1f);
    }

    public static void fill(float x, float y, float width, float height, Color color, float alpha){
        Draw.color(color.r, color.g, color.b, color.a * alpha);
        Tex.whiteui.draw(x, y, width, height);
        Draw.color();
    }

    static void drawBackdrop(float alpha){
        UiBlur.capture();
        fill(0f, 0f, Core.scene.getWidth(), Core.scene.getHeight(), backdrop, alpha);
    }

    public static void styleMenuDialog(Dialog dialog){
        dialog.clearChildren();
        dialog.cont.defaults().pad(0f);
        dialog.add(dialog.cont).pad(0f).grow();
        dialog.titleTable.visible = false;
        dialog.setFillParent(true);
    }

    public static void styleDialogHeader(Dialog dialog, Runnable close){
        dialog.defaults().pad(0f);
        dialog.cont.defaults().pad(0f);
        dialog.buttons.defaults().pad(0f);
        dialog.getCell(dialog.titleTable).pad(0f).padTop(-panelHeaderHeight).height(panelHeaderHeight).growX();
        dialog.getCell(dialog.cont).pad(0f).expand().fill();
        dialog.getCell(dialog.buttons).pad(0f).fillX();

        dialog.titleTable.margin(0f);
        dialog.titleTable.setBackground(solid(header));
        dialog.titleTable.clearChildren();
        dialog.title.setAlignment(Align.left);
        dialog.title.setColor(Color.white);
        dialog.title.setFontScale(titleFontScale);
        dialog.titleTable.add(dialog.title).growX().minWidth(0f).left().padLeft(textInset);
        Cell<TextButton> closeCell = dialog.titleTable.button("X", closeButtonStyle(), close);
        TextButton closeButton = closeCell.size(closeButtonSize, panelHeaderHeight).right().get();
        closeButton.getCell(closeButton.getLabel()).growX().padRight(rowPadding);
        closeButton.getLabel().setAlignment(Align.right);
        closeButton.getLabel().setFontScale(settingFontScale);
        dialog.setMovable(true);
        dialog.setKeepWithinStage(true);
        dialog.marginTop(panelHeaderHeight);
    }
}
