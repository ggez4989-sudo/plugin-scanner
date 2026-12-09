package pl.example.pluginscanner;

import com.mojang.brigadier.tree.CommandNode;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

import java.util.Set;
import java.util.TreeSet;

public class PluginScannerClient implements ClientModInitializer {

    private static final Set<String> IGNORED = Set.of("minecraft", "bukkit", "spigot", "paper", "purpur");

    @Override
    public void onInitializeClient() {
        register();
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("serverplugins").executes(ctx -> {
                ClientPlayNetworkHandler handler = MinecraftClient.getInstance().getNetworkHandler();
                if (handler == null) return 0;

                Set<String> plugins = new TreeSet<>();
                for (CommandNode<CommandSource> node : handler.getCommandDispatcher().getRoot().getChildren()) {
                    String name = node.getName();
                    int i = name.indexOf(':');
                    if (i > 0) plugins.add(name.substring(0, i));
                }
                plugins.removeAll(IGNORED);
plugins.removeIf(p -> p.startsWith("fabric"));
                ctx.getSource().sendFeedback(Text.literal(
                    plugins.isEmpty()
                        ? "Nie wykryto pluginow."
                        : "Pluginy (" + plugins.size() + "): " + String.join(", ", plugins)));
                return 1;
            })));
    }
}
