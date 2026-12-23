package io.github.amardeeplakshkar.graveclient.mixin.client.access;

//? if > 1.8.9 {
import net.minecraft.client.multiplayer.chat.report.AbuseReportSender;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ReportingContext.class)
public interface ReportingContextAccessor {
    @Accessor("environment")
    ReportEnvironment graveclient$getEnvironment();

    @Mutable
    @Accessor("sender")
    void graveclient$setSender(AbuseReportSender sender);
}
//?}
