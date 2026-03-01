package dk.magnusjensen.randomunlock.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class ItemRoller {
    // Each slot is 32px icon + 4px padding. Box shows 4 slots: 3 full + half on each side.
    private static final int ITEM_SIZE = 36;
    private static final int BOX_WIDTH = ITEM_SIZE * 4; // 144px — shows exactly 3 + half+half
    private static final int ROLL_LENGTH = 60; // how many items in the scrollable strip

    public static Data currentRollData = null;

    public static void renderItemRoller(GuiGraphics guiGraphics) {
        if (currentRollData == null) return;

        Minecraft mc = Minecraft.getInstance();
        int screenWidth = mc.getWindow().getGuiScaledWidth();

        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - currentRollData.startTime();
        long totalDuration = currentRollData.durationInSeconds() * 1000L;

        double t = Math.min(elapsed / (double) totalDuration, 1.0);
        double eased = easeOutCubic(t);

        var itemsToRender = currentRollData.getItemsToRender();

        // endItem is always at index ROLL_LENGTH - 1
        int maxScroll = (ROLL_LENGTH - 1) * ITEM_SIZE - (BOX_WIDTH / 2 - ITEM_SIZE / 2);
        int scrollOffset = (int) (eased * maxScroll);


        // Box: centered horizontally, near top
        int boxX = (screenWidth - BOX_WIDTH) / 2;
        int boxY = 10;
        int boxHeight = ITEM_SIZE;

        // --- Background ---
        guiGraphics.fill(boxX, boxY, boxX + BOX_WIDTH, boxY + boxHeight, 0xCC111111);
        // Subtle border
        guiGraphics.fill(boxX - 1,     boxY - 1,     boxX + BOX_WIDTH + 1, boxY,              0xFF444444);
        guiGraphics.fill(boxX - 1,     boxY + boxHeight, boxX + BOX_WIDTH + 1, boxY + boxHeight + 1, 0xFF444444);
        guiGraphics.fill(boxX - 1,     boxY,         boxX,                  boxY + boxHeight,  0xFF444444);
        guiGraphics.fill(boxX + BOX_WIDTH, boxY,     boxX + BOX_WIDTH + 1,  boxY + boxHeight,  0xFF444444);

        // --- Scissor to clip items ---
        guiGraphics.enableScissor(boxX, boxY, boxX + BOX_WIDTH, boxY + boxHeight);

        // Only render visible items + 1 buffer on each side
        int firstVisible = Math.max(0, scrollOffset / ITEM_SIZE - 1);
        int lastVisible = Math.min(itemsToRender.size() - 1, (scrollOffset + BOX_WIDTH) / ITEM_SIZE + 1);

        for (int i = firstVisible; i <= lastVisible; i++) {
            ResourceLocation itemLoc = itemsToRender.get(i);
            var item = BuiltInRegistries.ITEM.get(itemLoc);
            var itemStack = item.getDefaultInstance();

            int itemX = boxX + (i * ITEM_SIZE) - scrollOffset;
            int itemY = boxY + (ITEM_SIZE - 16) / 2; // center 16px icon in the slot

            guiGraphics.fill(itemX + 1, boxY + 1, itemX + ITEM_SIZE - 1, boxY + boxHeight - 1, 0x33FFFFFF);
            guiGraphics.renderItem(itemStack, itemX + (ITEM_SIZE - 16) / 2, itemY);
        }

        guiGraphics.disableScissor();

        // --- Fancy center marker (drawn on top of items) ---
        int centerX = boxX + BOX_WIDTH / 2;
        // Dark side vignettes to fade items out at edges
        guiGraphics.fill(boxX,                boxY, boxX + ITEM_SIZE / 2,      boxY + boxHeight, 0x99000000);
        guiGraphics.fill(boxX + BOX_WIDTH - ITEM_SIZE / 2, boxY, boxX + BOX_WIDTH, boxY + boxHeight, 0x99000000);
        // Gold highlight box around the center slot
        int hlX = centerX - ITEM_SIZE / 2;
        guiGraphics.fill(hlX,          boxY,              hlX + ITEM_SIZE, boxY + 2,              0xFFFFD700); // top
        guiGraphics.fill(hlX,          boxY + boxHeight - 2, hlX + ITEM_SIZE, boxY + boxHeight,   0xFFFFD700); // bottom
        guiGraphics.fill(hlX,          boxY,              hlX + 2,         boxY + boxHeight,       0xFFFFD700); // left
        guiGraphics.fill(hlX + ITEM_SIZE - 2, boxY,      hlX + ITEM_SIZE, boxY + boxHeight,       0xFFFFD700); // right
        // Red tick lines above and below
        guiGraphics.fill(centerX - 1, boxY - 6,          centerX + 1, boxY,           0xFFFF3333);
        guiGraphics.fill(centerX - 1, boxY + boxHeight,  centerX + 1, boxY + boxHeight + 6, 0xFFFF3333);

        if (t >= 1.0) {
            currentRollData = null;
        }
    }

    private static double easeOutCubic(double t) {
        return 1.0 - Math.pow(1.0 - t, 3);
    }

    public record Data(
        List<ResourceLocation> items,
        ResourceLocation endItem,
        int durationInSeconds,
        long startTime
    ) {
        /**
         * Builds a strip of ROLL_LENGTH items that ends on endItem.
         * Wraps/cycles through the pool so there are always enough items even with small pools.
         */
        public List<ResourceLocation> getItemsToRender() {
            // Pool: all items except the end item
            List<ResourceLocation> pool = new ArrayList<>(items);
            pool.remove(endItem);
            if (pool.isEmpty()) pool.add(endItem); // safety fallback

            List<ResourceLocation> strip = new ArrayList<>(ROLL_LENGTH);
            // Fill ROLL_LENGTH - 1 slots by cycling through the shuffled pool
            for (int i = 0; i < ROLL_LENGTH - 1; i++) {
                strip.add(pool.get(i % pool.size()));
            }
            // Last item is always the winner
            strip.add(endItem);

            int trailingCount = (BOX_WIDTH / ITEM_SIZE) + 2;
            for (int i = 0; i < trailingCount; i++) {
                strip.add(pool.get(i % pool.size()));
            }
            return strip;
        }
    }
}
