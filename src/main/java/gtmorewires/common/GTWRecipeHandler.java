package gtmorewires.common;

import gregtech.api.GTValues;
import gregtech.api.recipes.ModHandler;
import gregtech.api.recipes.builders.AssemblerRecipeBuilder;
import gregtech.api.unification.OreDictUnifier;
import gregtech.api.unification.stack.UnificationEntry;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.properties.PropertyKey;
import gregtech.api.unification.material.properties.WireProperties;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.api.util.GTUtility;

import static gregtech.api.GTValues.*;
import static gregtech.api.recipes.RecipeMaps.ASSEMBLER_RECIPES;
import static gregtech.api.recipes.RecipeMaps.PACKER_RECIPES;
import static gregtech.api.recipes.RecipeMaps.WIREMILL_RECIPES;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static gtmorewires.common.GTWOrePrefixes.*;

/**
 * Recipes for 32x / 64x wires and cables.
 *
 * <pre>
 * Wiremill: 16 ingots + circuit 32 -> 32x wire
 *
 * Crafting (2x2 OK): 2x 16x -> 32x, 4x 8x -> 32x, 32x -> 2x 16x, 2x 32x -> 64x, 4x 16x -> 64x, 64x -> 2x 32x
 *
 * Packer (wire combining, same style as GTCEu's 1x-16x packer recipes):
 *   2x 16x wire + circuit 2  -> 32x wire
 *   2x 32x wire + circuit 2  -> 64x wire
 *   4x 16x wire + circuit 4  -> 64x wire
 *   32x wire + circuit 1     -> 32x 1x wire
 *   64x wire + circuit 1     -> 64x 1x wire
 *   32x wire + circuit 3     -> 2x 16x wire
 *   64x wire + circuit 3     -> 2x 32x wire
 *
 * Cable covering: same rules as GTCEu's WireRecipeHandler, with 8 / 13 insulation units
 *   Assembler: Rubber (<= EV, + PVC foil at EV), Silicone Rubber, SBR (PVC foil >= EV, PPS foil >= LuV)
 *   Packer   : wire + rubber plates (<= LV cables, replaces the hand-crafting recipe that would not fit a grid)
 *
 * Cable stripping (packer): cable -> wire + rubber plates
 * </pre>
 */
public final class GTWRecipeHandler {

    private GTWRecipeHandler() {}

    public static void register() {
        // 1x wire is generated for every WIRE material, so hook the wiremill recipe there (like GTCEu does)
        wireGtSingle.addProcessingHandler(PropertyKey.WIRE, GTWRecipeHandler::processWiremill);

        wireGt32.addProcessingHandler(PropertyKey.WIRE, GTWRecipeHandler::generateManualCombining);
        wireGt64.addProcessingHandler(PropertyKey.WIRE, GTWRecipeHandler::generateManualCombining);

        wireGt32.addProcessingHandler(PropertyKey.WIRE, GTWRecipeHandler::processWire32);
        wireGt64.addProcessingHandler(PropertyKey.WIRE, GTWRecipeHandler::processWire64);

        wireGt32.addProcessingHandler(PropertyKey.WIRE, GTWRecipeHandler::generateCableCovering);
        wireGt64.addProcessingHandler(PropertyKey.WIRE, GTWRecipeHandler::generateCableCovering);

        cableGt32.addProcessingHandler(PropertyKey.WIRE, GTWRecipeHandler::processCableStripping);
        cableGt64.addProcessingHandler(PropertyKey.WIRE, GTWRecipeHandler::processCableStripping);
    }

    /**
     * Wiremill: 16 ingots (gems/dusts) + programmed circuit 32 -> 32x wire.
     * Same formula as GTCEu's 2x-16x wiremill recipes (amount = materialAmount / M, circuit = amount * 2).
     * 64x would need circuit 64, which does not exist.
     */
    private static void processWiremill(OrePrefix wirePrefix, Material material, WireProperties property) {
        OrePrefix prefix = material.hasProperty(PropertyKey.INGOT) ? ingot :
                material.hasProperty(PropertyKey.GEM) ? gem : dust;
        int multiplier = (int) (wireGt32.getMaterialAmount(material) / GTValues.M); // 16

        WIREMILL_RECIPES.recipeBuilder()
                .input(prefix, material, multiplier)
                .circuitMeta(multiplier * 2) // 32
                .output(wireGt32, material)
                .duration((int) (material.getMass() * multiplier))
                .EUt(material.getBlastTemperature() >= 2800 ? VA[LV] : VA[ULV])
                .buildAndRegister();
    }

    /**
     * Shapeless crafting (all fit the 2x2 inventory grid), same style as GTCEu's 1x-16x recipes:
     * 2x 16x -> 32x, 4x 8x -> 32x, 32x -> 2x 16x,
     * 2x 32x -> 64x, 4x 16x -> 64x, 64x -> 2x 32x
     */
    private static void generateManualCombining(OrePrefix wirePrefix, Material material, WireProperties property) {
        OrePrefix half = wirePrefix == wireGt32 ? wireGtHex : wireGt32;
        OrePrefix quarter = wirePrefix == wireGt32 ? wireGtOctal : wireGtHex;
        String size = wirePrefix == wireGt32 ? "32" : "64";

        ModHandler.addShapelessRecipe(String.format("gtmorewires_%s_wire_%s_doubling", material, size),
                OreDictUnifier.get(wirePrefix, material),
                new UnificationEntry(half, material),
                new UnificationEntry(half, material));

        ModHandler.addShapelessRecipe(String.format("gtmorewires_%s_wire_%s_quadrupling", material, size),
                OreDictUnifier.get(wirePrefix, material),
                new UnificationEntry(quarter, material),
                new UnificationEntry(quarter, material),
                new UnificationEntry(quarter, material),
                new UnificationEntry(quarter, material));

        ModHandler.addShapelessRecipe(String.format("gtmorewires_%s_wire_%s_splitting", material, size),
                OreDictUnifier.get(half, material, 2),
                new UnificationEntry(wirePrefix, material));
    }

