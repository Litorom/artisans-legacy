package artisanslegacy.client.gui.screen;

import artisanslegacy.client.gui.skill.ProfessionSkillTree;
import artisanslegacy.client.gui.skill.SkillNode;
import artisanslegacy.client.keybind.Keybinds;
import artisanslegacy.networking.payload.PerkPurchasePayload;
import artisanslegacy.skills.Skills;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class SkillTreeScreen extends Screen {
    private int scrollX = 0;
    private int scrollY = 0;

    private static final int PANEL_WIDTH = 240;
    private static final int PANEL_HEIGHT = 160;

    private static final int COLUMN_WIDTH = PANEL_WIDTH / 3;
    private static final int ROW_HEIGHT = PANEL_HEIGHT / 2;

    private static final int BORDER_LEFT = 8;
    private static final int BORDER_RIGHT = 8;
    private static final int BORDER_TOP = 18;
    private static final int BORDER_BOTTOM = 8;

    private static final int DIVIDER_WIDTH = 8;
    private static final int INNER_EDGE_WIDTH = 4;
    private static final int SIDE_PANEL_WIDTH = 120;
    private static final int PANEL_GAP = DIVIDER_WIDTH;

    private static final int CONTENT_WIDTH =
            PANEL_WIDTH + PANEL_GAP + SIDE_PANEL_WIDTH;

    private static final ResourceLocation BACKGROUND_TEXTURE =
            ResourceLocation.withDefaultNamespace(
                    "textures/block/stone.png"
            );

    private static final ResourceLocation WINDOW_TEXTURE =
            ResourceLocation.withDefaultNamespace(
                    "textures/gui/advancements/window.png"
            );

    private static final int WINDOW_TEXTURE_WIDTH = 252;
    private static final int WINDOW_TEXTURE_HEIGHT = 140;

    private List<SkillNode> nodes =
            ProfessionSkillTree.getNodes(Skills.MINING);

    public SkillTreeScreen() {
        super(Component.literal("Artisan's Legacy"));
    }

    @Override
    public void tick() {
        super.tick();

        nodes = ProfessionSkillTree.getNodes(Skills.MINING);
    }

    @Override
    protected void init() {
        super.init();

        addRenderableWidget(
                Button.builder(
                                Component.literal("Close"),
                                button -> onClose()
                        ).bounds(width / 2 - 50, height - 30, 100, 20)
                        .build()
        );
    }

    private boolean isHoveringNode(
            int mouseX, int mouseY,
            int nodeX, int nodeY
    ) {
        return mouseX >= nodeX - 13
                && mouseX < nodeX + 13
                && mouseY >= nodeY - 13
                && mouseY < nodeY + 13;
    }

    private SkillNode getNodeAt(double mouseX, double mouseY) {
        int panelX = (width - CONTENT_WIDTH) / 2;
        int panelY = (height - PANEL_HEIGHT) / 2;

        if (mouseX < panelX
                || mouseX >= panelX + PANEL_WIDTH
                || mouseY < panelY
                || mouseY >= panelY + PANEL_HEIGHT) {
            return null;
        }

        for (SkillNode node : nodes) {
            int nodeX = panelX + COLUMN_WIDTH / 2
                    + node.column() * COLUMN_WIDTH - scrollX;

            int nodeY = panelY + ROW_HEIGHT / 2
                    + node.row() * ROW_HEIGHT - scrollY;

            if (isHoveringNode(
                    (int) mouseX, (int) mouseY,
                    nodeX, nodeY
            )) {
                return node;
            }
        }

        return null;
    }

    private SkillNode findNode(String id) {

        for (SkillNode node : nodes) {
            if (node.id().equals(id)) {
                return node;
            }
        }
        return null;
    }

    private void renderTreeBackground(
            GuiGraphics graphics,
            int panelX,
            int panelY
    ) {
        int tileSize = 16;

        int offsetX = Math.floorMod(scrollX, tileSize);
        int offsetY = Math.floorMod(scrollY, tileSize);

        for (int x = -offsetX; x < PANEL_WIDTH; x += tileSize) {
            for (int y = -offsetY; y < PANEL_HEIGHT; y += tileSize) {
                graphics.blit(
                        RenderType::guiTextured,
                        BACKGROUND_TEXTURE,
                        panelX + x,
                        panelY + y,
                        0, 0,
                        tileSize, tileSize,
                        16, 16
                );
            }
        }
    }

    private void drawWindowSlice(
            GuiGraphics graphics,
            int x, int y,
            int width, int height,
            int u, int v,
            int regionWidth, int regionHeight
    ) {
        graphics.blit(
                RenderType::guiTextured,
                WINDOW_TEXTURE,
                x, y,
                u, v,
                width, height,
                regionWidth, regionHeight,
                256, 256
        );
    }

    private void renderWindow(
            GuiGraphics graphics,
            int x, int y,
            int width, int height
    ) {
        int left = BORDER_LEFT;
        int right = BORDER_RIGHT;
        int top = BORDER_TOP;
        int bottom = BORDER_BOTTOM;

        int sourceMiddleWidth =
                WINDOW_TEXTURE_WIDTH - left - right;

        int sourceMiddleHeight =
                WINDOW_TEXTURE_HEIGHT - top - bottom;

        int middleWidth = width - left - right;
        int middleHeight = height - top - bottom;

        int rightX = x + width - right;
        int bottomY = y + height - bottom;

        int sourceRight = WINDOW_TEXTURE_WIDTH - right;
        int sourceBottom = WINDOW_TEXTURE_HEIGHT - bottom;

        // Top-left corner
        drawWindowSlice(graphics,
                x, y, left, top,
                0, 0, left, top);

        // Top edge
        drawWindowSlice(graphics,
                x + left, y, middleWidth, top,
                left, 0, sourceMiddleWidth, top);

        // Top-right corner
        drawWindowSlice(graphics,
                rightX, y, right, top,
                sourceRight, 0, right, top);

        // Left edge
        drawWindowSlice(graphics,
                x, y + top,
                left, middleHeight,
                0, top,
                left, sourceMiddleHeight);

        // Center
        drawWindowSlice(graphics,
                x + left, y + top,
                middleWidth, middleHeight,
                left, top,
                sourceMiddleWidth, sourceMiddleHeight);

        // Right edge
        drawWindowSlice(graphics,
                rightX, y + top,
                right, middleHeight,
                sourceRight, top,
                right, sourceMiddleHeight);

        // Bottom-left corner
        drawWindowSlice(graphics,
                x, bottomY, left, bottom,
                0, sourceBottom, left, bottom);

        // Bottom edge
        drawWindowSlice(graphics,
                x + left, bottomY, middleWidth, bottom,
                left, sourceBottom, sourceMiddleWidth, bottom);

        // Bottom-right corner
        drawWindowSlice(graphics,
                rightX, bottomY, right, bottom,
                sourceRight, sourceBottom, right, bottom);
    }

    private void renderWindowExtension(
            GuiGraphics graphics,
            int panelX,
            int panelY
    ) {
        int x = panelX + PANEL_WIDTH;
        int y = panelY - BORDER_TOP;

        int extensionWidth = PANEL_GAP + SIDE_PANEL_WIDTH;
        int rightX = x + extensionWidth;
        int bottomY = panelY + PANEL_HEIGHT;

        int sourceRight = WINDOW_TEXTURE_WIDTH - BORDER_RIGHT;
        int sourceBottom = WINDOW_TEXTURE_HEIGHT - BORDER_BOTTOM;

        int sourceMiddleWidth =
                WINDOW_TEXTURE_WIDTH - BORDER_LEFT - BORDER_RIGHT;

        int sourceMiddleHeight =
                WINDOW_TEXTURE_HEIGHT - BORDER_TOP - BORDER_BOTTOM;

        drawWindowSlice(graphics,
                x, y,
                extensionWidth, BORDER_TOP,
                BORDER_LEFT, 0,
                sourceMiddleWidth, BORDER_TOP);

        drawWindowSlice(graphics,
                rightX, y,
                BORDER_RIGHT, BORDER_TOP,
                sourceRight, 0,
                BORDER_RIGHT, BORDER_TOP);

        drawWindowSlice(graphics,
                x, bottomY,
                extensionWidth, BORDER_BOTTOM,
                BORDER_LEFT, sourceBottom,
                sourceMiddleWidth, BORDER_BOTTOM);

        drawWindowSlice(graphics,
                rightX, bottomY,
                BORDER_RIGHT, BORDER_BOTTOM,
                sourceRight, sourceBottom,
                BORDER_RIGHT, BORDER_BOTTOM);

        drawWindowSlice(graphics,
                rightX, panelY,
                BORDER_RIGHT, PANEL_HEIGHT,
                sourceRight, BORDER_TOP,
                BORDER_RIGHT, sourceMiddleHeight);

        drawWindowSlice(graphics,
                x, panelY - 1,
                extensionWidth, PANEL_HEIGHT + 1,
                16, 6,
                16, 8);
    }

    private void renderDivider(
            GuiGraphics graphics,
            int x, int y,
            int height
    ) {
        int sourceHeight =
                WINDOW_TEXTURE_HEIGHT
                        - BORDER_TOP
                        - BORDER_BOTTOM;

        // Right-facing border of the skill tree
        drawWindowSlice(
                graphics,
                x, y,
                INNER_EDGE_WIDTH, height,
                WINDOW_TEXTURE_WIDTH - BORDER_RIGHT,
                BORDER_TOP,
                INNER_EDGE_WIDTH, sourceHeight
        );

        // Left-facing border of the information panel
        drawWindowSlice(
                graphics,
                x + INNER_EDGE_WIDTH, y,
                INNER_EDGE_WIDTH, height,
                BORDER_LEFT - INNER_EDGE_WIDTH,
                BORDER_TOP,
                INNER_EDGE_WIDTH, sourceHeight
        );
    }

    private void renderSplitWindow(
            GuiGraphics graphics,
            int panelX,
            int panelY
    ) {
        renderWindow(
                graphics,
                panelX - BORDER_LEFT,
                panelY - BORDER_TOP,
                PANEL_WIDTH + BORDER_LEFT + BORDER_RIGHT,
                PANEL_HEIGHT + BORDER_TOP + BORDER_BOTTOM
        );

        renderDivider(
                graphics,
                panelX + PANEL_WIDTH,
                panelY,
                PANEL_HEIGHT
        );
    }

    private void renderSidePanel(
            GuiGraphics graphics,
            int panelX,
            int panelY
    ) {
        int x = panelX + PANEL_WIDTH + PANEL_GAP;
        int y = panelY;

        renderWindowExtension(graphics, panelX, panelY);

        graphics.drawString(
                font,
                Component.literal("Tree Info"),
                x + 8,
                y + 8,
                0xFF404040,
                false
        );
    }

    private int getTreeHeight() {
        int maxRow = -1;

        for (SkillNode node : nodes) {
            maxRow = Math.max(maxRow, node.row());
        }

        return (maxRow + 1) * ROW_HEIGHT;
    }

    private int getMaxScrollY() {
        return Math.max(0, getTreeHeight() - PANEL_HEIGHT);
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        super.render(graphics, mouseX, mouseY, partialTick);

        int panelWidth = 240;
        int panelHeight = 160;

        int panelX = (width - CONTENT_WIDTH) / 2;
        int panelY = (height - PANEL_HEIGHT) / 2;

        int columnWidth = panelWidth / 3;
        int rowHeight = panelHeight / 2;

        graphics.fill(
                panelX,
                panelY,
                panelX + PANEL_WIDTH,
                panelY + PANEL_HEIGHT,
                0xFF333333
        );

        graphics.enableScissor(
                panelX,
                panelY,
                panelX + panelWidth,
                panelY + panelHeight
        );

        renderTreeBackground(graphics, panelX, panelY);

        for (SkillNode node : nodes) {
            for (String parentId : node.parentIds()) {
                SkillNode parent = findNode(parentId);

                if (parent == null) {
                    continue;
                }


                // Calculate child coordinates
                int nodeX = panelX + columnWidth / 2
                        + node.column() * columnWidth - scrollX;

                int nodeY = panelY + rowHeight / 2
                        + node.row() * rowHeight - scrollY;

                // Calculate parent coordinates
                int parentX = panelX + columnWidth / 2
                        + parent.column() * columnWidth - scrollX;

                int parentY = panelY + rowHeight / 2
                        + parent.row() * rowHeight - scrollY;

                // Calculate connection midpoint
                int branchY = (parentY + nodeY) / 2;
                int lineColor = 0xFFFFFFFF;
                int outlineColor = 0xFF000000;

                // Draw connections
                graphics.vLine(parentX - 1, parentY, branchY, outlineColor);
                graphics.vLine(parentX + 1, parentY, branchY, outlineColor);

                graphics.hLine(parentX, nodeX, branchY - 1, outlineColor);
                graphics.hLine(parentX, nodeX, branchY + 1, outlineColor);

                graphics.vLine(nodeX - 1, branchY, nodeY, outlineColor);
                graphics.vLine(nodeX + 1, branchY, nodeY, outlineColor);
                graphics.vLine(parentX, parentY, branchY, lineColor);
                graphics.hLine(parentX, nodeX, branchY, lineColor);
                graphics.vLine(nodeX, branchY, nodeY, lineColor);

            }
        }

        boolean insidePanel =
                mouseX >= panelX &&
                        mouseX < panelX + panelWidth &&
                        mouseY >= panelY &&
                        mouseY < panelY + panelHeight;
        SkillNode hoveredNode = null;
        for (SkillNode node : nodes) {

            int nodeX = panelX + columnWidth / 2
                    + node.column() * columnWidth - scrollX;

            int nodeY = panelY + rowHeight / 2
                    + node.row() * rowHeight - scrollY;


            String frame = node.unlocked()
                    ? "advancements/task_frame_obtained"
                    : "advancements/task_frame_unobtained";

            // Render frame
            graphics.blitSprite(
                    RenderType::guiTextured,
                    ResourceLocation.withDefaultNamespace(frame),
                    nodeX - 13,
                    nodeY - 13,
                    26, 26
            );

            // Render icon
            graphics.renderItem(
                    new ItemStack(node.icon()),
                    nodeX - 8,
                    nodeY - 8
            );

            if (insidePanel && isHoveringNode(
                    mouseX, mouseY, nodeX, nodeY
            )) {
                hoveredNode = node;
            }
        }

        graphics.disableScissor();

        renderSplitWindow(graphics, panelX, panelY);

        renderSidePanel(graphics, panelX, panelY);

        if (hoveredNode != null) {
            List<FormattedCharSequence> wrappedTooltip =
                    new ArrayList<>();

            for (Component line : hoveredNode.tooltip()) {
                wrappedTooltip.addAll(font.split(line, 160));
            }

            graphics.renderTooltip(
                    font,
                    wrappedTooltip,
                    mouseX,
                    mouseY
            );
        }

        graphics.drawCenteredString(
                font, title, width / 2, 10, 0xFFFFFFFF
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(
            int keyCode, int scanCode, int modifiers
    ) {
        if (Keybinds.SKILL_TREE.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }

        return super.keyPressed(
                keyCode, scanCode, modifiers
        );
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double scrollX,
            double scrollY
    ) {
        int panelX = (width - PANEL_WIDTH) / 2;
        int panelY = (height - PANEL_HEIGHT) / 2;

        if (mouseX < panelX
                || mouseX >= panelX + PANEL_WIDTH
                || mouseY < panelY
                || mouseY >= panelY + PANEL_HEIGHT) {
            return super.mouseScrolled(
                    mouseX, mouseY, scrollX, scrollY
            );
        }
        this.scrollY = Math.clamp(
                this.scrollY - (int) (scrollY * 12),
                0,
                getMaxScrollY()
        );

        return true;
    }

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int button
    ) {
        if (button == 0) {
            SkillNode node = getNodeAt(mouseX, mouseY);

            if (node != null && node.unlocked()) {
                if (minecraft != null) {
                    minecraft.getSoundManager().play(
                            SimpleSoundInstance.forUI(
                                    SoundEvents.UI_BUTTON_CLICK.value(),
                                    1.0F
                            )
                    );
                }

                return true;
            }

            if (node != null
                    && !node.unlocked()
                    && !node.parentIds().isEmpty()) {

                if (ClientPlayNetworking.canSend(
                        PerkPurchasePayload.TYPE
                )) {
                    ClientPlayNetworking.send(
                            new PerkPurchasePayload(
                                    ResourceLocation.parse(node.id())
                            )
                    );
                }

                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }
}