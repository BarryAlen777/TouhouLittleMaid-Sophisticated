package dev.barryalen.maidsophisticated.client;

import dev.barryalen.maidsophisticated.MaidServerConfig;
import dev.barryalen.maidsophisticated.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class MaidServerConfigScreen extends Screen {
    private static final String KEY = "gui.maid_sophisticated.server_config.";
    private static final int RESPONSE_TIMEOUT_TICKS = 200;
    private static int nextRequestId;

    private final Screen parent;
    private EditBox distance;
    private Button reset;
    private Button save;
    private Button refresh;
    private MultiLineLabel status = MultiLineLabel.EMPTY;
    private Component statusText;
    private int requestId;
    private int waitingTicks;
    private int currentDistance;
    private int top;
    private boolean canEdit;
    private boolean loaded;

    MaidServerConfigScreen(Screen parent) {
        super(Component.translatable(KEY + "title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        top = Math.max(8, (height - 164) / 2);
        int center = width / 2;
        String input = distance == null ? "" : distance.getValue();
        distance = addRenderableWidget(new EditBox(font, center - 60, top + 38, 120, 20,
                Component.translatable(KEY + "distance")));
        distance.setMaxLength(3);
        distance.setFilter(text -> text.chars().allMatch(c -> c >= '0' && c <= '9'));
        distance.setValue(input);
        reset = addRenderableWidget(Button.builder(Component.translatable(KEY + "default",
                        MaidServerConfig.DEFAULT_DISTANCE), button -> distance.setValue(
                        Integer.toString(MaidServerConfig.DEFAULT_DISTANCE)))
                .bounds(center - 118, top + 80, 116, 20).build());
        save = addRenderableWidget(Button.builder(Component.translatable(KEY + "save"), button -> {
            int value = inputDistance();
            if (MaidServerConfig.isValidDistance(value)) {
                request(value);
            }
        }).bounds(center + 2, top + 80, 116, 20).build());
        refresh = addRenderableWidget(Button.builder(Component.translatable(KEY + "refresh"), button -> request(0))
                .bounds(center - 118, top + 140, 116, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, button -> onClose())
                .bounds(center + 2, top + 140, 116, 20).build());
        distance.setResponder(ignored -> updateControls());
        if (statusText == null) {
            request(0);
        } else {
            status = MultiLineLabel.create(font, statusText, width - 16);
            updateControls();
        }
    }

    private boolean inWorld() {
        return minecraft != null && minecraft.player != null && minecraft.getConnection() != null;
    }

    private int inputDistance() {
        return distance.getValue().isEmpty() ? 0 : Integer.parseInt(distance.getValue());
    }

    private void request(int value) {
        if (!inWorld()) {
            setStatus("join_world");
            updateControls();
            return;
        }
        requestId = ++nextRequestId;
        waitingTicks = RESPONSE_TIMEOUT_TICKS;
        setStatus(value == 0 ? "loading" : "saving");
        updateControls();
        ModNetwork.requestDistanceConfig(requestId, value);
    }

    public static void receive(ModNetwork.DistanceConfigReply reply) {
        if (Minecraft.getInstance().screen instanceof MaidServerConfigScreen screen
                && screen.waitingTicks > 0 && screen.requestId == reply.requestId()) {
            screen.applyReply(reply);
        }
    }

    private void applyReply(ModNetwork.DistanceConfigReply reply) {
        waitingTicks = 0;
        loaded = reply.status() != ModNetwork.DistanceConfigStatus.UNAVAILABLE
                && MaidServerConfig.isValidDistance(reply.distance());
        canEdit = loaded && reply.status() != ModNetwork.DistanceConfigStatus.READ_ONLY;
        currentDistance = reply.distance();
        if (loaded && reply.status() != ModNetwork.DistanceConfigStatus.SAVE_FAILED) {
            distance.setValue(Integer.toString(currentDistance));
        }
        switch (reply.status()) {
            case READY -> setStatus("ready");
            case READ_ONLY -> setStatus("read_only");
            case SAVED -> setStatus("saved");
            case INVALID -> setStatus("invalid", MaidServerConfig.MIN_DISTANCE, MaidServerConfig.MAX_DISTANCE);
            case SAVE_FAILED -> setStatus("save_failed");
            case UNAVAILABLE -> setStatus("unavailable");
        }
        updateControls();
    }

    private void setStatus(String suffix, Object... args) {
        statusText = Component.translatable(KEY + suffix, args);
        status = MultiLineLabel.create(font, statusText, width - 16);
    }

    private void updateControls() {
        boolean idle = waitingTicks == 0 && inWorld();
        boolean editable = loaded && canEdit && idle;
        distance.setEditable(editable);
        distance.visible = loaded;
        refresh.active = idle;
        reset.active = editable && inputDistance() != MaidServerConfig.DEFAULT_DISTANCE;
        save.active = editable && inputDistance() != currentDistance && MaidServerConfig.isValidDistance(inputDistance());
    }

    @Override
    public void tick() {
        distance.tick();
        if (waitingTicks > 0 && --waitingTicks == 0) {
            loaded = false;
            canEdit = false;
            setStatus("timeout");
            updateControls();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int center = width / 2;
        graphics.drawCenteredString(font, title, center, top, 0xFFFFFF);
        graphics.drawCenteredString(font, Component.translatable(KEY + "distance"), center, top + 23, 0xE0E0E0);
        graphics.drawCenteredString(font, Component.translatable(KEY + "range", MaidServerConfig.MIN_DISTANCE,
                MaidServerConfig.MAX_DISTANCE), center, top + 64, 0xB0B0B0);
        status.renderCentered(graphics, center, top + 110, 11, 0xE0E0E0);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
