package gtmorewires.mixins;

import gregtech.api.unification.ore.OrePrefix;
import gregtech.common.pipelike.cable.Insulation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Exposes the private enum constructor of {@link Insulation}.
 * The first two parameters are the implicit enum name and ordinal.
 */
@Mixin(value = Insulation.class, remap = false)
public interface InsulationAccessor {

    @Invoker("<init>")
    static Insulation gtmorewires$create(String enumName, int ordinal, String name, float thickness, int amperage,
                                     int lossMultiplier, OrePrefix orePrefix, int insulated) {
        throw new AssertionError();
    }
}
