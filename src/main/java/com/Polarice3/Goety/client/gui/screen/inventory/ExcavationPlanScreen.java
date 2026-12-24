package com.Polarice3.Goety.client.gui.screen.inventory;

import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.magic.ExcavationPlan;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.client.CSetExcavationPlanPacket;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class ExcavationPlanScreen extends Screen {
    private static final Component POSITION_LABEL = Component.translatable("info.goety.excavate.position");
    private static final Component AREA_LABEL = Component.translatable("info.goety.excavate.area_label");
    private static final Component DEPTH_LABEL = Component.translatable("info.goety.excavate.depth_label");
    private static final Component TYPE_LABEL = Component.translatable("info.goety.excavate.type");
    private static final Component DIRECTION_LABEL = Component.translatable("info.goety.excavate.direction");
    private static final ImmutableList<ExcavationPlan.ExcavationMode> ALL_MODES = ImmutableList.copyOf(ExcavationPlan.ExcavationMode.values());
    private static final ImmutableList<Direction> TUNNEL_DIRECTIONS = ImmutableList.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST);
    private static final int LABEL_COLOR = 10526880;
    private final InteractionHand hand;
    private final BlockPos initialPos;
    private final int initialDepth;
    private ExcavationPlan.ExcavationMode mode;
    private Direction direction;
    private int area;
    private EditBox posXEdit;
    private EditBox posYEdit;
    private EditBox posZEdit;
    private EditBox depthEdit;
    private final Button[] areaButtons = new Button[ExcavationPlan.AREA_OPTIONS.length];
    private CycleButton<Direction> directionButton;

    public ExcavationPlanScreen(ItemStack itemStack, InteractionHand hand) {
        this(itemStack, hand, null, null);
    }

    public ExcavationPlanScreen(ItemStack itemStack, InteractionHand hand, @Nullable BlockPos clickedPos, @Nullable Direction clickedDirection) {
        super(Component.translatable(ModItems.EXCAVATION_PLAN.get().getDescriptionId()));
        this.hand = hand;

        Player player = Minecraft.getInstance().player;
        CompoundTag tag = itemStack.getTag();
        BlockPos savedPos = ExcavationPlan.getBlockPos(itemStack);
        if (clickedPos != null) {
            this.initialPos = clickedPos.immutable();
        } else if (savedPos != null) {
            this.initialPos = savedPos;
        } else if (player != null) {
            this.initialPos = player.blockPosition();
        } else {
            this.initialPos = BlockPos.ZERO;
        }

        if (tag != null) {
            this.mode = ExcavationPlan.getMode(tag);
            this.area = ExcavationPlan.sanitizeArea(ExcavationPlan.getAreaRadius(tag));
            int depth = ExcavationPlan.getDepth(tag);
            this.initialDepth = depth > 0 ? depth : ExcavationPlan.DEFAULT_DEPTH;
            this.direction = ExcavationPlan.getDirection(tag);
        } else {
            this.mode = ExcavationPlan.ExcavationMode.QUARRY;
            this.area = ExcavationPlan.AREA_OPTIONS[0];
            this.initialDepth = ExcavationPlan.DEFAULT_DEPTH;
            this.direction = null;
        }
        if (clickedDirection != null && clickedDirection.getAxis().isHorizontal()) {
            this.mode = ExcavationPlan.ExcavationMode.TUNNEL;
            this.direction = clickedDirection;
        }
        if (this.direction == null || !this.direction.getAxis().isHorizontal()) {
            this.direction = player != null ? player.getDirection() : Direction.NORTH;
        }
    }

    public static void open(ItemStack itemStack, InteractionHand hand) {
        Minecraft.getInstance().setScreen(new ExcavationPlanScreen(itemStack, hand));
    }

    public static void open(ItemStack itemStack, InteractionHand hand, BlockPos clickedPos, Direction clickedDirection) {
        Minecraft.getInstance().setScreen(new ExcavationPlanScreen(itemStack, hand, clickedPos, clickedDirection));
    }

    @Override
    public void tick() {
        this.posXEdit.tick();
        this.posYEdit.tick();
        this.posZEdit.tick();
        this.depthEdit.tick();
        Player player = Minecraft.getInstance().player;
        if (player == null || !player.isAlive() || !(player.getItemInHand(this.hand).getItem() instanceof ExcavationPlan)) {
            this.onCancel();
        }
    }

    private void onDone() {
        BlockPos blockPos = new BlockPos(
                this.parseInt(this.posXEdit.getValue(), this.initialPos.getX()),
                this.parseInt(this.posYEdit.getValue(), this.initialPos.getY()),
                this.parseInt(this.posZEdit.getValue(), this.initialPos.getZ()));
        int depth = Math.max(1, Math.min(ExcavationPlan.MAX_DEPTH, this.parseInt(this.depthEdit.getValue(), this.initialDepth)));
        ModNetwork.sendToServer(new CSetExcavationPlanPacket(this.hand, this.mode, blockPos, ExcavationPlan.sanitizeArea(this.area, this.mode), depth, this.direction));
        if (this.minecraft != null) {
            this.minecraft.setScreen(null);
            if (this.minecraft.level != null && this.minecraft.player != null) {
                this.minecraft.level.playSound(this.minecraft.player, this.minecraft.player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, this.minecraft.player.getSoundSource(), 1.0F, 1.0F);
            }
        }
    }

    private void onCancel() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(null);
        }
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(Component.translatable("info.goety.excavate.save"), (button) -> {
            this.onDone();
        }).bounds(this.width / 2 - 4 - 150, 210, 150, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, (button) -> {
            this.onCancel();
        }).bounds(this.width / 2 + 4, 210, 150, 20).build());

        this.addRenderableWidget(CycleButton.<ExcavationPlan.ExcavationMode>builder((mode) -> {
            return Component.translatable("info.goety.excavate." + mode.getSerializedName());
        }).withValues(ALL_MODES).displayOnlyValue().withInitialValue(this.mode).create(this.width / 2 - 4 - 150, 185, 150, 20, TYPE_LABEL, (button, mode) -> {
            this.mode = mode;
            this.updateMode();
        }));

        this.directionButton = this.addRenderableWidget(CycleButton.<Direction>builder((direction) -> {
            return Component.translatable("info.goety.excavate.direction." + direction.getName());
        }).withValues(TUNNEL_DIRECTIONS).displayOnlyValue().withInitialValue(this.direction).create(this.width / 2 + 4, 185, 150, 20, DIRECTION_LABEL, (button, direction) -> {
            this.direction = direction;
        }));

        this.posXEdit = this.coordinateBox(this.width / 2 - 152, 40, "info.goety.excavate.position.x", this.initialPos.getX());
        this.posYEdit = this.coordinateBox(this.width / 2 - 50, 40, "info.goety.excavate.position.y", this.initialPos.getY());
        this.posZEdit = this.coordinateBox(this.width / 2 + 52, 40, "info.goety.excavate.position.z", this.initialPos.getZ());

        for (int i = 0; i < ExcavationPlan.AREA_OPTIONS.length; ++i) {
            int option = ExcavationPlan.AREA_OPTIONS[i];
            this.areaButtons[i] = this.addRenderableWidget(Button.builder(Component.translatable("info.goety.excavate.area_size", option, option), (button) -> {
                this.area = option;
                this.updateAreaButtons();
            }).bounds(this.width / 2 - 152 + (i * 51), 80, 48, 20).build());
        }

        this.depthEdit = new EditBox(this.font, this.width / 2 - 152, 120, 80, 20, DEPTH_LABEL);
        this.depthEdit.setMaxLength(4);
        this.depthEdit.setValue(Integer.toString(this.initialDepth));
        this.depthEdit.setFilter((s) -> s.matches("\\d*"));
        this.addWidget(this.depthEdit);

        this.updateAreaButtons();
        this.updateMode();
        this.setInitialFocus(this.posXEdit);
    }

    private EditBox coordinateBox(int x, int y, String key, int value) {
        EditBox editBox = new EditBox(this.font, x, y, 96, 20, Component.translatable(key));
        editBox.setMaxLength(15);
        editBox.setValue(Integer.toString(value));
        editBox.setFilter((s) -> s.matches("-?\\d*"));
        this.addWidget(editBox);
        return editBox;
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        String x = this.posXEdit.getValue();
        String y = this.posYEdit.getValue();
        String z = this.posZEdit.getValue();
        String depth = this.depthEdit.getValue();
        this.init(minecraft, width, height);
        this.posXEdit.setValue(x);
        this.posYEdit.setValue(y);
        this.posZEdit.setValue(z);
        this.depthEdit.setValue(depth);
    }

    private void updateAreaButtons() {
        int area = ExcavationPlan.sanitizeArea(this.area, this.mode);
        for (int i = 0; i < ExcavationPlan.AREA_OPTIONS.length; ++i) {
            int option = ExcavationPlan.AREA_OPTIONS[i];
            this.areaButtons[i].visible = ExcavationPlan.isAreaAllowed(option, this.mode);
            this.areaButtons[i].active = option != area;
        }
    }

    private void updateMode() {
        this.directionButton.visible = this.mode == ExcavationPlan.ExcavationMode.TUNNEL;
        this.updateAreaButtons();
    }

    private int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException numberformatexception) {
            return fallback;
        }
    }

    @Override
    public void onClose() {
        this.onCancel();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (super.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        } else if (keyCode != 257 && keyCode != 335) {
            return false;
        } else {
            this.onDone();
            return true;
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 16777215);

        guiGraphics.drawString(this.font, POSITION_LABEL, this.width / 2 - 153, 30, LABEL_COLOR);
        this.posXEdit.render(guiGraphics, mouseX, mouseY, partialTick);
        this.posYEdit.render(guiGraphics, mouseX, mouseY, partialTick);
        this.posZEdit.render(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.drawString(this.font, AREA_LABEL, this.width / 2 - 153, 70, LABEL_COLOR);

        guiGraphics.drawString(this.font, DEPTH_LABEL, this.width / 2 - 153, 110, LABEL_COLOR);
        this.depthEdit.render(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.drawString(this.font, TYPE_LABEL, this.width / 2 - 153, 174, LABEL_COLOR);
        if (this.mode == ExcavationPlan.ExcavationMode.TUNNEL) {
            guiGraphics.drawString(this.font, DIRECTION_LABEL, this.width / 2 + 5, 174, LABEL_COLOR);
        }
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
