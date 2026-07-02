package ru.alexander1248.inventory_reimagined.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;

import java.util.List;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
    @Unique
    private static final String[] inventory_reimagined$LITERALS = List.of("", "k", "M", "G", "T", "P", "E").toArray(new String[0]);
    @Shadow
    @Final
    private PoseStack pose;

    @Shadow
    public abstract int drawString(Font font, String text, int x, int y, int color, boolean shadow);



    @Redirect(
            method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I",
                    ordinal = 0
            )
    )
    private int inventory_reimagined$drawScaledItemCount(
            GuiGraphics instance,
            Font font,
            String text,
            int x,
            int y,
            int color,
            boolean shadow,
            Font originalFont,
            ItemStack itemStack,
            int slotX,
            int slotY,
            String customText
    ) {
        int width = font.width(text);
        float scale;
        if (itemStack.isEmpty() || itemStack.getCount() == 1) scale = 1f;
        else {
            int count = itemStack.getCount();
            int degree = 0;
            while (count >= InventoryReimagined.CONFIG.slotTextCompactionLimit()) {
                count /= 1000;
                degree++;
            }
            text = count + inventory_reimagined$LITERALS[degree];
            x += width;
            width = font.width(text);
            x -= width;
            scale = 1f / (1f + 0.25f * Mth.floor(Mth.log2(count) * 0.30103f));
        }


        float scaledX = (x + width - 2) / scale - width + 2;
        float scaledY = (y + font.lineHeight - 3) / scale - font.lineHeight + 3;

        this.pose.pushPose();
        this.pose.scale(scale, scale, 1.0F);
        int result = this.drawString(font, text, (int) scaledX, (int) scaledY, color, shadow);
        this.pose.popPose();
        return result;
    }
}
