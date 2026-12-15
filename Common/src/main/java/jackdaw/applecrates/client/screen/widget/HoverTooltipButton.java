package jackdaw.applecrates.client.screen.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public interface HoverTooltipButton {
    Component getHovertext();

    void renderToolTip(GuiGraphicsExtractor graphics, int pMouseX, int pMouseY);
}
