package com.fouristhenumber.utilitiesinexcess.compat.opencomputers;

import com.fouristhenumber.utilitiesinexcess.ModBlocks;

import li.cil.oc.api.Driver;

public final class OpenComputersCompat {

    private OpenComputersCompat() {}

    public static void init() {
        if (!ModBlocks.VOID_QUARRY.isEnabled()) return;
        Driver.add(new VoidQuarryDriver());
        Driver.add(new VoidQuarryEnvironmentProvider());
    }
}
