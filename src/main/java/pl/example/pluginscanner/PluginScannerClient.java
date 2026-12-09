package pl.example.pluginscanner;

import com.mojang.brigadier.tree.CommandNode;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class PluginScannerClient implements ClientModInitializer {

    private static final Set<String> IGNORED = Set.of("minecraft", "bukkit", "spigot", "paper", "purpur");

    private static final Map<String, String> FINGERPRINTS = Map.of(
        "lp", "LuckPerms", "luckperms", "LuckPerms", "we", "WorldEdit",
        "papi", "PlaceholderAPI", "co", "CoreProtect", "mv", "Multiverse",
        "cmi", "CMI", "dynmap", "Dynmap"
    );

    @Override
    public void onInitializeClient() {
        register();
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("serverplugins")
                .executes(ctx -> {
                    ClientPlayNetworkHandler handler = MinecraftClient.getInstance().getNetworkHandler();
                    if (handler == null) return 0;

                    Set<String> prefixed = new TreeSet<>();
                    Set<String> guessed = new TreeSet<>();
                    for (CommandNode<CommandSource> node : handler.getCommandDispatcher().getRoot().getChildren()) {
                        String name = node.getName();
                        int i = name.indexOf(':');
                        if (i > 0) prefixed.add(name.substring(0, i));
                        String guess = FINGERPRINTS.get(name.toLowerCase());
                        if (guess != null) guessed.add(guess);
                    }
                    prefixed.removeAll(IGNORED);
                    prefixed.removeIf(p -> p.startsWith("fabric"));

                    ctx.getSource().sendFeedback(Text.literal(prefixed.isEmpty()
                        ? "Po prefiksach: nie wykryto pluginow."
                        : "Po prefiksach (" + prefixed.size() + "): " + String.join(", ", prefixed)));
                    ctx.getSource().sendFeedback(Text.literal(guessed.isEmpty()
                        ? "Po znanych komendach: nic."
                        : "Prawdopodobnie (po komendach): " + String.join(", ", guessed)));
                    return 1;
                })
                .then(ClientCommandManager.literal("cmds").executes(ctx -> {
                    ClientPlayNetworkHandler handler = MinecraftClient.getInstance().getNetworkHandler();
                    if (handler == null) return 0;

                    Set<String> names = new TreeSet<>();
                    for (CommandNode<CommandSource> node : handler.getCommandDispatcher().getRoot().getChildren()) {
                        names.add(node.getName());
                    }
                    ctx.getSource().sendFeedback(Text.literal("Komend od serwera: " + names.size()));
                    ctx.getSource().sendFeedback(Text.literal(String.join(" ", names.stream().limit(150).toList())));
                    return 1;
                }))));
    }
}
