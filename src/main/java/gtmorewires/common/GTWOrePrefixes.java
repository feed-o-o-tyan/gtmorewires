package gtmorewires.common;

import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.api.unification.stack.MaterialStack;

import static gregtech.api.GTValues.M;
import static gregtech.api.unification.ore.OrePrefix.Flags.ENABLE_UNIFICATION;

/**
 * Ore prefixes for the new wire/cable sizes.
 * <p>
 * Ore dictionary names become e.g. {@code wireGt32Copper}, {@code cableGt64Aluminium}.
 * <p>
 * NOTE: this class is first loaded from the static initializer of GTCEu's {@code Insulation}
 * enum (see {@code InsulationMixin}), so it must not touch anything that needs materials to be
 * registered in its static initializer.
 */
public final class GTWOrePrefixes {

    // material amounts follow GTCEu: wireGtSingle = M/2, wireGtHex = M*8
    public static final OrePrefix wireGt32 = new OrePrefix("wireGt32", M * 16, null, null, ENABLE_UNIFICATION, null);
    public static final OrePrefix wireGt64 = new OrePrefix("wireGt64", M * 32, null, null, ENABLE_UNIFICATION, null);

    public static final OrePrefix cableGt32 = new OrePrefix("cableGt32", M * 16, null, null, ENABLE_UNIFICATION, null);
    public static final OrePrefix cableGt64 = new OrePrefix("cableGt64", M * 32, null, null, ENABLE_UNIFICATION, null);

    /**
     * Amount of insulation (rubber plates / 144mB units) per cable.
     * GTCEu uses 1, 1, 2, 3, 5 for 1x..16x, so this continues the sequence.
     */
    public static final int INSULATION_32 = 8;
    public static final int INSULATION_64 = 13;

    private GTWOrePrefixes() {}

    public static int getInsulationAmount(OrePrefix cablePrefix) {
        if (cablePrefix == cableGt32) return INSULATION_32;
        if (cablePrefix == cableGt64) return INSULATION_64;
        throw new IllegalArgumentException("Not a gtmorewires cable prefix: " + cablePrefix);
    }

    /** Called in preInit, after GTCEu materials are registered. */
    public static void init() {
        cableGt32.addSecondaryMaterial(
                new MaterialStack(Materials.Rubber, OrePrefix.plate.getMaterialAmount(Materials.Rubber) * INSULATION_32));
        cableGt64.addSecondaryMaterial(
                new MaterialStack(Materials.Rubber, OrePrefix.plate.getMaterialAmount(Materials.Rubber) * INSULATION_64));
    }
}
