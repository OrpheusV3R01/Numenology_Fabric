package numenology.client.screen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import numenology.client.codex.CodexPanel;
import numenology.item.custom.ScriberToolsItem;
import numenology.network.packet.C2SCreateNotePacket;
import numenology.research.KnowledgeManager;
import numenology.research.KnowledgeRegistry;
import numenology.research.PlayerKnowledge;
import numenology.research.ResearchPageEntry;
import numenology.research.ResearchPageRegistry;
import numenology.screen.ResearchTableScreenHandler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Экран создания записки исследователя.
 *
 * <p>SUSPECTED — только подозрения (доступно и в походе, и у стола).
 * COPY — копирование уже изученного (только у стола).</p>
 */
public class NoteWritingScreen extends Screen {

    public enum Mode {
        SUSPECTED,
        COPY
    }

    private static final int ROWS_PER_PAGE = 6;
    private static final int ROW_HEIGHT = 20;
    private static final int PANEL_WIDTH = 220;
    private static final int PANEL_HEIGHT = 180;

    private final Mode mode;
    private final Screen parent;

    private final List<NoteOption> options = new ArrayList<>();

    private int page = 0;
    private int clickCooldown = 0;

    private int panelX;
    private int panelY;

    private ButtonWidget prevButton;
    private ButtonWidget nextButton;

    public NoteWritingScreen(Mode mode, Screen parent) {
        super(Text.translatable(mode == Mode.COPY
                ? "gui.numenology.note_screen.copy_title"
                : "gui.numenology.note_screen.title"));

        this.mode = mode;
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.panelX = (this.width - PANEL_WIDTH) / 2;
        this.panelY = (this.height - PANEL_HEIGHT) / 2;

        int buttonY = this.panelY + PANEL_HEIGHT - 22;

        prevButton = ButtonWidget.builder(Text.literal("◀"), button -> {
            if (page > 0) page--;
        }).dimensions(this.panelX + 8, buttonY, 20, 18).build();

        nextButton = ButtonWidget.builder(Text.literal("▶"), button -> {
            if (page < maxPage()) page++;
        }).dimensions(this.panelX + 32, buttonY, 20, 18).build();

        ButtonWidget closeButton = ButtonWidget.builder(
                Text.translatable("gui.numenology.note_screen.close"),
                button -> this.close()
        ).dimensions(this.panelX + PANEL_WIDTH - 68, buttonY, 60, 18).build();

        addDrawableChild(prevButton);
        addDrawableChild(nextButton);
        addDrawableChild(closeButton);

        refreshOptions();
    }

    @Override
    public void tick() {
        super.tick();

        if (clickCooldown > 0) clickCooldown--;

        refreshOptions();

        int maxPage = maxPage();
        if (page > maxPage) page = maxPage;

        if (prevButton != null) prevButton.active = page > 0;
        if (nextButton != null) nextButton.active = page < maxPage;
    }

    private int maxPage() {
        return Math.max(0, (options.size() - 1) / ROWS_PER_PAGE);
    }

    private void refreshOptions() {
        options.clear();

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        PlayerKnowledge data = KnowledgeManager.getUnsafeClient(client.player.getUuid());

        if (mode == Mode.SUSPECTED) {
            for (String id : data.getAllSuspected().keySet()) {
                if (KnowledgeRegistry.get(id) == null) continue;

                options.add(new NoteOption(
                        id,
                        "",
                        Text.translatable(KnowledgeRegistry.getTitleKey(id)),
                        KnowledgeRegistry.getIcon(id),
                        false
                ));
            }

            for (String pageId : data.getAllSuspectedPages().keySet()) {
                ResearchPageEntry entry = ResearchPageRegistry.get(pageId);
                if (entry == null) continue;
                if (!data.hasCompleted(entry.researchId)) continue;

                options.add(pageOption(entry));
            }
        } else {
            for (String id : data.getCompleted()) {
                if ("numenology:natural_science".equals(id)) continue;
                if (KnowledgeRegistry.get(id) == null) continue;

                options.add(new NoteOption(
                        id,
                        "",
                        Text.translatable(KnowledgeRegistry.getTitleKey(id)),
                        KnowledgeRegistry.getIcon(id),
                        false
                ));
            }

            for (String pageId : data.getCompletedPages()) {
                ResearchPageEntry entry = ResearchPageRegistry.get(pageId);
                if (entry == null) continue;

                options.add(pageOption(entry));
            }
        }

        options.sort(Comparator.comparing(option -> option.title().getString()));
    }

