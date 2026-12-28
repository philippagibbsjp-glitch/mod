package avfc1982.giveaway;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class GiveawayMod implements ClientModInitializer {
    static final TwitchChat CHAT = new TwitchChat();
    static final Set<String> ENTRIES = new LinkedHashSet<>();
    static String channel = "", keyword = "!join", prize = "", winner = "";
    static boolean open = false;

    @Override
    public void onInitializeClient() {
        KeyMapping key = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.avfc1982_giveaway.open", InputConstants.KEY_G, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) client.setScreen(new GiveawayScreen());
            String[] msg;
            while ((msg = CHAT.messages.poll()) != null) {
                if (open && msg[1].trim().equalsIgnoreCase(keyword.trim())) ENTRIES.add(msg[0]);
            }
        });
    }

    static void draw() {
        if (ENTRIES.isEmpty()) return;
        List<String> list = new ArrayList<>(ENTRIES);
        winner = list.get(new Random().nextInt(list.size()));
        ENTRIES.remove(winner); // so a re-roll picks someone else
        open = false;
    }
}
