package dev.eliux.monumentaitemdictionary.util;

import dev.eliux.monumentaitemdictionary.gui.card.DictionaryCard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.List;

public class CardFormatter {

    private static MutableText text;
    private static List<String> tokens;
    private static int pos;

    public static MutableText iconText(DictionaryCard card) {
        return switch (card.type()) {
            case MOB -> switch (card.tier()) {
                case TOKEN, NORMAL -> iconText("◆", 0x636150, false);
                case ELITE ->         iconText("♢", 0x4D3718, true);
                case BOSS ->          iconText("☠", 0x5C1515, false);
            };
            case SPELL -> switch (card.tier()) {
                case TOKEN, NORMAL -> iconText("★", 0x662662, false);
                case ELITE ->         iconText("☆", 0x2C1C5C, true);
                case BOSS ->          Text.literal("");
            };
            case ARTIFACT -> switch (card.tier()) {
                case TOKEN, NORMAL -> iconText("■", 0x276B6B, false);
                case ELITE ->         iconText("□", 0x0C4532, true);
                case BOSS ->          Text.literal("");
            };
        };
    }

    private static MutableText iconText(String icon, int color, boolean bold) {
        return Text.literal(icon).setStyle(Style.EMPTY.withColor(color).withBold(bold));
    }

    public static Style lineStyle(DictionaryCard card) {
        return Style.EMPTY.withBold(true).withColor(switch (card.type()) {
            case MOB -> switch (card.tier()) {
                case TOKEN, NORMAL -> 0x2F2E24;
                case ELITE ->         0x2E2515;
                case BOSS ->          0x300F0F;
            };
            case SPELL -> switch (card.tier()) {
                case TOKEN, NORMAL -> 0x301A2C;
                case ELITE ->         0x1B172E;
                case BOSS ->          0xFFFFFF;
            };
            case ARTIFACT -> switch (card.tier()) {
                case TOKEN, NORMAL -> 0x102D33;
                case ELITE ->         0x0B2419;
                case BOSS ->          0xFFFFFF;
            };
        });
    }

    public static int nameColor(DictionaryCard card) {
        return switch (card.type()) {
            case MOB -> switch (card.tier()) {
                case TOKEN, NORMAL -> 0xE6DCC3;
                case ELITE ->         0xB88E4F;
                case BOSS ->          0xBD1C1C;
            };
            case SPELL -> switch (card.tier()) {
                case TOKEN, NORMAL -> 0xD09EDB;
                case ELITE ->         0x5F50B3;
                case BOSS ->          0xFFFFFF;
            };
            case ARTIFACT -> switch (card.tier()) {
                case TOKEN, NORMAL -> 0x8CC2B4;
                case ELITE ->         0x318C66;
                case BOSS ->          0xFFFFFF;
            };
        };
    }

