package com.Polarice3.Goety.init;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.apache.commons.lang3.ArrayUtils;
import org.lwjgl.glfw.GLFW;

public class ModKeybindings {
    public static KeyMapping[] keyBindings = new KeyMapping[15];

    public static void init(){
        keyBindings[0] = new KeyMapping("key.goety.focusCircle", GLFW.GLFW_KEY_X, "key.goety.category");
        keyBindings[1] = new KeyMapping("key.goety.bag", GLFW.GLFW_KEY_C, "key.goety.category");
        keyBindings[2] = new KeyMapping("key.goety.witch.robe", GLFW.GLFW_KEY_V, "key.goety.witch.category");
        keyBindings[3] = new KeyMapping("key.goety.ceaseFire", GLFW.GLFW_KEY_B, "key.goety.category");
        keyBindings[4] = new KeyMapping("key.goety.lich.magnet", GLFW.GLFW_KEY_R, "key.goety.lich.category");
        keyBindings[5] = new KeyMapping("key.goety.lich.nightVision", GLFW.GLFW_KEY_M, "key.goety.lich.category");
        keyBindings[6] = new KeyMapping("key.goety.witch.extractPotions", GLFW.GLFW_KEY_G, "key.goety.witch.category");
        keyBindings[7] = new KeyMapping("key.goety.witch.brewBag", GLFW.GLFW_KEY_H, "key.goety.witch.category");
        keyBindings[8] = new KeyMapping("key.goety.witch.brewCircle", GLFW.GLFW_KEY_J, "key.goety.witch.category");
        keyBindings[9] = new KeyMapping("key.goety.mount.roar", GLFW.GLFW_KEY_R, "key.goety.mount.category");
        keyBindings[10] = new KeyMapping("key.goety.mount.freeRoam", GLFW.GLFW_KEY_H, "key.goety.mount.category");
        keyBindings[11] = new KeyMapping("key.goety.lich.lichForm", GLFW.GLFW_KEY_N, "key.goety.lich.category");
        keyBindings[12] = new KeyMapping("key.goety.lich.laugh", GLFW.GLFW_KEY_K, "key.goety.lich.category");
        keyBindings[13] = new KeyMapping("key.goety.activate_curio", GLFW.GLFW_KEY_G, "key.goety.category");
        keyBindings[14] = new KeyMapping("key.goety.dismiss", GLFW.GLFW_KEY_KP_DECIMAL, "key.goety.category");

        for (KeyMapping keyBinding : keyBindings) {
            Minecraft.getInstance().options.keyMappings = ArrayUtils.add(Minecraft.getInstance().options.keyMappings, keyBinding);
        }
    }

    public static KeyMapping wandCircle(){
        if (keyBindings[0] != null) {
            return keyBindings[0];
        } else {
            return null;
        }
    }

    public static KeyMapping focusBag(){
        if (keyBindings[1] != null) {
            return keyBindings[1];
        } else {
            return null;
        }
    }

    public static KeyMapping witchRobes(){
        if (keyBindings[2] != null) {
            return keyBindings[2];
        } else {
            return null;
        }
    }

    public static KeyMapping ceaseFire(){
        if (keyBindings[3] != null) {
            return keyBindings[3];
        } else {
            return null;
        }
    }

    public static KeyMapping lichMagnet(){
        if (keyBindings[4] != null) {
            return keyBindings[4];
        } else {
            return null;
        }
    }

    public static KeyMapping lichNightVision(){
        if (keyBindings[5] != null) {
            return keyBindings[5];
        } else {
            return null;
        }
    }

    public static KeyMapping extractPotion(){
        if (keyBindings[6] != null) {
            return keyBindings[6];
        } else {
            return null;
        }
    }

    public static KeyMapping brewBag(){
        if (keyBindings[7] != null) {
            return keyBindings[7];
        } else {
            return null;
        }
    }

    public static KeyMapping brewCircle(){
        if (keyBindings[8] != null) {
            return keyBindings[8];
        } else {
            return null;
        }
    }

    public static KeyMapping ravagerRoar(){
        if (keyBindings[9] != null) {
            return keyBindings[9];
        } else {
            return null;
        }
    }

    public static KeyMapping autonomous(){
        if (keyBindings[10] != null) {
            return keyBindings[10];
        } else {
            return null;
        }
    }

    public static KeyMapping lichForm(){
        if (keyBindings[11] != null) {
            return keyBindings[11];
        } else {
            return null;
        }
    }

    public static KeyMapping lichLaugh(){
        if (keyBindings[12] != null) {
            return keyBindings[12];
        } else {
            return null;
        }
    }

    public static KeyMapping useCurios(){
        if (keyBindings[13] != null) {
            return keyBindings[13];
        } else {
            return null;
        }
    }

    public static KeyMapping dismissTempServants(){
        if (keyBindings[14] != null) {
            return keyBindings[14];
        } else {
            return null;
        }
    }

}
