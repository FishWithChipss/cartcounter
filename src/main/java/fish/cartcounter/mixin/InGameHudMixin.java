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

    private static final float TEXT_SCALE = 0.90f;
    private static final int TEXT_Y_OFFSET = 8;

    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (!CartCounter.enabled) {
            return;
        }

        if (client.player == null || client.options.hudHidden || client.world == null) {
            return;
        }

        if (client.currentScreen != null) {
            return;
        }

        if (client.player.isCreative() || client.player.isSpectator()) {
            return;
        }

        PlayerEntity player = client.player;
        int cartCount = countTntMinecarts(player);

        if (cartCount > 0) {
            renderCartCounter(context, client, cartCount);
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

    private void renderCartCounter(DrawContext context, MinecraftClient client, int count) {
        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        int centerX = screenWidth / 2;
        int y = screenHeight - 45;

        int x = centerX - 8;

        context.drawItem(Items.TNT_MINECART.getDefaultStack(), x, y);

        String countText = String.valueOf(count);

        int color;
        if (count >= 7) {
            color = 0x55FF55;
        } else if (count >= 5) {
            color = 0xFFAA00;
        } else {
            color = 0xFF5555;
        }

        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 200);
        context.getMatrices().translate(x + 8, y + TEXT_Y_OFFSET, 0);
        context.getMatrices().scale(TEXT_SCALE, TEXT_SCALE, 1.0f);

        int textWidth = client.textRenderer.getWidth(countText);

        context.drawText(
                client.textRenderer,
                countText,
                (int)(-textWidth * TEXT_SCALE / 2), // Center the scaled text
                0,
                color,
                true
        );

        context.getMatrices().pop();
    }
}