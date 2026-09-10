package numenology.recipe;

import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.profiler.Profiler;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class MagneticMixerReloadListener implements IdentifiableResourceReloadListener {

    @Override
    public Identifier getFabricId() {
        return new Identifier("numenology", "magnetic_mixer_recipes");
    }

    @Override
    public CompletableFuture<Void> reload(Synchronizer synchronizer,
                                          ResourceManager manager,
                                          Profiler prepareProfiler,
                                          Profiler applyProfiler,
                                          Executor prepareExecutor,
                                          Executor applyExecutor) {
        return CompletableFuture
                .runAsync(() -> {}, prepareExecutor)
                .thenCompose(synchronizer::whenPrepared)
                .thenRunAsync(() -> {
                    MagneticMixerRecipeManager.load(manager);
                }, applyExecutor);
    }
}