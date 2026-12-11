package gtmorewires;

import zone.rong.mixinbooter.ILateMixinLoader;

import java.util.Collections;
import java.util.List;

/**
 * Mixins into mod classes (GTCEu) have to be registered as "late" mixins with MixinBooter.
 * MixinBooter discovers implementations of ILateMixinLoader automatically.
 */
public class GTMoreWiresLateMixinLoader implements ILateMixinLoader {

    @Override
    public List<String> getMixinConfigs() {
        return Collections.singletonList("mixins.gtmorewires.json");
    }
}
