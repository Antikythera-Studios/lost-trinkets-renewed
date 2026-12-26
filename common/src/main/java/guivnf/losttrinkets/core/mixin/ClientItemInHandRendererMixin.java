package guivnf.losttrinkets.core.mixin;

import guivnf.losttrinkets.api.LostTrinketsAPI;
import guivnf.losttrinkets.item.Itms;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemInHandRenderer.class)
public class ClientItemInHandRendererMixin {
    @Redirect(
            method = "renderArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/AbstractClientPlayer;isInvisible()Z"
            )
    )
    private boolean losttrinkets$keepFirstPersonArmVisible(AbstractClientPlayer player) {
        if (LostTrinketsAPI.getTrinkets(player).isActive(Itms.THA_GHOST.get())
                || LostTrinketsAPI.getTrinkets(player).isActive(Itms.MINDS_EYE.get())) {
            return false;
        }
        return player.isInvisible();
    }
}
