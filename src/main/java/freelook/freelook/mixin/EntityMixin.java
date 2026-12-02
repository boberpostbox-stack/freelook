package freelook.freelook.mixin;

import freelook.freelook.CameraOverriddenEntity;
import freelook.freelook.FreeLookMod;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin implements CameraOverriddenEntity {
    @Unique private float cameraPitch;
    @Unique private float cameraYaw;

    // Entity#turn(double yRot, double xRot): mouse deltas
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void freelook$changeCameraLookDirection(double yDelta, double xDelta, CallbackInfo ci) {
        if (FreeLookMod.isFreeLooking && (Object) this instanceof LocalPlayer) {
            double pitchDelta = xDelta * 0.15D;
            double yawDelta = yDelta * 0.15D;
            this.cameraPitch = Mth.clamp(this.cameraPitch + (float) pitchDelta, -90.0F, 90.0F);
            this.cameraYaw += (float) yawDelta;
            ci.cancel();
        }
    }

    @Override public float freelook$getCameraPitch() { return cameraPitch; }
    @Override public float freelook$getCameraYaw() { return cameraYaw; }
    @Override public void freelook$setCameraPitch(float pitch) { this.cameraPitch = pitch; }
    @Override public void freelook$setCameraYaw(float yaw) { this.cameraYaw = yaw; }
}
