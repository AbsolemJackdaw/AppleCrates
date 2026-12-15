package jackdaw.applecrates.client.screen;

import jackdaw.applecrates.Constants;
import jackdaw.applecrates.Content;
import jackdaw.applecrates.client.screen.widget.HoverTooltipButton;
import jackdaw.applecrates.client.screen.widget.SaleButton;
import jackdaw.applecrates.container.CrateMenuBuyer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class CrateScreenBuyer extends CrateScreen<CrateMenuBuyer> {
    private static final Identifier BUYER = Identifier.fromNamespaceAndPath(Constants.MODID, "textures/gui/buyer.png");

    public CrateScreenBuyer(CrateMenuBuyer menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, Component.translatable(title.getString()), 176, 143);
        this.inventoryLabelX = titleLabelX;
        this.inventoryLabelY = titleLabelY + 40;
    }

    public boolean isUnlimitedShop() {
        return menu.isUnlimitedShop;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(
                new SaleButtonBuyer(
                        this.guiStartX + 14,
                        this.guiStartY + 19,
                        (button) -> {
                            if (isUnlimitedShop() || !menu.outOfStock())
                                Content.buyerGuiButton.accept();
                        })
        );
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, BUYER, guiStartX, guiStartY, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        super.extractContents(graphics, mouseX, mouseY, a);


        if (menu.outOfStock() && !isUnlimitedShop())
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, TRADE_ARROW_SPRITE, guiStartX + 40, guiStartY + 24, 10, 9, 0xffff0000);
        else
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, TRADE_ARROW_SPRITE, guiStartX + 40, guiStartY + 24, 10, 9, 0xff00ff00);
        renderTrade(graphics, 0, guiStartX, guiStartY);
        renderTrade(graphics, 1, guiStartX, guiStartY);
        super.extractCarriedItem(graphics, mouseX, mouseY);
        super.extractSnapbackItem(graphics);
        this.extractTooltip(graphics, mouseX, mouseY);
    }

    //slots are invisible for aesthetic and syncing purposes. draw itemstacks by hand
    private void renderTrade(GuiGraphicsExtractor graphics, int slotId, int x, int y) {
        if (!menu.adapter.getSavedTradeSlotsItem(slotId).isEmpty()) {
            ItemStack saleStack = menu.adapter.getSavedTradeSlotsItem(slotId);
            int xo = slotId == 0 ? 16 : 57;
            int yo = 20;
            graphics.fakeItem(saleStack, x + xo, y + yo);
            graphics.itemDecorations(this.font, saleStack, x + xo, y + yo);
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        for (var childwidget : children()) {
            if (childwidget instanceof HoverTooltipButton hoverTooltipButton && childwidget instanceof AbstractWidget widget) {
                if (widget.active && widget.isHovered() && widget.visible) {
                    hoverTooltipButton.renderToolTip(graphics, mouseX, mouseY);
                }
            }
        }
    }

    @Override
    public void onClose() {
        super.onClose();
    }

    private class SaleButtonBuyer extends SaleButton {
        public SaleButtonBuyer(int x, int y, OnPress press) {
            super(x, y, Component.translatable("crate.button.sale.buyer"), press);
        }

        @Override
        public void doRenderTip(GuiGraphicsExtractor graphics, int pMouseX, int pMouseY, int slot) {
        }

        @Override
        public void renderToolTip(GuiGraphicsExtractor graphics, int pMouseX, int pMouseY) {
            ItemStack pay = menu.adapter.getSavedTradeSlotsItem(0);
            ItemStack result = menu.adapter.getSavedTradeSlotsItem(1);

            List<Component> list;
            if (pMouseX < this.getX() + 20 && !pay.isEmpty()) {
                list = (pay.getTooltipLines(Item.TooltipContext.EMPTY, minecraft.player, TooltipFlag.NORMAL));
                graphics.setComponentTooltipForNextFrame(CrateScreenBuyer.this.font, list, pMouseX, pMouseY);
            } else if (pMouseX > this.getX() + this.width - 25 && !result.isEmpty()) {
                list = (result.getTooltipLines(Item.TooltipContext.EMPTY, minecraft.player, TooltipFlag.NORMAL));
                graphics.setComponentTooltipForNextFrame(CrateScreenBuyer.this.font, list, pMouseX, pMouseY);
            }
        }
    }
}