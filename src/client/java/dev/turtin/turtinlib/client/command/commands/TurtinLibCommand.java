package dev.turtin.turtinlib.client.command.commands;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.RootCommandNode;
import dev.turtin.turtinlib.client.TurtinlibClient;
import dev.turtin.turtinlib.client.command.CommandHandler;
import dev.turtin.turtinlib.client.command.CommandRegistration;
import dev.turtin.turtinlib.client.command.annotations.Command;
import dev.turtin.turtinlib.client.command.annotations.SubCommand;
import dev.turtin.turtinlib.client.mixins.CommandNodeAccessor;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import org.apache.logging.log4j.core.tools.picocli.CommandLine;

public class TurtinLibCommand extends TurtinlibClient implements CommandHandler {
    public static class Reload implements CommandHandler {
        public static class ReloadCommand implements CommandHandler {
            private void deleteCommand(String name) {
                RootCommandNode<FabricClientCommandSource> root = clientDispatcher.getRoot();
                if (root.getChild(name) == null) return;

                CommandNodeAccessor<FabricClientCommandSource> accessor = (CommandNodeAccessor<FabricClientCommandSource>) root;

                accessor.turtinlib$getChildren().remove(name);
                accessor.turtinlib$getLiterals().remove(name);
                accessor.turtinlib$getArguments().remove(name);
            }

            @Override
            @SubCommand(name = "commands")
            public int execute(CommandContext<FabricClientCommandSource> context) {
                FabricClientCommandSource source = context.getSource();
                source.sendFeedback(Component.literal("WARNING: Reloading commands may be unstable, it is possible some issue may occur after the reload").withColor(TextColor.YELLOW));

                for (String cmd : CommandRegistration.commands.keySet()) {
                    deleteCommand(cmd);
                }

                for (Class<?> c : CommandRegistration.commands.values()) {
                    CommandRegistration.register(c);
                }

                source.sendFeedback(Component.literal("Done!").withColor(TextColor.GREEN));
                return 1;
            }
        }

        @Override
        @SubCommand(name = "reload", requireSubcommands = true)
        public int execute(CommandContext<FabricClientCommandSource> context) {
            return 0;
        }
    }

    @Override
    @Command(name = "turtinlib", requireSubcommands = true)
    public int execute(CommandContext<FabricClientCommandSource> context) {
        return 1;
    }
}
