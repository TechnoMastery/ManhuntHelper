package net.minheur.manhunt_helper.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.network.message.MessageType;
import net.minecraft.network.message.SignedMessage;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.command.TeamMsgCommand;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minheur.manhunt_helper.AllowedHostManager;
import net.minheur.manhunt_helper.GameDataManager;
import net.minheur.manhunt_helper.ManhuntHelper;
import net.minheur.manhunt_helper.MixinMsgGuard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Deque;
import java.util.List;
import java.util.UUID;

@Mixin(TeamMsgCommand.class)
public class TeamMsgMixin {

    @Inject(
            method = "execute(Lnet/minecraft/server/command/ServerCommandSource;Lnet/minecraft/entity/Entity;Lnet/minecraft/scoreboard/Team;Ljava/util/List;Lnet/minecraft/network/message/SignedMessage;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void onExecute(
            ServerCommandSource source,
            Entity entity,
            Team team,
            List<ServerPlayerEntity> recipients,
            SignedMessage message,
            CallbackInfo ci
    ) {
        // check stage
        GameDataManager.Phase phase = GameDataManager.data.phase;
        if (phase == GameDataManager.Phase.WAITING
                || phase == GameDataManager.Phase.CONFIG
                || phase == GameDataManager.Phase.FINISHED
        ) {
            source.sendError(Text.literal("You cannot team chat when the game is not prepared"));
            ci.cancel();
            return;
        }
        if (!(entity instanceof ServerPlayerEntity player)) {
            ci.cancel();
            return;
        }

        // boxed check
        Deque<UUID> stack = MixinMsgGuard.SKIP_PLAYERS.get();
        if (!stack.isEmpty() && stack.peek().equals(player.getUuid())) return;

        if (!(ManhuntHelper.isAdmin(player) || AllowedHostManager.isHost(player.getUuid()))) // player not host nor admin
            if (GameDataManager.data.teamChatMode == GameDataManager.TeamChatMode.FORBIDDEN) { // and cannot team chat
                source.sendError(Text.literal("Team chat is FORBIDDEN for this game."));
                ci.cancel();
            }

        if (GameDataManager.data.teamChatMode == GameDataManager.TeamChatMode.ALLOWED) // team chat is allowed but not forced
            if (GameDataManager.data.teamChatEnabledPlayers.contains(player.getUuid())) { // and player enabled auto-team chat
                ci.cancel(); // don't team chat
                // send as regular chat message
                MinecraftServer server = player.getEntityWorld().getServer();
                if (server == null) return;
                // box with guard
                stack = MixinMsgGuard.SKIP_PLAYERS.get(); // reload stack
                stack.push(player.getUuid());
                try {
                    server.getPlayerManager().broadcast(message, player, MessageType.params(MessageType.CHAT, player));
                } finally {
                    stack.pop();
                    if (stack.isEmpty()) stack.remove();
                }
            }
    }

}
