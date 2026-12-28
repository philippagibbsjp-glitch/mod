package avfc1982.giveaway;

import javax.net.ssl.SSLSocketFactory;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Read-only, anonymous Twitch chat connection. No password or token needed. */
public class TwitchChat {
    private static final Pattern MESSAGE =
            Pattern.compile("^:(\\w+)!\\S+ PRIVMSG #\\w+ :(.*)$");

    final Queue<String[]> messages = new ConcurrentLinkedQueue<>();
    volatile String status = "Not connected";
    private volatile Socket socket;

    void connect(String channel) {
        disconnect();
        String name = channel.trim().toLowerCase().replace("#", "");
        if (!name.matches("\\w{1,25}")) { status = "Enter your Twitch username"; return; }
        status = "Connecting...";
        Thread thread = new Thread(() -> run(name), "twitch-chat");
        thread.setDaemon(true);
        thread.start();
    }

    private void run(String name) {
        Socket mine = null;
        try {
            mine = SSLSocketFactory.getDefault().createSocket("irc.chat.twitch.tv", 6697);
            socket = mine;
            var in = new BufferedReader(new InputStreamReader(mine.getInputStream(), StandardCharsets.UTF_8));
            var out = new PrintWriter(new OutputStreamWriter(mine.getOutputStream(), StandardCharsets.UTF_8));
            send(out, "NICK justinfan" + (10000 + (int) (Math.random() * 80000)));
            send(out, "JOIN #" + name);
            String line;
            while ((line = in.readLine()) != null && socket == mine) {
                if (line.startsWith("PING")) send(out, "PONG :tmi.twitch.tv");
                if (line.contains(" 366 ")) status = "Reading chat: " + name;
                Matcher m = MESSAGE.matcher(line);
                if (m.matches()) messages.add(new String[]{m.group(1), m.group(2)});
            }
            if (socket == mine) status = "Disconnected, press Connect";
        } catch (IOException e) {
            if (socket == mine) status = "Connection failed";
        } finally {
            try { if (mine != null) mine.close(); } catch (IOException ignored) { }
        }
    }

    private static void send(PrintWriter out, String line) {
        out.print(line + "\r\n");
        out.flush();
    }

    void disconnect() {
        Socket old = socket;
        socket = null;
        messages.clear();
        status = "Not connected";
        try { if (old != null) old.close(); } catch (IOException ignored) { }
    }
}
