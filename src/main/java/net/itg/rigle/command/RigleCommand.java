package net.itg.rigle.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.itg.rigle.api.RigleApi;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.api.animation.RigleAnimationState;
import net.itg.rigle.api.animation.RiglePlayRequest;
import net.itg.rigle.api.animation.RiglePlaySettings;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.IdentifierArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class RigleCommand {
    private RigleCommand() {
    }

    public static void register(
        CommandDispatcher<ServerCommandSource> dispatcher,
        CommandRegistryAccess registryAccess,
        net.minecraft.server.command.CommandManager.RegistrationEnvironment environment
    ) {
        dispatcher.register(CommandManager.literal("rigle")
            .requires(source -> source.hasPermissionLevel(2))
            .then(CommandManager.literal("list")
                .executes(context -> listAnimations(context.getSource())))
            .then(CommandManager.literal("state")
                .executes(context -> showOwnState(context.getSource()))
                .then(CommandManager.argument("target", EntityArgumentType.player())
                    .executes(context -> showState(context.getSource(), EntityArgumentType.getPlayer(context, "target")))))
            .then(CommandManager.literal("play")
                .then(CommandManager.argument("animation", IdentifierArgumentType.identifier())
                    .suggests((context, builder) -> suggestAnimations(builder))
                    .executes(context -> playSelf(context, RigleAnimationCategory.BOTH))
                    .then(CommandManager.argument("category", StringArgumentType.word())
                        .suggests((context, builder) -> suggestCategories(builder))
                        .executes(context -> playSelf(context, parseCategory(StringArgumentType.getString(context, "category"))))))
                .then(CommandManager.literal("targets")
                    .then(CommandManager.argument("targets", EntityArgumentType.players())
                        .then(CommandManager.argument("animation", IdentifierArgumentType.identifier())
                            .suggests((context, builder) -> suggestAnimations(builder))
                            .executes(context -> play(context, RigleAnimationCategory.BOTH))
                            .then(CommandManager.argument("category", StringArgumentType.word())
                                .suggests((context, builder) -> suggestCategories(builder))
                                .executes(context -> play(context, parseCategory(StringArgumentType.getString(context, "category")))))))))
            .then(CommandManager.literal("stop")
                .executes(context -> stopOwn(context, RigleAnimationCategory.BOTH))
                .then(CommandManager.literal("category")
                    .then(CommandManager.argument("category", StringArgumentType.word())
                        .suggests((context, builder) -> suggestCategories(builder))
                        .executes(context -> stopOwn(context, parseCategory(StringArgumentType.getString(context, "category"))))))
                .then(CommandManager.literal("animation")
                    .then(CommandManager.argument("animation", IdentifierArgumentType.identifier())
                        .suggests((context, builder) -> suggestAnimations(builder))
                        .executes(context -> stopOwnAnimation(context, RigleAnimationCategory.BOTH))
                        .then(CommandManager.argument("category", StringArgumentType.word())
                            .suggests((context, builder) -> suggestCategories(builder))
                            .executes(context -> stopOwnAnimation(context, parseCategory(StringArgumentType.getString(context, "category")))))))
                .then(CommandManager.literal("targets")
                    .then(CommandManager.argument("targets", EntityArgumentType.players())
                        .executes(context -> stopAll(context, RigleAnimationCategory.BOTH))
                        .then(CommandManager.literal("category")
                            .then(CommandManager.argument("category", StringArgumentType.word())
                                .suggests((context, builder) -> suggestCategories(builder))
                                .executes(context -> stopAll(context, parseCategory(StringArgumentType.getString(context, "category"))))))
                        .then(CommandManager.literal("animation")
                            .then(CommandManager.argument("animation", IdentifierArgumentType.identifier())
                                .suggests((context, builder) -> suggestAnimations(builder))
                                .executes(context -> stopAnimation(context, RigleAnimationCategory.BOTH))
                                .then(CommandManager.argument("category", StringArgumentType.word())
                                    .suggests((context, builder) -> suggestCategories(builder))
                                    .executes(context -> stopAnimation(context, parseCategory(StringArgumentType.getString(context, "category")))))))))));
    }

    private static int listAnimations(ServerCommandSource source) {
        source.sendFeedback(() -> Text.literal("Rigle animations: " + RigleApi.animationIds()), false);
        return RigleApi.animationIds().size();
    }

    private static int showState(ServerCommandSource source, ServerPlayerEntity player) {
        Collection<RigleAnimationState> states = RigleApi.snapshot(player);

        if (states.isEmpty()) {
            source.sendFeedback(() -> Text.literal(player.getName().getString() + " has no active Rigle animations."), false);
            return 0;
        }

        String summary = states.stream()
            .map(state -> state.animationId() + " [" + state.category().name().toLowerCase(Locale.ROOT) + "] " + Math.round(state.progress() * 100.0F) + "%")
            .reduce((left, right) -> left + ", " + right)
            .orElse("none");
        source.sendFeedback(() -> Text.literal(player.getName().getString() + ": " + summary), false);
        return states.size();
    }

    private static int showOwnState(ServerCommandSource source) throws CommandSyntaxException {
        return showState(source, source.getPlayerOrThrow());
    }

    private static int playSelf(CommandContext<ServerCommandSource> context, RigleAnimationCategory category) throws CommandSyntaxException {
        return play(context, category, java.util.List.of(context.getSource().getPlayerOrThrow()));
    }

    private static int play(CommandContext<ServerCommandSource> context, RigleAnimationCategory category) throws CommandSyntaxException {
        Collection<ServerPlayerEntity> players = EntityArgumentType.getPlayers(context, "targets");
        return play(context, category, players);
    }

    private static int play(CommandContext<ServerCommandSource> context, RigleAnimationCategory category, Collection<ServerPlayerEntity> players) {
        Identifier animationId = IdentifierArgumentType.getIdentifier(context, "animation");
        RiglePlaySettings settings = RiglePlaySettings.builder(category)
            .priority(5)
            .blendInSeconds(0.12F)
            .blendOutSeconds(0.12F)
            .queueIfBlocked(true)
            .build();

        int played = 0;

        for (ServerPlayerEntity player : players) {
            if (RigleApi.play(player, new RiglePlayRequest(animationId, settings))) {
                played++;
            }
        }

        int result = played;
        context.getSource().sendFeedback(() -> Text.literal("Started " + animationId + " on " + result + " player(s)."), true);
        return played;
    }

    private static int stopOwn(CommandContext<ServerCommandSource> context, RigleAnimationCategory category) throws CommandSyntaxException {
        return stopAll(context, category, java.util.List.of(context.getSource().getPlayerOrThrow()));
    }

    private static int stopAll(CommandContext<ServerCommandSource> context, RigleAnimationCategory category) throws CommandSyntaxException {
        Collection<ServerPlayerEntity> players = EntityArgumentType.getPlayers(context, "targets");
        return stopAll(context, category, players);
    }

    private static int stopAll(CommandContext<ServerCommandSource> context, RigleAnimationCategory category, Collection<ServerPlayerEntity> players) {

        for (ServerPlayerEntity player : players) {
            RigleApi.stop(player, category);
        }

        int count = players.size();
        context.getSource().sendFeedback(() -> Text.literal("Stopped Rigle animations for " + count + " player(s)."), true);
        return count;
    }

    private static int stopOwnAnimation(CommandContext<ServerCommandSource> context, RigleAnimationCategory category) throws CommandSyntaxException {
        return stopAnimation(context, category, java.util.List.of(context.getSource().getPlayerOrThrow()));
    }

    private static int stopAnimation(CommandContext<ServerCommandSource> context, RigleAnimationCategory category) throws CommandSyntaxException {
        Collection<ServerPlayerEntity> players = EntityArgumentType.getPlayers(context, "targets");
        return stopAnimation(context, category, players);
    }

    private static int stopAnimation(CommandContext<ServerCommandSource> context, RigleAnimationCategory category, Collection<ServerPlayerEntity> players) {
        Identifier animationId = IdentifierArgumentType.getIdentifier(context, "animation");

        for (ServerPlayerEntity player : players) {
            RigleApi.stop(player, animationId, category);
        }

        int count = players.size();
        context.getSource().sendFeedback(() -> Text.literal("Stopped " + animationId + " for " + count + " player(s)."), true);
        return count;
    }

    private static RigleAnimationCategory parseCategory(String value) {
        return RigleAnimationCategory.fromString(value, RigleAnimationCategory.BOTH);
    }

    private static CompletableFuture<Suggestions> suggestAnimations(SuggestionsBuilder builder) {
        return CommandSource.suggestMatching(RigleApi.animationIds().stream().map(Identifier::toString), builder);
    }

    private static CompletableFuture<Suggestions> suggestCategories(SuggestionsBuilder builder) {
        return CommandSource.suggestMatching(Stream.of("third_person", "first_person", "both"), builder);
    }
}
