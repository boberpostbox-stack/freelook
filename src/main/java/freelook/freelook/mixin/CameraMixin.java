package freelook.freelook.mixin;

import freelook.freelook.CameraOverriddenEntity;
import freelook.freelook.FreeLookMod;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Camera#setup reads the entity's view rotation to orient the camera. While free-looking
 * we substitute our own independent yaw/pitch (the player's real rotation stays untouched,
 * so movement direction doesn't change). The third-person offset / mirrored-view logic that
 * follows in setup() keeps working since it derives from the camera's own rotation.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {

    @Redirect(method = "setup",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewYRot(F)F"))
    private float freelook$yRot(Entity entity, float partialTick) {
        if (FreeLookMod.isFreeLooking && entity instanceof LocalPlayer) {
            return ((CameraOverriddenEntity) (Object) entity).freelook$getCameraYaw();
        }
        return entity.getViewYRot(partialTick);
    }

    @Redirect(method = "setup",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewXRot(F)F"))
    private float freelook$xRot(Entity entity, float partialTick) {
        if (FreeLookMod.isFreeLooking && entity instanceof LocalPlayer) {
            return ((CameraOverriddenEntity) (Object) entity).freelook$getCameraPitch();
        }
        return entity.getViewXRot(partialTick);
    }
}