    //I'm really sorry
    public static List<OrderedText> formatDescription(String[] description, int width) {
        List<OrderedText> lines = new ArrayList<>();

        for (int i = 0; i != description.length; i++) {
            description[i] = description[i]
                    .replace("HP",            "❤")
                    .replace("ATK",           "🗡")
                    .replace("Combat Damage", "🗡")
                    .replace("Spell Damage",  "⭐")
                    .replace("Fire Damage",   "🔥")
                    .replace("Blast Damage",  "💥")
                    .replace("True Damage",   "☠");
        }

        for (List<String> tokenList : tokenize(description)) {
            text = Text.empty();
            tokens = tokenList;
            pos = 0;

            while (pos != tokens.size()) {
                switch (tokens.get(pos)) {
                    case "Absorption" ->   append(0xF0B326);
                    case "Active" ->       append(0xBFA2DE);
                    case "Adrenaline" ->   append(0xFFDE3B);
                    case "Aggressive" ->   append(0xBF3326);
                    case "Anti-Air" ->     append(0xE3992B);
                    case "Arcane" ->       appendTwoWords("Strike", 0x7FA8E8);
                    case "Blight" ->       append(0x1B7B58);
                    case "Blighted" ->     append(0x1B7B58);
                    case "Bounty" ->       append(0xE89A3C);
                    case "Brawl" ->        append(0xB35000);
                    case "Brawler" ->      append(0xD9822B);
                    case "Bypass" ->       append(0x484BD6);
                    case "Chain" ->        appendTwoWords("Lightning", 0xFFEEBA);
                    case "Clucking" ->     append(0xF2C14E);
                    case "Corrupted" ->    append(0x6B2D5C);
                    case "Counter" ->      append(0xC9C9C9);
                    case "Counters" ->     append(0xC9C9C9);
                    case "Defender" ->     append(0x4771A8);
                    case "Disarm" ->       append(0xC4A484);
                    case "Doom" ->         append(0x5C0A0A);
                    case "Dreaming" ->     append(0xB48CFF);
                    case "Eagle" ->        appendTwoWords("Eye", 0xC9A15B);
                    case "Elemental" ->    appendTwoWords("Arrows", 0x5FC7B8);
                    case "Evolve" ->       append(0xE8B4F8);
                    case "Fire" ->         appendTwoWords("Immune", 0xFFCFC7);
                    case "Flying" ->       append(0x919191);
                    case "Frenzy" ->       append(0xE0533D);
                    case "Freeze" ->       append(0x7FD4FF);
                    case "Frozen" ->       append(0x7FD4FF);
                    case "Grounded" ->     append(0x268035);
                    case "Hearty" ->       append(0xA1A8FF);
                    case "Hellborn" ->     append(0xD9442B);
                    case "Ignore" ->       appendTwoWords("Protection", 0xC7809D);
                    case "Inferno" ->      append(0xCF4C00);
                    case "Invisible" ->    append(0xDFE6BE);
                    case "Invulnerable" -> append(0xD9C27A);
                    case "Ixume's" ->      appendTwoWords("Call", 0xC8E07A);
                    case "Jump" ->         appendTwoWords("Boost", 0xE9F799);
                    case "Kicker" ->       append(0x49F2D6);
                    case "Knockback" ->    append(0x8FB8DE);
                    case "Magic" ->        appendTwoWords("Protection", 0xB07ACC);
                    case "Marked" ->       append(0xC23B3B);
                    case "Melee" ->        appendTwoWords("Protection", 0x006329);
                    case "Negated" ->      append(0x6C6C7A);
                    case "Oink" ->         append(0xFF8FC8);
                    case "Oinks" ->        append(0xFF8FC8);
                    case "Poison" ->       append(0x80A629);
                    case "Poisonous" ->    append(0x80A629);
                    case "Possess" ->      append(0x5B3A8C);
                    case "Quake" ->        append(0x57350D);
                    case "Quest" ->        append(0xFA9214);
                    case "Ranged" ->       append(0x9C7BD6);
                    case "Re-Equip" ->     append(0xAF80FF);
                    case "Repeatable" ->   appendTwoWords("Active", 0xBFA2DE);
                    case "Retreating" ->   append(0x3FE8C5);
                    case "Sanctified" ->   append(0xFFF2A8);
                    case "Scry" ->         append(0xD29FDD);
                    case "Soul" ->         appendTwoWords("Link", 0xFFFFFF);
                    case "Summoning" ->    appendTwoWords("Sickness", 0xA17100);
                    case "Supportive" ->   append(0x61BD2F);
                    case "Sweeping" ->     appendTwoWords("Edge", 0xD9D9D9);
                    case "Thorns" ->       append(0x2E8B2E);
                    case "Triage" ->       append(0xFF8FA3);
                    case "Winded" ->       append(0xB8D4E3);

                    case "Can't" -> appendAny(
                            new Pair<>(List.of("Attack"), 0xFFABED),
                            new Pair<>(List.of("Move"),   0xBA826E));
                    case "Life" -> appendAny(
                            new Pair<>(List.of("Drain"),  0xC21F3A),
                            new Pair<>(List.of(),         0xA6FF80));
                    case "Negate" -> appendAny(
                            new Pair<>(List.of("Immune"), 0xE8D9A0),
                            new Pair<>(List.of(),         0x6C6C7A));
                    case "On" -> appendAny(
                            new Pair<>(List.of("Attack"),            0xFFB04A),
                            new Pair<>(List.of("Death"),             0x61458C),
                            new Pair<>(List.of("Draw"),              0x30FFA0),
                            new Pair<>(List.of("Fire"),              0xCF4C00),
                            new Pair<>(List.of("Hurt"),              0x4964DE),
                            new Pair<>(List.of("Kill"),              0xFF7A7A),
                            new Pair<>(List.of("Sacrifice"),         0x6EAECC),
                            new Pair<>(List.of("Summon"),            0x78B080),
                            new Pair<>(List.of("Upkeep"),            0x22A15B),
                            new Pair<>(List.of("Quest", "Complete"), 0xFA9214),
                            new Pair<>(List.of("End", "Phase"),      0xA12282),
                            new Pair<>(List.of("Direct", "Attack"),  0xFFB04A));
                    case "Stat" -> appendAny(
                            new Pair<>(List.of("Decrease", "Immune"), 0xFFCFC7),
                            new Pair<>(List.of("Modifier"),           0x858585));

                    case "🗡" -> append(0xF7CC3D);
                    case "⭐" ->  append(0x825CB8);
                    case "❤" ->  append(0xE22727);
                    case "☠" ->  append(0x737373);
                    case "🔥" ->  append(0xCF2900);
                    case "💥" ->  append(0xF09500);
                    case "Ⓕ" ->  append(0xF04B3C);
                    case "Ⓔ" ->  append(0x29A611);
                    case "Ⓦ" ->  append(0x24DFF0);
                    case "Ⓐ" ->  append(0xEBE5B0);
                    case "Ⓛ" ->  append(0xFFAF1A);
                    case "Ⓓ" ->  append(0x820F99);
                    case "Ⓞ", "①", "②", "③", "④", "⑤", "⑥", "⑦", "⑧", "⑨", "⑩" -> append(0xBBC4C4);

                    default -> append(Colors.LIGHT_GRAY);
                }
                pos++;
            }

            List<OrderedText> formattedLines = MinecraftClient.getInstance().textRenderer.wrapLines(
                    Text.literal("  ").setStyle(Styles.LIGHT_GRAY.withBold(false)).append(text), width - 6);
            for (int i = 0; i != formattedLines.size(); i++) {
                if (i == 0) lines.add(formattedLines.get(i));
                else lines.add(OrderedText.concat(Text.of("  ").asOrderedText(), formattedLines.get(i)));
            }
        }
        text = null;
        tokens = null;

        return lines;
    }

