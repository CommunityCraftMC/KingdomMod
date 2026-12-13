package dev.stephan.kingdommod.Handlers;

import com.mojang.brigadier.arguments.StringArgumentType;

import dev.stephan.kingdommod.waypoint.FollowManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;

import java.util.Collections;
import java.util.List;

public class CommandHandler {

    public void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {

            dispatcher.register(ClientCommands.literal("follow")
                            .then(ClientCommands.argument("player", StringArgumentType.word())
                                    .suggests((context, builder) -> {
                                        Minecraft client = Minecraft.getInstance();
                                        if (client.getConnection() != null) {
                                            List<String> playerNames = client.getConnection()
                                                    .getOnlinePlayers()
                                                    .stream()
                                                    .map(entry -> entry.getProfile().name())
                                                    .toList();
                                            return SharedSuggestionProvider.suggest(playerNames, builder);
                                        }
                                        return SharedSuggestionProvider.suggest(Collections.emptyList(), builder);
                                    })
                                    .executes(context -> {
                                        String ign = StringArgumentType.getString(context, "player");
                                        FollowManager.followPlayer(ign);
                                        return 1;
                                    })
                            )
            );


            dispatcher.register(ClientCommands.literal("unfollow")
                            .then(ClientCommands.argument("ign", StringArgumentType.string())
                                    .suggests((context, builder) -> {
                                        FollowManager.getFollowers().forEach(builder::suggest);
                                        return builder.buildFuture();
                                    })
                                    .executes(context -> {
                                        String ign = StringArgumentType.getString(context, "ign");
                                        FollowManager.unfollowPlayer(ign);
                                        return 1;
                                    })
                            )
            );

            dispatcher.register(ClientCommands.literal("unfollowall")
                    .executes(context -> {
                        FollowManager.unfollowAllPlayers();
                        return 1;
                    }));
        });
    }
}
