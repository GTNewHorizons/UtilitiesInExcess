package com.fouristhenumber.utilitiesinexcess.compat.controlling;

import net.minecraft.client.settings.KeyBinding;

import com.blamejared.controlling.keybinding.ComboKeyBinding;

public final class ControllingCompat {

    private ControllingCompat() {}

    public static String getDisplayName(KeyBinding keyBinding, String fallback) {
        if (keyBinding instanceof ComboKeyBinding comboKeyBinding) {
            return comboKeyBinding.controlling$getDisplayName();
        }
        return fallback;
    }
}