    private NoteOption pageOption(ResearchPageEntry entry) {
        Text title = Text.translatable(
                "item.numenology.research_note.named_page",
                Text.translatable(KnowledgeRegistry.getTitleKey(entry.researchId)),
                Text.translatable(ResearchPageRegistry.getTitleKey(entry.id))
        );

        return new NoteOption(
                entry.researchId,
                entry.id,
                title,
                KnowledgeRegistry.getIcon(entry.researchId),
                true
        );
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);

        context.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + PANEL_HEIGHT, 0xF0121212);
        context.drawBorder(panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, 0xFF6B5A3E);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                panelX + PANEL_WIDTH / 2,
                panelY + 8,
                0xFFE8D8B0
        );

        int listTop = panelY + 26;
        int start = page * ROWS_PER_PAGE;

        for (int i = 0; i < ROWS_PER_PAGE; i++) {
            int index = start + i;
            if (index >= options.size()) break;

            NoteOption option = options.get(index);
            int rowY = listTop + i * ROW_HEIGHT;

            boolean hovered = mouseX >= panelX + 6
                    && mouseX <= panelX + PANEL_WIDTH - 6
                    && mouseY >= rowY - 1
                    && mouseY < rowY + ROW_HEIGHT - 2;

            if (hovered) {
                context.fill(panelX + 6, rowY - 1,
                        panelX + PANEL_WIDTH - 6, rowY + ROW_HEIGHT - 2, 0x40FFFFFF);
            }

            context.drawItem(option.icon(), panelX + 10, rowY);
            context.drawText(
                    this.textRenderer,
                    this.textRenderer.trimToWidth(option.title().getString(), PANEL_WIDTH - 44),
                    panelX + 32,
                    rowY + 4,
                    0xFFE8D8B0,
                    false
            );
        }

        if (options.isEmpty()) {
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    Text.translatable("gui.numenology.note_screen.empty"),
                    panelX + PANEL_WIDTH / 2,
                    panelY + 80,
                    0xFF9A9A9A
            );
        }

        if (!hasPaper()) {
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    Text.translatable("gui.numenology.note_screen.need_paper"),
                    panelX + PANEL_WIDTH / 2,
                    panelY + PANEL_HEIGHT - 38,
                    0xFFFF7070
            );
        } else if (!hasInk()) {
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    Text.translatable("gui.numenology.note_screen.no_ink"),
                    panelX + PANEL_WIDTH / 2,
                    panelY + PANEL_HEIGHT - 38,
                    0xFFFF7070
            );
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        if (button != 0 || clickCooldown > 0) return false;

        int listTop = panelY + 26;
        int start = page * ROWS_PER_PAGE;

        for (int i = 0; i < ROWS_PER_PAGE; i++) {
            int index = start + i;
            if (index >= options.size()) break;

            int rowY = listTop + i * ROW_HEIGHT;

            boolean inside = mouseX >= panelX + 6
                    && mouseX <= panelX + PANEL_WIDTH - 6
                    && mouseY >= rowY - 1
                    && mouseY < rowY + ROW_HEIGHT - 2;

            if (!inside) continue;

            NoteOption option = options.get(index);
            C2SCreateNotePacket.send(option.researchId(), option.pageId(), mode == Mode.COPY);

            clickCooldown = 5;
            return true;
        }

        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        int maxPage = maxPage();

        if (amount > 0 && page > 0) {
            page--;
            return true;
        }

        if (amount < 0 && page < maxPage) {
            page++;
            return true;
        }

        return false;
    }

    private boolean hasPaper() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return false;

        if (client.player.currentScreenHandler instanceof ResearchTableScreenHandler table) {
            return !table.getSlot(1).getStack().isEmpty();
        }

        return client.player.getInventory().contains(Items.PAPER.getDefaultStack());
    }

    private boolean hasInk() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return false;

        if (client.player.currentScreenHandler instanceof ResearchTableScreenHandler table) {
            ItemStack tools = table.getSlot(2).getStack();
            return !tools.isEmpty() && ScriberToolsItem.canUse(tools);
        }

        ItemStack mainHand = client.player.getMainHandStack();
        if (mainHand.isOf(numenology.item.ModItems.SCRIBER_TOOLS) && ScriberToolsItem.canUse(mainHand)) {
            return true;
        }

        ItemStack offHand = client.player.getOffHandStack();
        return offHand.isOf(numenology.item.ModItems.SCRIBER_TOOLS) && ScriberToolsItem.canUse(offHand);
    }

    @Override
    public void close() {
        if (parent != null && this.client != null) {
            this.client.setScreen(parent);
            return;
        }

        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private record NoteOption(String researchId, String pageId, Text title, ItemStack icon, boolean pageEntry) {
    }
}
