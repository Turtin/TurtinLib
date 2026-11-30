package dev.turtin.turtinlib.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.turtin.turtinlib.client.command.CommandHandler;
import dev.turtin.turtinlib.client.command.annotations.Argument;
import dev.turtin.turtinlib.client.command.annotations.Command;
import dev.turtin.turtinlib.client.command.annotations.SubCommand;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;


public class TestCommand implements CommandHandler {
    public static class T implements CommandHandler {
        @Override
        @SubCommand(name="arg")
        public int execute(CommandContext<FabricClientCommandSource> context) {
            context.getSource().sendFeedback(Component.literal("You did the arg"));
            return 1;
        }

        public static class U implements CommandHandler {
            @Override
            @SubCommand(name="bedoop")
            public int execute(CommandContext<FabricClientCommandSource> context) {
                context.getSource().sendFeedback(Component.literal("beep beep"));
                return 1;
            }
        }
    }



    @Override
    @Command(name="testcmd", requireSubcommands = true, args = {@Argument(name = "test", type = StringArgumentType.class)})
    public int execute(CommandContext<FabricClientCommandSource> context) {
        context.getSource().sendFeedback(Component.literal("test message"));
        return 1;
    }
}
