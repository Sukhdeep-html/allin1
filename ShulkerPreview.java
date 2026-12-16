package dev.sukhdeep.allinone;

import dev.sukhdeep.allinone.mixin.HandledScreenAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Hold Ctrl+B while hovering a shulker box in any inventory screen to see its contents.
 * Press Ctrl+Shift+V to lock the preview so you can hover its items. Esc closes it.
 */
public final class ShulkerPreview {
    private ShulkerPreview() {}

    private static final int COLS = 9, ROWS = 3, CELL = 18, PAD = 7, TITLE = 12;
    private static final int W = COLS * CELL + PAD * 2;
    private static final int H = ROWS * CELL + PAD * 2 + TITLE;

    private static Screen lastScreen;
    private static boolean locked;
    private static ItemStack lockedStack = ItemStack.EMPTY;
    private static int lockX, lockY;
    private static boolean prevLockCombo;

    public static void init() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof HandledScreen<?> handled)) return;
            if (screen != lastScreen) {
                lastScreen = screen;
                locked = false;
                lockedStack = ItemStack.EMPTY;
            }
            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> render(handled, ctx, mx, my));
        });
    }

    private static boolean key(long win, int k) {
        return GLFW.glfwGetKey(win, k) == GLFW.GLFW_PRESS;
    }

    private static void render(HandledScreen<?> screen, DrawContext ctx, int mx, int my) {
        if (!Config.SHULKER_DISPLAY) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        long win = mc.getWindow().getHandle();

        boolean ctrl = key(win, GLFW.GLFW_KEY_LEFT_CONTROL) || key(win, GLFW.GLFW_KEY_RIGHT_CONTROL);
        boolean shift = key(win, GLFW.GLFW_KEY_LEFT_SHIFT) || key(win, GLFW.GLFW_KEY_RIGHT_SHIFT);
        boolean b = key(win, GLFW.GLFW_KEY_B);
        boolean v = key(win, GLFW.GLFW_KEY_V);
        boolean esc = key(win, GLFW.GLFW_KEY_ESCAPE);

        boolean lockCombo = ctrl && shift && v;
        boolean lockEdge = lockCombo && !prevLockCombo;
        prevLockCombo = lockCombo;

        if (locked) {
            if (esc) {
                locked = false;
                lockedStack = ItemStack.EMPTY;
            } else {
                drawPanel(mc, ctx, lockedStack, lockX, lockY, mx, my, true);
                return;
            }
        }

        ItemStack hovered = hoveredStack(screen);
        if (!isShulker(hovered)) return;

        if (lockEdge) {
            locked = true;
            lockedStack = hovered.copy();
            lockX = clamp(mx + 12, 4, screen.width - W - 4);
            lockY = clamp(my + 12, 4, screen.height - H - 4);
            drawPanel(mc, ctx, lockedStack, lockX, lockY, mx, my, true);
            return;
        }

        if (ctrl && b) {
            int x = clamp(mx + 12, 4, screen.width - W - 4);
            int y = clamp(my + 12, 4, screen.height - H - 4);
            drawPanel(mc, ctx, hovered, x, y, mx, my, false);
        }
    }

    private static ItemStack hoveredStack(HandledScreen<?> screen) {
        Slot slot = ((HandledScreenAccessor) screen).sukh$getFocusedSlot();
        return slot != null && slot.hasStack() ? slot.getStack() : ItemStack.EMPTY;
    }

    private static boolean isShulker(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof ShulkerBoxBlock;
    }

    private static List<ItemStack> contents(ItemStack shulker) {
        List<ItemStack> list = new ArrayList<>();
        ContainerComponent c = shulker.get(DataComponentTypes.CONTAINER);
        if (c != null) c.stream().forEach(list::add);
        while (list.size() < COLS * ROWS) list.add(ItemStack.EMPTY);
        return list;
    }

    private static void drawPanel(MinecraftClient mc, DrawContext ctx, ItemStack shulker, int x, int y,
                                  int mx, int my, boolean tooltips) {
        // background + border
        ctx.fill(x - 1, y - 1, x + W + 1, y + H + 1, 0xFF3B1E6B);
        ctx.fill(x, y, x + W, y + H, 0xF0160A24);
        ctx.drawText(mc.textRenderer, shulker.getName(), x + PAD, y + 4, 0xFFFFFFFF, false);

        List<ItemStack> items = contents(shulker);
        ItemStack hoveredItem = ItemStack.EMPTY;
        int hx = 0, hy = 0;

        for (int i = 0; i < COLS * ROWS; i++) {
            int sx = x + PAD + (i % COLS) * CELL;
            int sy = y + PAD + TITLE + (i / COLS) * CELL;
            ctx.fill(sx, sy, sx + CELL - 2, sy + CELL - 2, 0xFF3A3A3A);
            ItemStack s = items.get(i);
            if (s.isEmpty()) continue;
            ctx.drawItem(s, sx, sy);
            ctx.drawStackOverlay(mc.textRenderer, s, sx, sy);
            if (mx >= sx && mx < sx + 16 && my >= sy && my < sy + 16) {
                hoveredItem = s;
                hx = sx;
                hy = sy;
            }
        }

        if (tooltips && !hoveredItem.isEmpty()) {
            ctx.fill(hx, hy, hx + 16, hy + 16, 0x80FFFFFF);
            ctx.drawItemTooltip(mc.textRenderer, hoveredItem, mx, my);
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(v, Math.max(lo, hi)));
    }
}
