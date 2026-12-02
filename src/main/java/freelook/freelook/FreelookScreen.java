package freelook.freelook;

import freelook.freelook.config.FreeLookConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FreelookScreen extends Screen {
    private final FreeLookConfig config = FreeLookMod.config;
    private final Screen parent;

    public FreelookScreen() { this(null); }

    public FreelookScreen(Screen parent) {
        super(Component.translatable("freelook.menu.title"));
        this.parent = parent;
    }

    private Component getModeText() {
        return Component.translatable(config.isToggle() ? "freelook.menu.toggle" : "freelook.menu.hold");
    }

    private Component getPerspectiveText() {
        return Component.translatable(switch (config.getPerspective()) {
            case FIRST_PERSON -> "freelook.menu.perspective.first";
            case THIRD_PERSON_FRONT -> "freelook.menu.perspective.second";
            case THIRD_PERSON_BACK -> "freelook.menu.perspective.third";
        });
    }

    @Override
    protected void init() {
        config.load();
        this.addRenderableWidget(Button.builder(getModeText(), button -> {
            config.setToggle(!config.isToggle());
            button.setMessage(getModeText());
        }).bounds(this.width / 2 - 100, this.height / 2 - 100, 200, 20).build());

        this.addRenderableWidget(Button.builder(getPerspectiveText(), button -> {
            config.nextPerspective();
            button.setMessage(getPerspectiveText());
        }).bounds(this.width / 2 - 100, this.height / 2 - 50, 200, 20).build());
    }

    @Override
    public void removed() {
        config.save();
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }
}
