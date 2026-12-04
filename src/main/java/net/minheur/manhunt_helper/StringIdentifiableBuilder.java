package net.minheur.manhunt_helper;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.util.StringIdentifiable;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Supplier;

public final class StringIdentifiableBuilder {

    public static <T extends Enum<T> & StringIdentifiable>
    @NonNull SuggestionProvider<ServerCommandSource> buildSuggestions(Supplier<T[]> values) {
        return ((context, builder) -> {
            Arrays.stream(values.get()).toList().forEach(value -> builder.suggest(value.asString()));
            return builder.buildFuture();
        });
    }

    @NullMarked
    public static <E extends Enum<E> & StringIdentifiable> Optional<E> unbox(Class<E> enumClass, String input) {
        return Arrays.stream(enumClass.getEnumConstants())
                .filter(value -> value.asString().equals(input))
                .findFirst();
    }

}
