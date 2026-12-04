package net.minheur.manhunt_helper;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.StringIdentifiable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Supplier;

@NullMarked
public final class StringIdentifiableBuilder {

    public static <T extends Enum<T> & StringIdentifiable>
    SuggestionProvider<ServerCommandSource> buildSuggestions(Supplier<T[]> values) {
        return ((context, builder) -> {
            Arrays.stream(values.get()).toList().forEach(value -> builder.suggest(value.asString()));
            return builder.buildFuture();
        });
    }

    public static <E extends Enum<E> & StringIdentifiable> Optional<E> unbox(Class<E> enumClass, String input) {
        return Arrays.stream(enumClass.getEnumConstants())
                .filter(value -> value.asString().equals(input))
                .findFirst();
    }

    public static <E extends Enum<E> & StringIdentifiable> @Nullable E
    getFromIdentifiable(Class<E> enumClass, CommandContext<ServerCommandSource> context, String argument) {
        String input = StringArgumentType.getString(context, argument);
        return unbox(enumClass, input).orElse(null);
    }

    public static <E extends Enum<E> & StringIdentifiable> @Nullable E
    getFromIdentifiableNotify(Class<E> enumClass, CommandContext<ServerCommandSource> context, String argument) {
        E value = getFromIdentifiable(enumClass, context, argument);
        if (value == null) context.getSource().sendError(Text.literal("Malformed arguments."));
        return value;
    }

}
