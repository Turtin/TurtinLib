package dev.turtin.turtinlib.client.command.annotations;

import com.mojang.brigadier.arguments.ArgumentType;

public @interface Argument {
    String name();
    Class<? extends ArgumentType<?>> type();
    boolean required() default false;
}

