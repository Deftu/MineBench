package dev.deftu.minebench.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class MineBenchMixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        //? if >=26.4 {
        /*return Arrays.asList("ClientLevelAccessor", "ClientPacketListenerMixin", "MouseHandlerMixin", "OptionsScreenMixin", "ClientCommonPacketListenerImplMixin", "CommandBoxAccessor");
        *///?} else if >=1.21 {
        return Arrays.asList("ClientLevelAccessor", "ClientPacketListenerMixin", "MouseHandlerMixin", "OptionsScreenMixin");
        //?} else {
        /*return Arrays.asList("legacy.WorldRendererAccessor", "legacy.ChunkRenderDispatcherAccessor", "legacy.LocalClientPlayerEntityMixin", "legacy.MinecraftMouseMixin", "legacy.OptionsScreenMixin");
        *///?}
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
