package com.Polarice3.Goety.config;

import com.Polarice3.Goety.Goety;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.core.io.WritingMode;
import net.minecraftforge.common.ForgeConfigSpec;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ConfigLoader {

    public static void loadConfig(ForgeConfigSpec config, String path) {
        CommentedFileConfig file = build(path);
        try {
            file.load();
        } catch (ParsingException exception) {
            file.close();
            Goety.LOGGER.warn("Goety config {} is corrupted and could not be read, backing it up and recreating it with default values", path, exception);
            backUp(path);
            file = build(path);
            file.load();
        }
        config.setConfig(file);
    }

    private static CommentedFileConfig build(String path) {
        return CommentedFileConfig.builder(new File(path))
                .sync()
                .autosave()
                .writingMode(WritingMode.REPLACE)
                .build();
    }

    private static void backUp(String path) {
        Path original = new File(path).toPath();
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
        Path backup = original.resolveSibling(original.getFileName() + "." + stamp + ".bak");
        try {
            Files.move(original, backup, StandardCopyOption.REPLACE_EXISTING);
            Goety.LOGGER.warn("Corrupted config backed up to {}", backup);
        } catch (IOException moveException) {
            Goety.LOGGER.error("Could not back up corrupted config {}, deleting it instead", path, moveException);
            try {
                Files.deleteIfExists(original);
            } catch (IOException deleteException) {
                Goety.LOGGER.error("Could not delete corrupted config {}", path, deleteException);
            }
        }
    }
}
