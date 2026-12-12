/*
 *  XPLORE - Discord Webhook Toolkit
 *  Version: 2.2
 *  Language: Java
 *
 *  GitHub Repository:
 *  https://github.com/lejkwejdf/Discord-webhook-tool
 *
 *  Source Code:
 *  https://github.com/lejkwejdf/Discord-webhook-tool/blob/main/XPLORE.java
 *
 *  Description:
 *  A Java-based Discord webhook toolkit featuring
 *  custom messages, image embeds, rich embeds,
 *  configurable delivery, and an animated terminal UI.
 */
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class XPLORE {

    static final String RESET = "\033[0m";
    static final String BOLD  = "\033[1m";
    static final String HIDE  = "\033[?25l";
    static final String SHOW  = "\033[?25h";
    static final String CLEAR = "\033[2J\033[H";

    // Purple palette
    static final String P1 = "\033[38;2;110;0;210m";
    static final String P2 = "\033[38;2;150;30;255m";
    static final String P3 = "\033[38;2;185;70;255m";
    static final String P4 = "\033[38;2;220;130;255m";
    static final String P5 = "\033[38;2;245;185;255m";
    static final String RED   = "\033[38;2;255;55;85m";
    static final String GREEN = "\033[38;2;70;255;130m";
    static final String YELL  = "\033[38;2;255;220;80m";

    static final String[] PALETTE = {P1, P2, P3, P4, P5, P3, P2};

    // Pure ASCII logo - works on every Windows terminal
static final String[] LOGO = {
"__   __ ____  _      ___   ____   _____ ",
    "\\ \\ / /|  _ \\| |    / _ \\ |  _ \\ | ____|",
    " \\ V / | |_) | |   | | | || |_) ||  _|  ",
    " / . \\ |  __/| |___| |_| ||  _ < | |___ ",
    "/_/ \\_\\|_|   |_____|\\___/ |_| \\_\\|_____|"
};

    static final String[] GLITCH = {
        "#", "@", "%", "&", "*", "+", "=", "/", "\\", "|", "X",
        "0", "1", "?", "!", "~", "^", ":", ";", ".", ","
    };

    static int frame = 0;
    static final AtomicBoolean running = new AtomicBoolean(true);
    static boolean useColor = true;

    static String webhookUrl = "";
    static String botName = "XPLORE";
    static String botPfp = "";

    static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(12)).build();

    static String c(String code, String text) {
        return useColor ? code + text + RESET : text;
    }
    static String purple(String t) { return c(P2, t); }
    static String bright(String t) { return c(P4, t); }
    static String deep(String t)   { return c(P1, t); }
    static String light(String t)  { return c(P5, t); }
    static String red(String t)    { return c(RED, t); }
    static String green(String t)  { return c(GREEN, t); }
    static String yell(String t)   { return c(YELL, t); }

    static void enableWindowsVT() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (!os.contains("win")) return;
        try {
            new ProcessBuilder("cmd", "/c", "chcp", "65001")
                    .redirectErrorStream(true).start().waitFor();
            new ProcessBuilder("cmd", "/c",
                    "reg add HKCU\\Console /v VirtualTerminalLevel /t REG_DWORD /d 1 /f")
                    .redirectErrorStream(true).start().waitFor();
        } catch (Exception ignored) {}
    }

    static void renderBanner(boolean animate) {
        int width = 80;
        try {
            String cols = System.getenv("COLUMNS");
            if (cols != null) width = Math.max(60, Integer.parseInt(cols.trim()));
        } catch (Exception ignored) {}

        Random rng = new Random(frame * 17L + System.nanoTime() % 999);
        StringBuilder out = new StringBuilder();
        if (animate) out.append("\033[H");

        // top border
        String border = "=".repeat(48);
        if (animate && rng.nextInt(100) < 22) {
            char[] b = border.toCharArray();
            for (int i = 0; i < 6; i++) {
                b[rng.nextInt(b.length)] = GLITCH[rng.nextInt(GLITCH.length)].charAt(0);
            }
            border = new String(b);
        }
        out.append(center(deep(border), width)).append("\n");

        for (int r = 0; r < LOGO.length; r++) {
            String row = LOGO[r];
            StringBuilder line = new StringBuilder();
            String baseCol = PALETTE[(frame * 2 + r) % PALETTE.length];
            boolean lineCorrupt = animate && rng.nextInt(100) < 10;

            for (int i = 0; i < row.length(); i++) {
                char ch = row.charAt(i);
                if (ch == ' ') {
                    line.append(' ');
                    continue;
                }
                if (lineCorrupt || (animate && rng.nextInt(100) < 14)) {
                    line.append(PALETTE[rng.nextInt(PALETTE.length)]);
                    line.append(GLITCH[rng.nextInt(GLITCH.length)]);
                } else if (animate && rng.nextInt(100) < 9) {
                    line.append(PALETTE[rng.nextInt(PALETTE.length)]).append(ch);
                } else {
                    line.append(baseCol).append(ch);
                }
            }
            line.append(RESET);
            out.append(center(line.toString(), width)).append("\n");
        }

        out.append(center(deep(border), width)).append("\n");

        // flashing / glitching status
        String status;
        int mode = (frame / 3) % 6;
        switch (mode) {
            case 0 -> status = bright(">>  X P L O R E  <<  [ SYSTEM ONLINE ]");
            case 1 -> status = light(">>  X P L O R E  <<  [ SYSTEM ONLINE ]");
            case 2 -> status = purple(">>  X#L O R E  <<  [ SYST@M ONL!NE ]");
            case 3 -> status = bright(">>  XPLORE  <<  [// SYSTEM ONLINE //]");
            case 4 -> status = light(">>  X P L 0 R E  <<  [ SYSTEM 0NLINE ]");
            default -> status = purple(">>  X P L O R E  <<  [ SYSTEM ONLINE ]");
        }
        out.append(center(status, width)).append("\n");

        // extra glitch sparks
        if (animate && rng.nextInt(100) < 35) {
            String spark = PALETTE[rng.nextInt(PALETTE.length)]
                    + GLITCH[rng.nextInt(GLITCH.length)] + " "
                    + GLITCH[rng.nextInt(GLITCH.length)] + " "
                    + GLITCH[rng.nextInt(GLITCH.length)] + RESET;
            out.append(center(spark, width)).append("\n");
        }

        System.out.print(out);
        System.out.flush();
        frame++;
    }

    static String center(String text, int width) {
        String clean = text.replaceAll("\033\\[[0-9;]*m", "");
        int pad = Math.max(0, (width - clean.length()) / 2);
        return " ".repeat(pad) + text;
    }

    static void playIntro(int ms) {
        if (!useColor) {
            System.out.println("\n   XPLORE - Discord Webhook Tool\n");
            return;
        }
        System.out.print(HIDE + CLEAR);
        long start = System.currentTimeMillis();
        try {
            while (System.currentTimeMillis() - start < ms && running.get()) {
                renderBanner(true);
                Thread.sleep(34);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            System.out.print(SHOW);
        }
        System.out.print(CLEAR);
        renderBanner(false);
        System.out.println();
    }

    static String prompt(String label) {
        System.out.print(purple(BOLD + label) + light(" "));
        System.out.flush();
        try { return new Scanner(System.in).nextLine().trim(); }
        catch (Exception e) { return ""; }
    }

    static String promptDefault(String label, String def) {
        System.out.print(purple(BOLD + label) + light(" [" + def + "]: "));
        System.out.flush();
        try {
            String in = new Scanner(System.in).nextLine().trim();
            return in.isEmpty() ? def : in;
        } catch (Exception e) { return def; }
    }

    static boolean promptYesNo(String label) {
        while (true) {
            String a = prompt(label + " (y/n):").toLowerCase(Locale.ROOT);
            if (a.equals("y") || a.equals("yes")) return true;
            if (a.equals("n") || a.equals("no")) return false;
            System.out.println(red("  Please enter y or n"));
        }
    }

    static int promptInt(String label, int def) {
        while (true) {
            try { return Integer.parseInt(promptDefault(label, String.valueOf(def))); }
            catch (Exception e) { System.out.println(red("  Invalid number")); }
        }
    }

    static long promptLong(String label, long def) {
        while (true) {
            try { return Long.parseLong(promptDefault(label, String.valueOf(def))); }
            catch (Exception e) { System.out.println(red("  Invalid number")); }
        }
    }

    static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    static boolean sendWebhook(String json) {
        if (webhookUrl == null || webhookUrl.isBlank()) {
            System.out.println(red("  Error: Webhook URL is not set"));
            return false;
        }
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(webhookUrl))
                    .header("Content-Type", "application/json")
                    .header("User-Agent", "XPLORE/2.2")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .timeout(Duration.ofSeconds(18))
                    .build();

            HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
            int code = res.statusCode();
            if (code >= 200 && code < 300) return true;

            String body = res.body() == null ? "" : res.body();
            if (code == 404) System.out.println(red("  Error 404: Webhook not found"));
            else if (code == 401 || code == 403) System.out.println(red("  Error " + code + ": Unauthorized"));
            else if (code == 429) System.out.println(yell("  Rate limited (429). Slow down."));
            else System.out.println(red("  Discord HTTP " + code + ": " + body));
            return false;
        } catch (java.net.http.HttpTimeoutException e) {
            System.out.println(red("  Error: Request timed out"));
            return false;
        } catch (java.net.ConnectException e) {
            System.out.println(red("  Error: Cannot connect to Discord"));
            return false;
        } catch (IllegalArgumentException e) {
            System.out.println(red("  Error: Invalid webhook URL"));
            return false;
        } catch (Exception e) {
            System.out.println(red("  Error: " + e.getClass().getSimpleName() + " - " + e.getMessage()));
            return false;
        }
    }

    static String buildJson(String content, String embeds) {
        StringBuilder sb = new StringBuilder("{");
        if (botName != null && !botName.isEmpty())
            sb.append("\"username\":\"").append(escapeJson(botName)).append("\",");
        if (botPfp != null && !botPfp.isEmpty())
            sb.append("\"avatar_url\":\"").append(escapeJson(botPfp)).append("\",");
        if (content != null && !content.isEmpty())
            sb.append("\"content\":\"").append(escapeJson(content)).append("\",");
        if (embeds != null && !embeds.isEmpty())
            sb.append("\"embeds\":[").append(embeds).append("],");
        if (sb.length() > 1 && sb.charAt(sb.length() - 1) == ',')
            sb.setLength(sb.length() - 1);
        sb.append("}");
        return sb.toString();
    }

    static void send(String json, int count, long delay) {
        if (count < 1) count = 1;
        if (delay < 0) delay = 0;
        System.out.println(light("  Sending " + count + " time(s)..."));
        int ok = 0;
        for (int i = 0; i < count; i++) {
            if (sendWebhook(json)) {
                ok++;
                System.out.println(green("  [OK] " + (i + 1) + "/" + count));
            } else {
                System.out.println(red("  [FAIL] " + (i + 1) + "/" + count));
            }
            if (i < count - 1 && delay > 0) {
                try { Thread.sleep(delay); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); break; }
            }
        }
        System.out.println(purple("  Done -> " + ok + "/" + count + " successful"));
    }

    static void configure() {
        System.out.println();
        System.out.println(deep("=============================================="));
        System.out.println(purple("               " + BOLD + "CONFIGURATION" + RESET));
        System.out.println(deep("=============================================="));
        System.out.println();

        while (true) {
            webhookUrl = prompt("Webhook URL:");
            if (webhookUrl == null) webhookUrl = "";
            webhookUrl = webhookUrl.trim();
            if (!webhookUrl.isEmpty() &&
                    (webhookUrl.startsWith("https://discord.com/api/webhooks/") ||
                     webhookUrl.startsWith("https://discordapp.com/api/webhooks/"))) {
                break;
            }
            System.out.println(red("  Invalid webhook URL"));
        }

        botName = promptDefault("Bot name", (botName == null || botName.isEmpty()) ? "XPLORE" : botName);
        botPfp  = promptDefault("Bot avatar URL", botPfp == null ? "" : botPfp);
        System.out.println(green("\n  Configuration saved.\n"));
    }

    static void menuMessage() {
        System.out.println(purple("\n-- Message --"));
        String msg = prompt("Message:");
        if (msg == null || msg.isEmpty()) {
            System.out.println(yell("  Empty message, cancelled."));
            return;
        }
        int count = promptInt("Count", 1);
        long delay = promptLong("Delay (ms)", 1000);
        send(buildJson(msg, null), count, delay);
    }

    static void menuImage() {
        System.out.println(purple("\n-- Image --"));
        String url = prompt("Image URL:");
        if (url == null || url.isEmpty()) {
            System.out.println(yell("  Empty URL, cancelled."));
            return;
        }
        int count = promptInt("Count", 1);
        long delay = promptLong("Delay (ms)", 1000);
        String embed = "{\"image\":{\"url\":\"" + escapeJson(url) + "\"}}";
        send(buildJson(null, embed), count, delay);
    }

    static void menuEmbed() {
        System.out.println(purple("\n-- Embed --"));
        String title = prompt("Title:");
        String desc  = prompt("Description:");

        List<String> fields = new ArrayList<>();
        if (promptYesNo("Add fields?")) {
            int n = Math.min(promptInt("How many fields", 1), 25);
            for (int i = 0; i < n; i++) {
                System.out.println(light("  Field " + (i + 1)));
                String name  = prompt("    Name:");
                String value = prompt("    Value:");
                boolean inline = promptYesNo("    Inline?");
                fields.add("{\"name\":\"" + escapeJson(name) +
                           "\",\"value\":\"" + escapeJson(value) +
                           "\",\"inline\":" + inline + "}");
            }
        }

        String thumb = promptYesNo("Add thumbnail?") ? prompt("Thumbnail URL:") : "";
        String img   = promptYesNo("Add image?") ? prompt("Image URL:") : "";
        boolean ts   = promptYesNo("Include timestamp?");
        String colorHex = promptDefault("Color hex", "aa23ff");
        int colorInt = 0xaa23ff;
        try {
            colorInt = Integer.parseInt(colorHex.replace("#", "").trim(), 16);
        } catch (Exception e) {
            System.out.println(yell("  Invalid color, using default purple."));
        }

        int count = promptInt("Count", 1);
        long delay = promptLong("Delay (ms)", 1000);

        StringBuilder emb = new StringBuilder("{");
        if (title != null && !title.isEmpty())
            emb.append("\"title\":\"").append(escapeJson(title)).append("\",");
        if (desc != null && !desc.isEmpty())
            emb.append("\"description\":\"").append(escapeJson(desc)).append("\",");
        emb.append("\"color\":").append(colorInt).append(",");
        if (ts) emb.append("\"timestamp\":\"").append(java.time.Instant.now()).append("\",");
        if (thumb != null && !thumb.isEmpty())
            emb.append("\"thumbnail\":{\"url\":\"").append(escapeJson(thumb)).append("\"},");
        if (img != null && !img.isEmpty())
            emb.append("\"image\":{\"url\":\"").append(escapeJson(img)).append("\"},");
        if (!fields.isEmpty())
            emb.append("\"fields\":[").append(String.join(",", fields)).append("],");
        if (emb.charAt(emb.length() - 1) == ',') emb.setLength(emb.length() - 1);
        emb.append("}");

        send(buildJson(null, emb.toString()), count, delay);
    }

    static void menuLink() {
        System.out.println(purple("\n-- Link --"));
        String link = prompt("Link:");
        if (link == null || link.isEmpty()) {
            System.out.println(yell("  Empty link, cancelled."));
            return;
        }
        int count = promptInt("Count", 1);
        long delay = promptLong("Delay (ms)", 1000);
        send(buildJson(link, null), count, delay);
    }

    static void showMenu() {
        System.out.println();
        System.out.println(deep("=============================================="));
        System.out.println(purple("                  " + BOLD + "M E N U" + RESET));
        System.out.println(deep("=============================================="));
        System.out.println(purple("  " + bright("1.") + " Message"));
        System.out.println(purple("  " + bright("2.") + " Image"));
        System.out.println(purple("  " + bright("3.") + " Embed"));
        System.out.println(purple("  " + bright("4.") + " Settings"));
        System.out.println(purple("  " + bright("5.") + " Link"));
        System.out.println(purple("  " + bright("6.") + " Exit"));
        System.out.println(deep("=============================================="));
        System.out.println();
    }

    public static void main(String[] args) {
        try {
            System.setProperty("file.encoding", "UTF-8");
            System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));
        } catch (Exception ignored) {}

        enableWindowsVT();

        for (String a : args) {
            if (a.equalsIgnoreCase("--no-color") || a.equalsIgnoreCase("-n")) {
                useColor = false;
            }
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            running.set(false);
            System.out.print(RESET + SHOW);
            System.out.flush();
        }));

        try {
            playIntro(3200);
            configure();

            Scanner sc = new Scanner(System.in);
            while (true) {
                showMenu();
                String choice = prompt("Select (1-6):");

                switch (choice) {
                    case "1" -> menuMessage();
                    case "2" -> menuImage();
                    case "3" -> menuEmbed();
                    case "4" -> configure();
                    case "5" -> menuLink();
                    case "6" -> {
                        System.out.print(purple("Exit? (E to exit / C to continue): "));
                        if (sc.nextLine().trim().equalsIgnoreCase("E")) {
                            System.out.println(bright("\n  Shutting down XPLORE... Goodbye.\n"));
                            return;
                        }
                    }
                    default -> System.out.println(red("  Invalid option"));
                }
                System.out.print(deep("\nPress Enter to return to menu..."));
                sc.nextLine();
            }
        } catch (Exception e) {
            System.out.println(red("Fatal error: " + e.getMessage()));
            e.printStackTrace();
        } finally {
            System.out.print(RESET + SHOW);
        }
    }
}




