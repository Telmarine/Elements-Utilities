package com.tac5studios.elementsutilities.mixin;

import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Mixins into other mods only apply when that mod is installed.
 * A mixin whose class name starts with "Create" needs Create.
 */
public class MixinGate implements IMixinConfigPlugin {

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String simple = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
        if (simple.startsWith("Create")) return createLoaded();
        return true;
    }

    private static boolean createLoaded() {
        LoadingModList list = loadingModList();
        return list != null && list.getModFileById("create") != null;
    }

    /** FML 10 (1.21.9+) reaches the mod list through FMLLoader.getCurrent(); older FML through LoadingModList.get(). */
    @SuppressWarnings("JavaReflectionMemberAccess") // getCurrent only exists on FML 10, so it is looked up by name
    private static LoadingModList loadingModList() {
        try {
            Class<?> loader = Class.forName("net.neoforged.fml.loading.FMLLoader");
            Object current = loader.getMethod("getCurrent").invoke(null);
            return (LoadingModList) loader.getMethod("getLoadingModList").invoke(current);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            // older FML
        }
        try {
            return (LoadingModList) LoadingModList.class.getMethod("get").invoke(null);
        } catch (ReflectiveOperationException | LinkageError e) {
            return null;
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
