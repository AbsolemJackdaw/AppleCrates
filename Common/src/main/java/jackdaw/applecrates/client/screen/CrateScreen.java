package jackdaw.applecrates.client.screen;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class CrateScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    protected static final Identifier TRADE_ARROW_SPRITE = Identifier.withDefaultNamespace("container/villager/trade_arrow");

    protected int guiStartX;
    protected int guiStartY;

    public CrateScreen(T menu, Inventory inventory, Component comp, int width, int height) {
        super(menu, inventory, comp, width, height);
    }

    @Override
    protected void init() {
        super.init();
        this.guiStartX = (this.width - this.imageWidth) / 2;
        this.guiStartY = (this.height - this.imageHeight) / 2;
    }

    public boolean isUnlimitedShop() {
        return false;
    }
}
