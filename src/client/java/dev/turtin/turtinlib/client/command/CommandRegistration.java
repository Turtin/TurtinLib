package dev.turtin.turtinlib.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.turtin.turtinlib.client.TurtinlibClient;
import dev.turtin.turtinlib.client.command.annotations.Argument;
import dev.turtin.turtinlib.client.command.annotations.Command;
import dev.turtin.turtinlib.client.command.annotations.SubCommand;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.function.Function;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public class CommandRegistration extends TurtinlibClient {
    public static final HashMap<String, Class<?>> commands = new HashMap<>();

    /**
     * {@link SimpleRegistration} has been deprecated in favour of {@link CommandRegistration} as it provides a more
     * comprehensive command system allowing for the use of parameters and subcommands.
     */
    @Deprecated(since = "0.1.1-ALPHA")
    public static class SimpleRegistration {
        private static void registerCommand(String name, Function<CommandContext<FabricClientCommandSource>, Integer> executor) {
            ClientCommandRegistrationCallback.EVENT.register((dispatcher, env) -> dispatcher.register(literal(name)
                    .executes(executor::apply)
            ));
        }


        /**
         * This method bulk registers commands that are provided to it via a class.
         * Any method that is declared in the class that in meant to be a command bust be annotated with {@code @Command}
         * in order to be registered. The method <b>must</b> also return and integer and must accept the parameter
         * {@code CommandContext<FabricClientCommandSource>}. Or in a simpler way, must follow the pattern given by
         * {@link CommandHandler}. However, this method of registering commands does not require you to implement the
         * interface to successfully declare a command
         * @param c Representing the class file where the command methods are declared
         */
        public static void register(Class<?> c) {
            for (Method method : c.getMethods()) {
                if (!method.isAnnotationPresent(Command.class)) {
                    continue;
                }

                if (method.getParameterCount() != 1 || !CommandContext.class.isAssignableFrom(method.getParameterTypes()[0])) {
                    throw new IllegalArgumentException("Command handler must take one CommandContext: " + method);
                }

                String commandName = method.getAnnotation(Command.class).name();

                registerCommand(commandName, context -> invokeMethod(method, context));

            }
        }
    }

    private static Method getExecutor(Class<?> c) {
        for (Method method : c.getMethods()) {
            if ((method.isAnnotationPresent(Command.class) || method.isAnnotationPresent(SubCommand.class)) && method.getName().equals("execute")) {
                return method;
            }
        }

        return null; // If no method matching the requirements is found
    }

    private static int invokeMethod(Method method, CommandContext<FabricClientCommandSource> context) {
        try {
            Class<?> c = method.getDeclaringClass();
            Object instance = c.getDeclaredConstructor().newInstance();

            return (Integer) method.invoke(instance, context);
        } catch (IllegalAccessException | InvocationTargetException | InstantiationException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    private static void registerCommandModules(Class<?> c, LiteralArgumentBuilder<FabricClientCommandSource> cmdBuilder) {
        for (Class<?> subClass : c.getClasses()) {
            if (!Arrays.asList(subClass.getInterfaces()).contains(CommandHandler.class)) {
                continue;
            }

            Method executor = getExecutor(subClass);
            SubCommand details = executor.getAnnotation(SubCommand.class);

            LiteralArgumentBuilder<FabricClientCommandSource> innerBuilder = literal(details.name());

            if (!details.requireSubcommands()) {
                innerBuilder.executes(context -> invokeMethod(executor, context));
            }

            registerCommandModules(subClass, innerBuilder);
            cmdBuilder.then(innerBuilder);
        }
    }

    private static void addArguments(LiteralArgumentBuilder<FabricClientCommandSource> builder, Argument[] args) {
        try {
            for (Argument arg : args) {
                // THIS DOES NOT WORK, need to go back to the original system with an enum to manually handle this process >:(
                builder.then(argument(arg.name(), arg.type().getDeclaredConstructor().newInstance()));
            }
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * This method is used to register minecraft commands via just a single class.
     * This can be done by first creating a class and then implementing {@link CommandHandler}
     * Once its execute method is overridden, you must manually add the {@link Command} annotation. This is checked
     * using the annotation processor at compile time to catch issues early. To add subcommands you create an inner class
     * within your command class and for this, also implement the {@link CommandHandler} interface. This time annotate the
     * overridden method with {@link SubCommand}. This can then be repeated for more subcommands.
     * <b>All subcommands inside inner classes should have their respective inner class be static</b>
     * @apiNote This method does not automatically run so you must run it yourself on your own classes during the command registration phase.
     * @param c The class that will be read to register the command.
     */
    public static void register(Class<?> c) {
        if (!CommandHandler.class.isAssignableFrom(c)) {
            throw new IllegalArgumentException("Given command class does not implement CommandHandler");
        }

        Method primaryExecutor = getExecutor(c);
        Command cmdDetails = primaryExecutor.getAnnotation(Command.class);
        commands.put(cmdDetails.name(), c);
        LiteralArgumentBuilder<FabricClientCommandSource> cmdBuilder = literal(cmdDetails.name());
        addArguments(cmdBuilder, cmdDetails.args());
        if (!cmdDetails.requireSubcommands()) {
            cmdBuilder.executes(context -> invokeMethod(primaryExecutor, context));
        }

        registerCommandModules(c, cmdBuilder);
        TurtinlibClient.clientDispatcher.register(cmdBuilder);
    }


    /**
     * This method is a fast way of bulk registering command classes without having to repeatedly repeat
     * {@code CommandRegistration.register(Clazz.class)}
     * All the rules to creating these command classes still apply and have not changed.
     * @param c The classes to be registered as commands
     */
    public static void register(Class<?>... c) {
        for (Class<?> clazz : c) {
            register(clazz);
        }
    }

}
