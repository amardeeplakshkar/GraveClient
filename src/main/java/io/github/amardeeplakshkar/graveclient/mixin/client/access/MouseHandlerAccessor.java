package io.github.amardeeplakshkar.graveclient.mixin.client.access;

//? if > 1.8.9 {
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MouseHandler.class)
public interface MouseHandlerAccessor {
    @Accessor("xpos")
    double graveclient$xpos();

    @Accessor("ypos")
    double graveclient$ypos();

    @Accessor("xpos")
    void graveclient$setXpos(double xpos);

    @Accessor("ypos")
    void graveclient$setYpos(double ypos);
}
//?}
