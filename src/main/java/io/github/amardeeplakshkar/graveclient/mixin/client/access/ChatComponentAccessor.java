package io.github.amardeeplakshkar.graveclient.mixin.client.access;

//? if > 1.8.9 {
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.List;

@Mixin(ChatComponent.class)
public interface ChatComponentAccessor {
    @Accessor("allMessages")
    List<?> graveclient$allMessages();

    @Accessor("chatScrollbarPos")
    int graveclient$scroll();
}
//?}
