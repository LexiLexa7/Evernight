package evernight.ui;

import arc.Core;
import arc.input.KeyCode;
import arc.scene.event.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.util.Align;
import arc.util.Scaling;
import evernight.modules.api.ContentListSetting;
import evernight.modules.api.ContentListSetting.Entry;
import java.util.*;

final class ContentPicker extends Dialog{
    private static final float widthLimit = 460f, heightLimit = 480f, margin = 12f;
    private static final float entryHeight = 44f, iconSize = 30f, orderWidth = 38f;
    private final ContentListSetting<?> setting;
    private final List<String> selected = new ArrayList<>();
    private final Table list = new Table();
    private final ScrollPane pane = new ScrollPane(list, UiTheme.scrollPaneStyle());
    private final TextField search = new TextField("", UiTheme.fieldStyle());
    private final Label count = new Label("", UiTheme.labelStyle(UiTheme.disabledText));
    private final Map<Label, String> orders = new LinkedHashMap<>();
    private final Cell<?> listCell;

    ContentPicker(ContentListSetting<?> setting){
        super(setting.name(), UiTheme.dialogStyle());
        this.setting = setting;
        setting.refresh();
        Set<String> available = new HashSet<>();
        for(Entry<?> item : setting.entries()) available.add(item.key());
        for(String key : setting.get()) if(available.contains(key)) selected.add(key);
        UiTheme.styleDialogHeader(this, () -> hide(null));
        setBackground(UiTheme.solid(UiTheme.tooltipBackground));
        cont.margin(UiTheme.rowPadding);
        search.setMessageText("Search by name or ID");
        search.changed(this::rebuild);
        cont.add(search).growX().minWidth(0).height(UiTheme.rowHeight).padBottom(UiTheme.fieldPadding).row();
        pane.setScrollingDisabled(true, false);
        pane.setOverscroll(false, false);
        pane.setFadeScrollBars(false);
        pane.setScrollbarsOnTop(true);
        list.top();
        listCell = cont.add(pane);
        cont.row();
        Table actions = new Table();
        actions.add(action("Clear", () -> {
            selected.clear();
            updateOrder();
        })).growX().height(UiTheme.rowHeight);
        count.setFontScale(UiTheme.settingFontScale);
        count.setAlignment(Align.center);
        actions.add(count).growX().minWidth(0);
        actions.add(action("Done", () -> {
            setting.set(selected);
            hide(null);
        })).growX().height(UiTheme.rowHeight);
        cont.add(actions).growX().padTop(UiTheme.fieldPadding);
        resizedShown(this::fit);
        addCaptureListener(new InputListener(){
            @Override
            public boolean keyDown(InputEvent event, KeyCode key){
                if(key != KeyCode.escape && key != KeyCode.back) return false;
                event.cancel();
                hide(null);
                return true;
            }
        });
        rebuild();
    }

    private Label action(String text, Runnable click){
        Label.LabelStyle style = UiTheme.labelStyle(UiTheme.disabledText);
        style.background = UiTheme.controlBox(UiTheme.checkboxOutline);
        Label label = new Label(text, style);
        label.setFontScale(UiTheme.settingFontScale);
        label.setAlignment(Align.center);
        label.touchable = Touchable.enabled;
        label.hovered(() -> label.setColor(UiTheme.accent));
        label.exited(() -> label.setColor(UiTheme.disabledText));
        label.clicked(KeyCode.mouseLeft, click);
        return label;
    }

    private void fit(){
        float width = (Core.scene.getWidth() - Core.scene.marginLeft - Core.scene.marginRight) / Scl.scl();
        float height = (Core.scene.getHeight() - Core.scene.marginTop - Core.scene.marginBottom) / Scl.scl();
        float chrome = UiTheme.panelHeaderHeight + 2 * (UiTheme.rowHeight + UiTheme.fieldPadding + UiTheme.rowPadding);
        listCell.size(Math.max(0, Math.min(widthLimit, width - 2 * margin) - 2 * UiTheme.rowPadding),
            Math.max(0, Math.min(heightLimit, height - 2 * margin) - chrome));
        cont.invalidateHierarchy();
        pack();
    }

    private void rebuild(){
        list.clearChildren();
        orders.clear();
        String query = search.getText().trim().toLowerCase(Locale.ROOT);
        boolean numeric = query.matches("#?[0-9]+");
        String searchId = query.startsWith("#") ? query : "#" + query;
        for(Entry<?> item : setting.entries()){
            String id = "#" + item.content().id;
            if(numeric){
                if(!id.equals(searchId)) continue;
            }else if(!query.isEmpty()){
                String text = item.title() + " " + item.detail() + " " + item.key();
                if(!text.toLowerCase(Locale.ROOT).contains(query)) continue;
            }
            Table row = new Table();
            row.touchable = Touchable.enabled;
            if(item.icon() != null && item.icon().uiIcon != null){
                row.image(item.icon().uiIcon).scaling(Scaling.fit).size(iconSize).padRight(UiTheme.rowPadding).touchable(Touchable.disabled);
            }else{
                row.add().width(iconSize + UiTheme.rowPadding);
            }
            Table labels = new Table();
            labels.touchable = Touchable.disabled;
            addText(labels, item.title(), false);
            addText(labels, id + "   " + item.detail(), true);
            row.add(labels).growX().minWidth(0);
            Label order = row.add("", UiTheme.labelStyle(UiTheme.primary), UiTheme.settingFontScale)
                .width(orderWidth).touchable(Touchable.disabled).get();
            order.setAlignment(Align.center);
            orders.put(order, item.key());
            row.hovered(() -> row.setBackground(UiTheme.solid(UiTheme.checkboxBackground)));
            row.exited(() -> row.setBackground(null));
            row.clicked(KeyCode.mouseLeft, () -> {
                if(!selected.remove(item.key())) selected.add(item.key());
                updateOrder();
            });
            list.add(row).growX().minWidth(0).height(entryHeight).row();
        }
        if(orders.isEmpty()) list.add("No results", UiTheme.labelStyle(UiTheme.grayWhite), UiTheme.settingFontScale).padTop(margin);
        updateOrder();
        pane.setScrollYForce(0f);
        pane.invalidateHierarchy();
    }

    private void addText(Table table, String text, boolean detail){
        Label label = table.add(UiTheme.literalText(text), UiTheme.labelStyle(detail ? UiTheme.subtleGray : UiTheme.disabledText),
            detail ? UiTheme.descriptionFontScale : UiTheme.settingFontScale).growX().minWidth(0).left().get();
        label.setEllipsis(true);
        label.setAlignment(Align.left);
        table.row();
    }

    private void updateOrder(){
        count.setText(Integer.toString(selected.size()));
        Map<String, String> numbers = new HashMap<>();
        for(int i = 0; i < selected.size(); i++) numbers.put(selected.get(i), Integer.toString(i + 1));
        orders.forEach((label, key) -> label.setText(numbers.getOrDefault(key, "")));
    }

    @Override
    public void draw(){
        UiTheme.fill(0f, 0f, Core.scene.getWidth(), Core.scene.getHeight(), UiTheme.backdrop, parentAlpha * color.a);
        super.draw();
    }
}
