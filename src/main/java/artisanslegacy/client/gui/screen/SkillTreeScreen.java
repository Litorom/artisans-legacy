package artisanslegacy.client.gui.screen;

import artisanslegacy.client.gui.skill.SkillNode;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public class SkillTreeScreen extends Screen {
    private int scrollX = 0;
    private int scrollY = 0;
    private final List<SkillNode> nodes = List.of(
            new SkillNode(
                    "mining",
                    null,
                    Items.IRON_PICKAXE,
                    1, 0,
                    true,
                    List.of(
                            Component.literal("Mining"),
                            Component.literal("Level 1")
                    )
            ),
            new SkillNode(
                    "ore_extraction",
                    "mining",
                    Items.IRON_ORE,
                    0, 1,
                    false,
                    List.of(
                            Component.literal("Ore Extraction"),
                            Component.literal("Locked")
                    )
            ),
            new SkillNode("excavation",
                    "mining",
                    Items.STONE,
                    2, 1,
                    false,
                    List.of(
                            Component.literal("Excavation"),
                            Component.literal("Locked")
                    )
            )
    );

    public SkillTreeScreen() {
        super(Component.literal("Artisan's Legacy"));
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

    private SkillNode findNode(String id) {
        for (SkillNode node : nodes) {
            if (node.id().equals(id)) {
                return node;
            }
        }
        return null;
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

        int panelX = (width - panelWidth) / 2;
        int panelY = (height - panelHeight) / 2;

        int columnWidth = panelWidth / 3;
        int rowHeight = panelHeight / 2;

        graphics.fill(
                panelX,
                panelY,
                panelX + panelWidth,
                panelY + panelHeight,
                0xFF333333
        );


        graphics.enableScissor(
                panelX,
                panelY,
                panelX + panelWidth,
                panelY + panelHeight
        );
        for (SkillNode node : nodes) {

            if (node.parentId() == null) {
                continue;
            }

            SkillNode parent = findNode(node.parentId());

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
            int lineColor = 0xFFAAAAAA;

            // Draw connections
            graphics.vLine(parentX, parentY, branchY, lineColor);
            graphics.hLine(parentX, nodeX, branchY, lineColor);
            graphics.vLine(nodeX, branchY, nodeY, lineColor);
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

        if (hoveredNode != null) {
            graphics.renderComponentTooltip(
                    font,
                    hoveredNode.tooltip(),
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
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double scrollX,
            double scrollY
    ) {
        this.scrollY -= (int) (scrollY * 12);
        return true;
    }
}