package io.github.amardeeplakshkar.graveclient.mixin.client.access;

//? if > 1.8.9 {
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PackSelectionScreen.class)
public interface PackSelectionScreenAccessor {
    @Accessor("model")
    PackSelectionModel graveclient$model();

    @Accessor("packDir")
    Path graveclient$packDir();

    @Accessor("ticksToReload")
    long graveclient$ticksToReload();

    @Accessor("ticksToReload")
    void graveclient$setTicksToReload(long ticks);

    @Invoker("closeWatcher")
    void graveclient$closeWatcher();

    @Invoker("copyPacks")
    static void graveclient$copyPacks(Minecraft minecraft, List<Path> files, Path targetDir) {
        throw new AssertionError();
    }
}
//?}
