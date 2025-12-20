package fish.cartcounter.mixin;

import fish.cartcounter.CartCounter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (!CartCounter.config.display.enabled.get()) {
            return;
        }

        if (client.player == null || client.options.hudHidden || client.world == null) {
            return;
        }

        if (client.player.isCreative() && !CartCounter.config.display.showInCreative.get()) {
            return;
        }

        if (client.player.isSpectator() && !CartCounter.config.display.showInSpectator.get()) {
            return;
        }

        PlayerEntity player = client.player;
        int cartCount = countTntMinecarts(player);

        if (cartCount > 0) {
            renderCartCounter(context, cartCount);
        }
    }

    private int countTntMinecarts(PlayerEntity player) {
        int count = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            if (player.getInventory().getStack(i).isOf(Items.TNT_MINECART)) {
                count += player.getInventory().getStack(i).getCount();
            }
        }
        return count;
    }

    private void renderCartCounter(DrawContext context, int count) {
        MinecraftClient client = MinecraftClient.getInstance();
        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        int baseX = (screenWidth / 2) - 8;
        int baseY = screenHeight - 52;

        int x = baseX + CartCounter.config.display.xOffset.get();
        int y = baseY + CartCounter.config.display.yOffset.get();

        context.drawItem(Items.TNT_MINECART.getDefaultStack(), x, y);

        String countText = String.valueOf(count);
        int color = CartCounter.config.getColorForCount(count);
        float textScale = CartCounter.config.getTextScale();
        int textYOffset = CartCounter.config.display.textYOffset.get();

        // get the matrix stack
        org.joml.Matrix3x2fStack matrices = context.getMatrices();

        matrices.pushMatrix();
        matrices.translate(x + 8, y + textYOffset);
        matrices.scale(textScale, textScale);

        int textWidth = client.textRenderer.getWidth(countText);

        context.drawText(
                client.textRenderer,
                countText,
                -textWidth / 2,
                0,
                color,
                true
        );

        matrices.popMatrix();
    }

}