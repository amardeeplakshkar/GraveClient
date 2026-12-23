package io.github.amardeeplakshkar.graveclient.mixin.client;

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackupConfirmScreen.class)
public class MixinBackupConfirmScreen {
    @Shadow @Final @Mutable
    private Runnable onCancel;

    @Shadow @Final @Mutable
    protected BackupConfirmScreen.Listener onProceed;

    @Unique
    private boolean graveclient$guarded;

    @Unique
    private boolean graveclient$answered;

    @Inject(method = "<init>*", at = @At("RETURN"))
    private void graveclient$answerOnce(CallbackInfo ci) {
        if (graveclient$guarded) return;
        graveclient$guarded = true;
        Runnable cancel = onCancel;
        BackupConfirmScreen.Listener proceed = onProceed;
        onCancel = () -> {
            if (graveclient$claim()) cancel.run();
        };
        onProceed = (backup, eraseCache) -> {
            if (graveclient$claim()) proceed.proceed(backup, eraseCache);
        };
    }

    @Unique
    private boolean graveclient$claim() {
        if (graveclient$answered) return false;
        graveclient$answered = true;
        return true;
    }
}
//?}
