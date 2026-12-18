
package dev.sakura.fabric;

import dev.sakura.fabric.modules.ClientModule;
import dev.sakura.fabric.modules.ModuleManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class SakuraScreen extends Screen {

    private static final int PINK = 0xFFFF70B8;
    private static final int DARK = 0xFF101016;
    private static final int PANEL = 0xFF191922;
    private static final int CARD = 0xFF22222D;
    private static final int MUTED = 0xFF9999AA;
    private static final int WHITE = 0xFFFFFFFF;

    private static final String[] CATEGORIES = {
            "All",
            "Visuals",
            "HUD",
            "Render",
            "Cosmetics",
            "Animations",
            "Particles",
            "World",
            "Interface",
            "Settings",
            "Environment",
            "Effects"
    };

    private String selectedCategory = "All";
    private final Set<String> enabledModules = new HashSet<>();
    private int scroll;

    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;

    public SakuraScreen() {
        super(Component.literal("Sakura Client"));
    }

    private void calculateLayout() {
        panelWidth = Math.min(900, width - 30);
        panelHeight = Math.min(560, height - 30);

        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
    }

    @Override
    protected void init() {
        calculateLayout();
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        calculateLayout();

        int x = panelX;
        int y = panelY;
        int w = panelWidth;
        int h = panelHeight;

        // Main window
        graphics.fill(x, y, x + w, y + h, DARK);
        graphics.outline(x, y, w, h, PINK);

        // Header
        graphics.fill(x, y, x + w, y + 65, PANEL);
        graphics.fill(x, y + 63, x + w, y + 65, PINK);

        graphics.text(font, "SAKURA", x + 22, y + 17, PINK);
        graphics.text(font, "CLIENT  /  26.3", x + 105, y + 19, WHITE);
        graphics.text(font, "RIGHT SHIFT", x + w - 105, y + 22, MUTED);

        // Sidebar
        int sidebarWidth = 155;
        graphics.fill(
                x,
                y + 65,
                x + sidebarWidth,
                y + h,
                PANEL
        );

        graphics.text(font, "CATEGORIES", x + 17, y + 82, MUTED);

        for (int i = 0; i < CATEGORIES.length; i++) {
            int itemY = y + 108 + i * 31;
            boolean selected = selectedCategory.equals(CATEGORIES[i]);
            boolean hovered = mouseX >= x + 8
                    && mouseX <= x + sidebarWidth - 8
                    && mouseY >= itemY
                    && mouseY <= itemY + 25;

            if (selected) {
                graphics.fill(
                        x + 8,
                        itemY,
                        x + sidebarWidth - 8,
                        itemY + 25,
                        0xFF493047
                );
                graphics.fill(
                        x + 8,
                        itemY,
                        x + 11,
                        itemY + 25,
                        PINK
                );
            } else if (hovered) {
                graphics.fill(
                        x + 8,
                        itemY,
                        x + sidebarWidth - 8,
                        itemY + 25,
                        CARD
                );
            }

            graphics.text(
                    font,
                    CATEGORIES[i],
                    x + 19,
                    itemY + 8,
                    selected ? PINK : WHITE
            );
        }

        // Content header
        int contentX = x + sidebarWidth + 20;
        int contentWidth = w - sidebarWidth - 35;

        graphics.text(
                font,
                selectedCategory.equals("All")
                        ? "ALL MODULES"
                        : selectedCategory.toUpperCase(),
                contentX,
                y + 84,
                WHITE
        );

        List<ClientModule> modules =
                ModuleManager.search("", selectedCategory);

        graphics.text(
                font,
                modules.size() + " MODULES",
                contentX,
                y + 103,
                MUTED
        );

        // Module cards
        int cardWidth = (contentWidth - 12) / 2;
        int cardHeight = 75;
        int gap = 12;
        int startY = y + 130;

        int rows = (modules.size() + 1) / 2;
        int maxScroll = Math.max(0, rows * (cardHeight + gap) - (h - 150));
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        graphics.enableScissor(
                contentX,
                startY,
                contentX + contentWidth,
                y + h - 15
        );

        for (int i = 0; i < modules.size(); i++) {
            ClientModule module = modules.get(i);

            int column = i % 2;
            int row = i / 2;

            int cardX = contentX + column * (cardWidth + gap);
            int cardY = startY + row * (cardHeight + gap) - scroll;

            boolean active = enabledModules.contains(module.name());

            boolean hovered = mouseX >= cardX
                    && mouseX <= cardX + cardWidth
                    && mouseY >= cardY
                    && mouseY <= cardY + cardHeight;

            graphics.fill(
                    cardX,
                    cardY,
                    cardX + cardWidth,
                    cardY + cardHeight,
                    hovered ? 0xFF30303D : CARD
            );

            graphics.outline(
                    cardX,
                    cardY,
                    cardWidth,
                    cardHeight,
                    active ? PINK : 0xFF393945
            );

            graphics.text(
                    font,
                    module.name(),
                    cardX + 12,
                    cardY + 12,
                    WHITE
            );

            String description = module.description();
            if (description != null) {
                if (description.length() > 35) {
                    description = description.substring(0, 35) + "...";
                }

                graphics.text(
                        font,
                        description,
                        cardX + 12,
                        cardY + 34,
                        MUTED
                );
            }

            int toggleColor = active ? PINK : 0xFF555563;

            graphics.fill(
                    cardX + cardWidth - 54,
                    cardY + 25,
                    cardX + cardWidth - 12,
                    cardY + 49,
                    toggleColor
            );

            graphics.centeredText(
                    font,
                    active ? "ON" : "OFF",
                    cardX + cardWidth - 33,
                    cardY + 33,
                    WHITE
            );
        }

        graphics.disableScissor();

        graphics.text(
                font,
                "SAKURA CLIENT  |  CUSTOM GUI",
                x + 18,
                y + h - 19,
                MUTED
        );
    }

    @Override
    public boolean mouseClicked(
            MouseButtonEvent event,
            boolean doubleClick
    ) {
        if (event.button() != 1) {
            return super.mouseClicked(event, doubleClick);
        }

        double mouseX = event.x();
        double mouseY = event.y();

        int sidebarWidth = 155;

        // Category selection
        for (int i = 0; i < CATEGORIES.length; i++) {
            int itemY = panelY + 108 + i * 31;

            if (mouseX >= panelX + 8
                    && mouseX <= panelX + sidebarWidth - 8
                    && mouseY >= itemY
                    && mouseY <= itemY + 25) {

                selectedCategory = CATEGORIES[i];
                scroll = 0;
                return true;
            }
        }

        // Module selection
        int contentX = panelX + sidebarWidth + 20;
        int contentWidth = panelWidth - sidebarWidth - 35;
        int cardWidth = (contentWidth - 12) / 2;
        int cardHeight = 75;
        int gap = 12;
        int startY = panelY + 130;

        List<ClientModule> modules =
                ModuleManager.search("", selectedCategory);

        for (int i = 0; i < modules.size(); i++) {
            ClientModule module = modules.get(i);

            int column = i % 2;
            int row = i / 2;

            int cardX = contentX + column * (cardWidth + gap);
            int cardY = startY + row * (cardHeight + gap) - scroll;

            if (mouseX >= cardX
                    && mouseX <= cardX + cardWidth
                    && mouseY >= cardY
                    && mouseY <= cardY + cardHeight
                    && mouseY <= panelY + panelHeight - 15) {

                module.toggle();

                if (!enabledModules.add(module.name())) {
                    enabledModules.remove(module.name());
                }

                return true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double scrollX,
            double scrollY
    ) {
        scroll -= (int) (scrollY * 35);
        if (scroll < 0) {
            scroll = 0;
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
