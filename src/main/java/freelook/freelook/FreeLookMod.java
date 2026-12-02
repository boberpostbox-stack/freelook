package freelook.freelook;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import freelook.freelook.config.FreeLookConfig;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

@Mod(FreeLookMod.MOD_ID)
public class FreeLookMod {
    public static final String MOD_ID = "freelook";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static boolean isFreeLooking = false;
    private static CameraType lastPerspective;
    public static final FreeLookConfig config = new FreeLookConfig();

    private static final String CATEGORY = "freelook.key.category";
    private static final KeyMapping FREE_LOOK_KEY =
            new KeyMapping("freelook.key.activate", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F5, CATEGORY);
    private static final KeyMapping FREE_LOOK_SCREEN_KEY =
            new KeyMapping("freelook.key.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, CATEGORY);

    public FreeLookMod(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        modBus.addListener(this::onRegisterKeys);
        MinecraftForge.EVENT_BUS.register(this);

        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new FreelookScreen(parent)));
    }

    private void onRegisterKeys(RegisterKeyMappingsEvent event) {
        config.load();
        event.register(FREE_LOOK_KEY);
        event.register(FREE_LOOK_SCREEN_KEY);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();

        if (FREE_LOOK_SCREEN_KEY.consumeClick() && mc.screen == null) {
            mc.setScreen(new FreelookScreen());
        }

        if (mc.player == null) {
            isFreeLooking = false;
            return;
        }

        if (!config.isToggle()) {
            if (FREE_LOOK_KEY.isDown() && !isFreeLooking) {
                startFreeLooking(mc);
            } else if (!FREE_LOOK_KEY.isDown() && isFreeLooking) {
                stopFreeLooking(mc);
            }
        } else if (FREE_LOOK_KEY.consumeClick()) {
            if (!isFreeLooking) startFreeLooking(mc);
            else stopFreeLooking(mc);
        }
    }

    private static void startFreeLooking(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) return;
        // start the free camera from where the player is currently looking
        CameraOverriddenEntity cam = (CameraOverriddenEntity) (Object) player;
        cam.freelook$setCameraPitch(player.getXRot());
        cam.freelook$setCameraYaw(player.getYRot());

        lastPerspective = mc.options.getCameraType();
        if (lastPerspective == CameraType.FIRST_PERSON) {
            mc.options.setCameraType(config.getPerspective());
        }
        isFreeLooking = true;
    }

    private static void stopFreeLooking(Minecraft mc) {
        isFreeLooking = false;
        if (lastPerspective != null) mc.options.setCameraType(lastPerspective);
    }
}
