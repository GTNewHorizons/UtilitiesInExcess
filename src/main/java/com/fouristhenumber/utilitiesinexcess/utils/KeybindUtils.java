package com.fouristhenumber.utilitiesinexcess.utils;

import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.StatCollector;

import com.fouristhenumber.utilitiesinexcess.compat.Mods;
import com.fouristhenumber.utilitiesinexcess.compat.controlling.ControllingCompat;

public class KeybindUtils {

    public static String getKeyDisplayNameWithMouse(KeyBinding keyBinding) {
        return switch (keyBinding.getKeyCode()) {
            case -100 -> StatCollector.translateToLocal("uie.key.lclick");
            case -99 -> StatCollector.translateToLocal("uie.key.rclick");
            case -98 -> StatCollector.translateToLocal("uie.key.mclick");
            default -> getKeyDisplayName(keyBinding);
        };
    }

    private static String getKeyDisplayName(KeyBinding keyBinding) {
        final String keyName = GameSettings.getKeyDisplayString(keyBinding.getKeyCode());
        if (!Mods.Controlling.isLoaded()) {
            return keyName;
        }
        return ControllingCompat.getDisplayName(keyBinding, keyName);
    }
}
