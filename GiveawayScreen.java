package avfc1982.giveaway;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import static avfc1982.giveaway.GiveawayMod.*;

public class GiveawayScreen extends Screen {
    private StringWidget status, info, result;

    GiveawayScreen() { super(Component.literal("AVFC1982 Giveaway")); }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        label(x, 10, "AVFC1982 Giveaway");
        label(x, 24, "Twitch username");
        EditBox channelBox = box(x, 34, channel);
        channelBox.setResponder(s -> channel = s);
        label(x, 58, "Entry word");
        EditBox wordBox = box(x, 68, keyword);
        wordBox.setResponder(s -> keyword = s);
        label(x, 92, "Prize");
        EditBox prizeBox = box(x, 102, prize);
        prizeBox.setResponder(s -> prize = s);

        button(x, 128, 98, "Connect", () -> CHAT.connect(channel));
        button(x + 102, 128, 98, "Disconnect", CHAT::disconnect);
        button(x, 150, 98, "Start / Stop", () -> open = !open && !keyword.isBlank());
        button(x + 102, 150, 98, "Draw winner", GiveawayMod::draw);
        button(x, 172, 200, "Clear entries", () -> { ENTRIES.clear(); winner = ""; });

        status = label(x, 198, "");
        info = label(x, 210, "");
        result = label(x, 222, "");
        tick();
    }

    @Override
    public void tick() {
        status.setMessage(Component.literal(CHAT.status));
        info.setMessage(Component.literal((open ? "OPEN" : "CLOSED") + " - entries: " + ENTRIES.size()));
        result.setMessage(Component.literal(winner.isEmpty() ? "" : "Winner: " + winner + (prize.isBlank() ? "" : " wins " + prize)));
    }

    private StringWidget label(int x, int y, String text) {
        return addRenderableWidget(new StringWidget(x, y, 200, 10, Component.literal(text), font));
    }

    private EditBox box(int x, int y, String value) {
        EditBox box = new EditBox(font, x, y, 200, 20, Component.empty());
        box.setMaxLength(64);
        box.setValue(value);
        return addRenderableWidget(box);
    }

    private void button(int x, int y, int w, String text, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, w, 20).build());
    }
}