    private static void processWire32(OrePrefix prefix, Material material, WireProperties property) {
        // combine
        PACKER_RECIPES.recipeBuilder()
                .input(wireGtHex, material, 2)
                .circuitMeta(2)
                .output(wireGt32, material)
                .buildAndRegister();

        // split into 1x wires
        PACKER_RECIPES.recipeBuilder()
                .input(wireGt32, material)
                .circuitMeta(1)
                .output(wireGtSingle, material, 32)
                .buildAndRegister();

        // split into halves
        PACKER_RECIPES.recipeBuilder()
                .input(wireGt32, material)
                .circuitMeta(3)
                .output(wireGtHex, material, 2)
                .buildAndRegister();
    }

    private static void processWire64(OrePrefix prefix, Material material, WireProperties property) {
        // combine
        PACKER_RECIPES.recipeBuilder()
                .input(wireGt32, material, 2)
                .circuitMeta(2)
                .output(wireGt64, material)
                .buildAndRegister();

        PACKER_RECIPES.recipeBuilder()
                .input(wireGtHex, material, 4)
                .circuitMeta(4)
                .output(wireGt64, material)
                .buildAndRegister();

        // split into 1x wires
        PACKER_RECIPES.recipeBuilder()
                .input(wireGt64, material)
                .circuitMeta(1)
                .output(wireGtSingle, material, 64)
                .buildAndRegister();

        // split into halves
        PACKER_RECIPES.recipeBuilder()
                .input(wireGt64, material)
                .circuitMeta(3)
                .output(wireGt32, material, 2)
                .buildAndRegister();
    }

    private static void generateCableCovering(OrePrefix wirePrefix, Material material, WireProperties property) {
        // superconductors have no cables
        if (property.isSuperconductor()) return;

        OrePrefix cablePrefix = wirePrefix == wireGt32 ? cableGt32 : cableGt64;
        int insulationAmount = getInsulationAmount(cablePrefix);
        int voltageTier = GTUtility.getTierByVoltage(property.getVoltage());

        // Packer with rubber plates (ULV-LV), equivalent of GTCEu's hand-crafting recipe
        if (voltageTier <= LV) {
            PACKER_RECIPES.recipeBuilder()
                    .input(wirePrefix, material)
                    .input(plate, Rubber, insulationAmount)
                    .output(cablePrefix, material)
                    .duration(100).EUt(VA[ULV])
                    .buildAndRegister();
        }

        // Rubber (ULV-EV)
        if (voltageTier <= EV) {
            AssemblerRecipeBuilder builder = ASSEMBLER_RECIPES.recipeBuilder().EUt(VA[ULV]).duration(100)
                    .input(wirePrefix, material)
                    .output(cablePrefix, material)
                    .fluidInputs(Rubber.getFluid(GTValues.L * insulationAmount));
            if (voltageTier == EV) {
                builder.input(foil, PolyvinylChloride, insulationAmount);
            }
            builder.buildAndRegister();
        }

        // Silicone Rubber (all tiers)
        AssemblerRecipeBuilder builder = ASSEMBLER_RECIPES.recipeBuilder().EUt(VA[ULV]).duration(100)
                .input(wirePrefix, material)
                .output(cablePrefix, material);
        addFoils(builder, voltageTier, insulationAmount);
        builder.fluidInputs(SiliconeRubber.getFluid(GTValues.L * insulationAmount / 2))
                .buildAndRegister();

        // Styrene-Butadiene Rubber (all tiers)
        builder = ASSEMBLER_RECIPES.recipeBuilder().EUt(VA[ULV]).duration(100)
                .input(wirePrefix, material)
                .output(cablePrefix, material);
        addFoils(builder, voltageTier, insulationAmount);
        builder.fluidInputs(StyreneButadieneRubber.getFluid(GTValues.L * insulationAmount / 4))
                .buildAndRegister();
    }

    private static void addFoils(AssemblerRecipeBuilder builder, int voltageTier, int insulationAmount) {
        if (voltageTier >= LuV) {
            builder.input(foil, PolyphenyleneSulfide, insulationAmount);
        }
        if (voltageTier >= EV) {
            builder.input(foil, PolyvinylChloride, insulationAmount);
        }
    }

    private static void processCableStripping(OrePrefix cablePrefix, Material material, WireProperties property) {
        if (property.isSuperconductor()) return;
        PACKER_RECIPES.recipeBuilder()
                .input(cablePrefix, material)
                .output(cablePrefix == cableGt32 ? wireGt32 : wireGt64, material)
                .output(plate, Rubber, getInsulationAmount(cablePrefix))
                .duration(100).EUt(VA[ULV])
                .buildAndRegister();
    }
}
