package dev.turtin.turtinlib.client;

import com.mojang.brigadier.CommandDispatcher;
import dev.turtin.turtinlib.client.command.CommandRegistration;
import dev.turtin.turtinlib.client.command.commands.TurtinLibCommand;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public class TurtinlibClient implements ClientModInitializer {
    protected static CommandDispatcher<FabricClientCommandSource> clientDispatcher;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register(((dispatcher, buildContext) -> {
            clientDispatcher = dispatcher;
            CommandRegistration.register(TurtinLibCommand.class);
        }));


    }
}
