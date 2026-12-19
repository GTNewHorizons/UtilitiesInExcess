package com.fouristhenumber.utilitiesinexcess.config.transfer;

import com.fouristhenumber.utilitiesinexcess.UtilitiesInExcess;
import com.gtnewhorizon.gtnhlib.config.Config;

@Config(modid = UtilitiesInExcess.MODID, category = "transfer")
public class TransferConfig {

    @Config.Ignore
    public static final TransferConfig INSTANCE = new TransferConfig();

    @Config.Comment("Should the transfer system be enabled.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public boolean EnableTransferSystem;

    @Config.Comment("If true, World Interaction Upgrades can produce water from an infinite source.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public boolean WorldInteractionInfiniteWater;

    @Config.Comment("If true, World Interaction Upgrades can collect dropped items from the world.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public boolean WorldInteractionVacuumItems;

    @Config.Comment("If true, World Interaction Upgrades can produce cobblestone from a cobblestone generator.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public boolean WorldInteractionCobblegen;

    @Config.Comment("If true, World Interaction Upgrades can perform autocrafting.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public boolean WorldInteractionAutocrafting;
}
