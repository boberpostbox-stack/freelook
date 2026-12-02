package freelook.freelook.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import freelook.freelook.FreeLookMod;
import net.minecraft.client.CameraType;
import net.minecraft.util.Mth;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class FreeLookConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private boolean isToggle = false;
    /** 1 = first person, 2 = front (second person), 3 = back (third person) */
    private int perspective = 3;

    public synchronized boolean isToggle() { return isToggle; }
    public synchronized void setToggle(boolean toggle) { this.isToggle = toggle; }

    public synchronized void setPerspective(int perspective) {
        this.perspective = Mth.clamp(perspective, 1, 3);
    }

    public synchronized void nextPerspective() {
        this.perspective = switch (perspective) {
            case 1 -> 2;
            case 3 -> 1;
            default -> 3;
        };
    }

    public synchronized CameraType getPerspective() {
        return switch (perspective) {
            case 1 -> CameraType.FIRST_PERSON;
            case 2 -> CameraType.THIRD_PERSON_FRONT;
            default -> CameraType.THIRD_PERSON_BACK;
        };
    }

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("freeLook.json");
    }

    public void save() {
        Path file = file();
        try {
            Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file)) {
                GSON.toJson(this, FreeLookConfig.class, w);
            }
            FreeLookMod.LOGGER.info("Saved config");
        } catch (Exception e) {
            FreeLookMod.LOGGER.error("Failed to write file {}", file.getFileName(), e);
        }
    }

    public void reset() {
        setToggle(false);
        setPerspective(3);
    }

    public void load() {
        Path file = file();
        if (!Files.exists(file)) {
            reset();
            return;
        }
        try (Reader r = Files.newBufferedReader(file)) {
            FreeLookConfig loaded = GSON.fromJson(r, FreeLookConfig.class);
            if (loaded == null) { reset(); return; }
            setPerspective(loaded.perspective);
            setToggle(loaded.isToggle);
        } catch (Exception e) {
            FreeLookMod.LOGGER.error("Failed to read file {}", file.getFileName(), e);
        }
    }
}