    private static void append(int color) {
        text.append(Text.literal(tokens.get(pos)).setStyle(Style.EMPTY.withColor(color)));
    }

    private static void append(String s, int color) {
        text.append(Text.literal(s).setStyle(Style.EMPTY.withColor(color)));
    }

    private static void appendTwoWords(String token, int color) {
        if (pos + 2 < tokens.size() && tokens.get(pos + 2).equals(token))
            append(concat(3), color);
        else append(Colors.LIGHT_GRAY);
    }

    @SafeVarargs
    private static void appendAny(Pair<List<String>, Integer>... options) {
        for (Pair<List<String>, Integer> option : options) {
            if (tokensMatch(option.getA())) {
                append(concat(1 + option.getA().size() * 2), option.getB());
                return;
            }
        }
        append(Colors.LIGHT_GRAY);
    }

    private static String concat(int count) {
        StringBuilder builder = new StringBuilder();

        while (true) {
            builder.append(tokens.get(pos));
            count--;
            if (count == 0) break;
            pos++;
        }
        return builder.toString();
    }

    private static boolean tokensMatch(List<String> list) {
        if (list.isEmpty()) return true;

        int localPos = pos + 2;
        for (String s : list) {
            if (localPos < tokens.size() && tokens.get(localPos).equals(s)) {
                localPos += 2;
                continue;
            }
            return false;
        }
        return true;
    }

    private static List<List<String>> tokenize(String[] description) {
        List<List<String>> lines = new ArrayList<>();
        StringBuilder builder = new StringBuilder();
        char[] tokenEnds = new char[] {' ', ',', '.', ';', ':', '/', '(', ')',
                'Ⓞ', '①', '②', '③', '④', '⑤', '⑥', '⑦', '⑧', '⑨', '⑩', //Nihilo symbols
                'Ⓕ', 'Ⓔ', 'Ⓦ', 'Ⓐ', 'Ⓛ', 'Ⓓ'}; //Coloured mana symbols

        for (String line : description) {
            List<String> tokens = new ArrayList<>();
            char[] chars = line.toCharArray();
            loop:
            for (char c : chars) {
                for (char end : tokenEnds) {
                    if (c == end) {
                        if (!builder.isEmpty()) {
                            tokens.add(builder.toString());
                            builder.setLength(0);
                        }
                        tokens.add(String.valueOf(c));
                        continue loop;
                    }
                }
                builder.append(c);
            }
            tokens.add(builder.toString());
            lines.add(tokens);
            builder.setLength(0);
        }
        return lines;
    }

    public static MutableText centeredText(MutableText text, int width) {
        int textWidth = MinecraftClient.getInstance().textRenderer.getWidth(text);
        int spaceWidth = MinecraftClient.getInstance().textRenderer.getWidth(Text.of(" "));

        int count = ((width - textWidth) / 2) / spaceWidth;
        if (count < 0) return text;
        String space = " ".repeat(count);
        return Text.literal(space).setStyle(Style.EMPTY.withBold(false))
                .append(text)
                .append(space).setStyle(Style.EMPTY.withBold(false));
    }
}
