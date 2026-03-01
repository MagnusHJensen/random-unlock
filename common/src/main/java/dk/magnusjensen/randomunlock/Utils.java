package dk.magnusjensen.randomunlock;

import net.minecraft.resources.ResourceLocation;

public class Utils {
    public static ResourceLocation modLoc(String path) {
        return ResourceLocation .fromNamespaceAndPath(Constants.MOD_ID, path);
    }
}
