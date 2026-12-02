package ayac.chestcavityemi;

import net.minecraftforge.fml.common.Mod;

/** Client-only EMI integration for Chest Cavity. */
@Mod(ChestCavityEmi.MOD_ID)
public final class ChestCavityEmi {
    public static final String MOD_ID = "chestcavity_emi";

    public ChestCavityEmi() {
        // EMI discovers the client plugin through @EmiEntrypoint.
    }
}
