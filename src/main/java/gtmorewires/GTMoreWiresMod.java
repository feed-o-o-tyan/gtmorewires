package gtmorewires;

import gtmorewires.common.GTWInsulations;
import gtmorewires.common.GTWOrePrefixes;
import gtmorewires.common.GTWRecipeHandler;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = GTMoreWiresMod.MODID,
     name = GTMoreWiresMod.NAME,
     version = GTMoreWiresMod.VERSION,
     dependencies = "required-after:mixinbooter;required-after:gregtech@[2.8.10-beta,);")
public class GTMoreWiresMod {

    public static final String MODID = "gtmorewires";
    public static final String NAME = "GregTech More Wires";
    public static final String VERSION = "1.0.0";

    public static final Logger LOGGER = LogManager.getLogger(NAME);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        // GTCEu has already created its cable blocks at this point (MetaBlocks.init),
        // so the extra Insulation entries must exist already. Fail loudly if the mixin did not apply.
        GTWInsulations.verify();

        GTWOrePrefixes.init();
        GTWRecipeHandler.register();

        LOGGER.info("Added 32x/64x wires and cables to GregTech CEu");
    }
}
