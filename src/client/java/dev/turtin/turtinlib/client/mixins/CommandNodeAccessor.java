package dev.turtin.turtinlib.client.mixins;

import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(CommandNode.class)
public interface CommandNodeAccessor<S> {
    @Accessor("children")
    Map<String, CommandNode<S>> turtinlib$getChildren();

    @Accessor("literals")
    Map<String, LiteralCommandNode<S>> turtinlib$getLiterals() ;

    @Accessor("arguments")
    Map<String, ArgumentCommandNode<S, ?>> turtinlib$getArguments();
}
