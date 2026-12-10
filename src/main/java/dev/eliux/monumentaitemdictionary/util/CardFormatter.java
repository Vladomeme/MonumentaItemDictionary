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

    public static MutableText iconText(DictionaryCard card) {
        return switch (card.type()) {
            case MOB -> switch (card.tier()) {
                case TOKEN, NORMAL -> Text.literal("◆").setStyle(Style.EMPTY.withColor(0x636150).withBold(false));
                case ELITE -> Text.literal("♢").setStyle(Style.EMPTY.withColor(0x4D3718).withBold(true));
                case BOSS -> Text.literal("☠").setStyle(Style.EMPTY.withColor(0x5C1515).withBold(false));
            };
            case SPELL -> switch (card.tier()) {
                case TOKEN, NORMAL -> Text.literal("★").setStyle(Style.EMPTY.withColor(0x662662).withBold(false));
                case ELITE -> Text.literal("☆").setStyle(Style.EMPTY.withColor(0x2C1C5C).withBold(true));
                case BOSS -> Text.literal("").setStyle(Style.EMPTY.withColor(0xFFFFFF).withBold(false));
            };
            case ARTIFACT -> switch (card.tier()) {
                case TOKEN, NORMAL -> Text.literal("■").setStyle(Style.EMPTY.withColor(0x276B6B).withBold(false));
                case ELITE -> Text.literal("□").setStyle(Style.EMPTY.withColor(0x0C4532).withBold(true));
                case BOSS -> Text.literal("").setStyle(Style.EMPTY.withColor(0xFFFFFF).withBold(false));
            };
        };
    }

    public static Style lineStyle(DictionaryCard card) {
        return Style.EMPTY.withBold(true).withColor(switch (card.type()) {
            case MOB -> switch (card.tier()) {
                case TOKEN, NORMAL -> 0x2F2E24;
                case ELITE -> 0x2E2515;
                case BOSS -> 0x300F0F;
            };
            case SPELL -> switch (card.tier()) {
                case TOKEN, NORMAL -> 0x301A2C;
                case ELITE -> 0x1B172E;
                case BOSS -> 0xFFFFFF;
            };
            case ARTIFACT -> switch (card.tier()) {
                case TOKEN, NORMAL -> 0x102D33;
                case ELITE -> 0x0B2419;
                case BOSS -> 0xFFFFFF;
            };
        });
    }

    public static int nameColor(DictionaryCard card) {
        return switch (card.type()) {
            case MOB -> switch (card.tier()) {
                case TOKEN, NORMAL -> 0xE6DCC3;
                case ELITE -> 0xB88E4F;
                case BOSS -> 0xBD1C1C;
            };
            case SPELL -> switch (card.tier()) {
                case TOKEN, NORMAL -> 0xD09EDB;
                case ELITE -> 0x5F50B3;
                case BOSS -> 0xFFFFFF;
            };
            case ARTIFACT -> switch (card.tier()) {
                case TOKEN, NORMAL -> 0x8CC2B4;
                case ELITE -> 0x318C66;
                case BOSS -> 0xFFFFFF;
            };
        };
    }

    //I'm really sorry
    public static List<OrderedText> formatDescription(String[] description, int width) {
        List<OrderedText> lines = new ArrayList<>();

        for (int i = 0; i != description.length; i++) {
            description[i] = description[i].replace("ATK", "🗡")
                    .replace("HP", "❤")
                    .replace("Combat Damage", "🗡")
                    .replace("Spell Damage", "⭐")
                    .replace("Fire Damage", "🔥")
                    .replace("Blast Damage", "💥")
                    .replace("True Damage", "☠");
        }

        for (List<String> tokenList : tokenize(description)) {
            MutableText text = Text.empty();
            for (int[] i = new int[] {0}; i[0] != tokenList.size(); i[0]++) {
                String token = tokenList.get(i[0]);
                text.append(switch (token) {
                    case "Absorption" -> format(token, 0xF0B326);
                    case "Active" -> format(token, 0xBFA2DE);
                    case "Adrenaline" -> format(token, 0xFFDE3B);
                    case "Aggressive" -> format(token, 0xBF3326);
                    case "Anti-Air" -> format(token, 0xE3992B);
                    case "Arcane" -> formatTwoWord(tokenList, i, new Pair<>("Strike", 0x7FA8E8));
                    case "Blight" -> format(token, 0x1B7B58);
                    case "Blighted" -> format(token, 0x1B7B58);
                    case "Bounty" -> format(token, 0xE89A3C);
                    case "Brawl" -> format(token, 0xB35000);
                    case "Brawler" -> format(token, 0xD9822B);
                    case "Bypass" -> format(token, 0x484BD6);
                    case "Can't" -> formatTwoWord(tokenList, i, new Pair<>("Attack", 0xFFABED), new Pair<>("Move", 0xBA826E));
                    case "Chain" -> formatTwoWord(tokenList, i, new Pair<>("Lightning", 0xFFEEBA));
                    case "Clucking" -> format(token, 0xF2C14E);
                    case "Corrupted" -> format(token, 0x6B2D5C);
                    case "Counter" -> format(token, 0xC9C9C9);
                    case "Defender" -> format(token, 0x4771A8);
                    case "Disarm" -> format(token, 0xC4A484);
                    case "Doom" -> format(token, 0x5C0A0A);
                    case "Dreaming" -> format(token, 0xB48CFF);
                    case "Eagle" -> formatTwoWord(tokenList, i, new Pair<>("Eye", 0xC9A15B));
                    case "Elemental" -> formatTwoWord(tokenList, i, new Pair<>("Arrows", 0x5FC7B8));
                    case "Evolve" -> format(token, 0xE8B4F8);
                    case "Fire" -> formatTwoWord(tokenList, i, new Pair<>("Immune", 0xFFCFC7));
                    case "Flying" -> format(token, 0x919191);
                    case "Frenzy" -> format(token, 0xE0533D);
                    case "Freeze" -> format(token, 0x7FD4FF);
                    case "Frozen" -> format(token, 0x7FD4FF);
                    case "Grounded" -> format(token, 0x268035);
                    case "Hearty" -> format(token, 0xA1A8FF);
                    case "Hellborn" -> format(token, 0xD9442B);
                    case "Ignore" -> formatTwoWord(tokenList, i, new Pair<>("Protection", 0xC7809D));
                    case "Inferno" -> format(token, 0xCF4C00);
                    case "Invisible" -> format(token, 0xDFE6BE);
                    case "Invulnerable" -> format(token, 0xD9C27A);
                    case "Ixume's" -> formatTwoWord(tokenList, i, new Pair<>("Call", 0xC8E07A));
                    case "Jump" -> formatTwoWord(tokenList, i, new Pair<>("Boost", 0xE9F799));
                    case "Kicker" -> format(token, 0x49F2D6);
                    case "Knockback" -> format(token, 0x8FB8DE);
                    case "Life" -> {
                        if (tokensMatch(tokenList, i[0], "Drain"))
                            yield formatTwoWord(tokenList, i, new Pair<>("Drain", 0xC21F3A));
                        yield format(token, Colors.LIGHT_GRAY);
                    }
                    case "Magic" -> formatTwoWord(tokenList, i, new Pair<>("Protection", 0xB07ACC));
                    case "Marked" -> format(token, 0xC23B3B);
                    case "Melee" -> formatTwoWord(tokenList, i, new Pair<>("Protection", 0x006329));
                    case "Negate" -> {
                        if (tokensMatch(tokenList, i[0], "Immune"))
                            yield formatTwoWord(tokenList, i, new Pair<>("Immune", 0xE8D9A0));
                        yield format(token, Colors.LIGHT_GRAY);
                    }
                    case "Negated" -> format(token, 0x6C6C7A);
                    case "Oink" -> format(token, 0xFF8FC8);
                    case "Oinks" -> format(token, 0xFF8FC8);
                    case "On" -> {
                        if (tokensMatch(tokenList, i[0], "Attack"))
                            yield formatTwoWord(tokenList, i, new Pair<>("Attack", 0xFFB04A));
                        if (tokensMatch(tokenList, i[0], "Death"))
                            yield formatTwoWord(tokenList, i, new Pair<>("Death", 0x61458C));
                        if (tokensMatch(tokenList, i[0], "Draw"))
                            yield formatTwoWord(tokenList, i, new Pair<>("Draw", 0x30FFA0));
                        if (tokensMatch(tokenList, i[0], "End", "Phase"))
                            yield formatThreeWord(tokenList, i, "End", "Phase", 0xA12282);
                        if (tokensMatch(tokenList, i[0], "Fire"))
                            yield formatTwoWord(tokenList, i, new Pair<>("Fire", 0xCF4C00));
                        if (tokensMatch(tokenList, i[0], "Hurt"))
                            yield formatTwoWord(tokenList, i, new Pair<>("Hurt", 0x4964DE));
                        if (tokensMatch(tokenList, i[0], "Kill"))
                            yield formatTwoWord(tokenList, i, new Pair<>("Kill", 0xFF7A7A));
                        if (tokensMatch(tokenList, i[0], "Quest", "Complete"))
                            yield formatThreeWord(tokenList, i, "Quest", "Complete", 0xFA9214);
                        if (tokensMatch(tokenList, i[0], "Sacrifice"))
                            yield formatTwoWord(tokenList, i, new Pair<>("Sacrifice", 0x6EAECC));
                        if (tokensMatch(tokenList, i[0], "Summon"))
                            yield formatTwoWord(tokenList, i, new Pair<>("Summon", 0x78B080));
                        if (tokensMatch(tokenList, i[0], "Upkeep"))
                            yield formatTwoWord(tokenList, i, new Pair<>("Upkeep", 0x22A15B));
                        if (tokensMatch(tokenList, i[0], "Direct", "Attack"))
                            yield formatThreeWord(tokenList, i, "Direct", "Attack", 0xFFB04A);
                        yield format(token, Colors.LIGHT_GRAY);
                    }
                    case "Poison" -> format(token, 0x80A629);
                    case "Poisonous" -> format(token, 0x80A629);
                    case "Possess" -> format(token, 0x5B3A8C);
                    case "Quake" -> format(token, 0x57350D);
                    case "Quest" -> format(token, 0xFA9214);
                    case "Ranged" -> format(token, 0x9C7BD6);
                    case "Re-Equip" -> format(token, 0xAF80FF);
                    case "Repeatable" -> formatTwoWord(tokenList, i, new Pair<>("Active", 0xBFA2DE));
                    case "Retreating" -> format(token, 0x3FE8C5);
                    case "Sanctified" -> format(token, 0xFFF2A8);
                    case "Scry" -> format(token, 0xD29FDD);
                    case "Soul" -> formatTwoWord(tokenList, i, new Pair<>("Link", 0xFFFFFF));
                    case "Stat" -> {
                        if (tokensMatch(tokenList, i[0], "Decrease", "Immune"))
                            yield formatThreeWord(tokenList, i, "Decrease", "Immune", 0xFFCFC7);
                        if (tokensMatch(tokenList, i[0], "Modifier"))
                            yield formatTwoWord(tokenList, i, new Pair<>("Modifier", 0x858585));
                        yield format(token, Colors.LIGHT_GRAY);
                    }
                    case "Summoning" -> formatTwoWord(tokenList, i, new Pair<>("Sickness", 0xA17100));
                    case "Supportive" -> format(token, 0x61BD2F);
                    case "Sweeping" -> formatTwoWord(tokenList, i, new Pair<>("Edge", 0xD9D9D9));
                    case "Thorns" -> format(token, 0x2E8B2E);
                    case "Triage" -> format(token, 0xFF8FA3);
                    case "Winded" -> format(token, 0xB8D4E3);
                    case "🗡" -> format(token, 0xF7CC3D);
                    case "⭐" ->  format(token, 0x825CB8);
                    case "❤" ->  format(token, 0xE22727);
                    case "☠" ->  format(token, 0x737373);
                    case "🔥" ->  format(token, 0xCF2900);
                    case "💥" ->  format(token, 0xF09500);
                    case "Ⓞ", "①", "②", "③", "④", "⑤", "⑥", "⑦", "⑧", "⑨", "⑩" -> format(token, 0xBBC4C4);
                    case "Ⓕ" -> format(token, 0xF04B3C);
                    case "Ⓔ" -> format(token, 0x29A611);
                    case "Ⓦ" -> format(token, 0x24DFF0);
                    case "Ⓐ" -> format(token, 0xEBE5B0);
                    case "Ⓛ" -> format(token, 0xFFAF1A);
                    case "Ⓓ" -> format(token, 0x820F99);
                    default -> format(token, Colors.LIGHT_GRAY);
                });
            }

            List<OrderedText> formattedLines = MinecraftClient.getInstance().textRenderer.wrapLines(
                    Text.literal("  ").setStyle(Styles.LIGHT_GRAY.withBold(false)).append(text), width - 6);
            for (int i = 0; i != formattedLines.size(); i++) {
                if (i == 0) lines.add(formattedLines.get(i));
                else lines.add(OrderedText.concat(Text.of("  ").asOrderedText(), formattedLines.get(i)));
            }
        }
        return lines;
    }

    private static MutableText format(String token, int color) {
        return Text.literal(token).setStyle(Style.EMPTY.withColor(color));
    }

    @SafeVarargs
    private static MutableText formatTwoWord(List<String> tokens, int[] pos, Pair<String, Integer>... pairs) {
        for (Pair<String, Integer> pair : pairs) {
            if (pos[0] + 2 < tokens.size() && tokens.get(pos[0] + 2).equals(pair.getA()))
                return format(concat(tokens, pos, 3), pair.getB());
        }
        return format(tokens.get(pos[0]), Colors.LIGHT_GRAY);
    }

    private static MutableText formatThreeWord(List<String> tokens, int[] pos, String token1, String token2, int color) {
        if (pos[0] + 4 < tokens.size() && tokens.get(pos[0] + 2).equals(token1) && tokens.get(pos[0] + 4).equals(token2))
            return format(concat(tokens, pos, 5), color);

        return format(tokens.get(pos[0]), Colors.LIGHT_GRAY);
    }

    private static String concat(List<String> tokens, int[] pos, int count) {
        StringBuilder builder = new StringBuilder();

        while (true) {
            builder.append(tokens.get(pos[0]));
            count--;
            if (count == 0) break;
            pos[0]++;
        }
        return builder.toString();
    }

    private static boolean tokensMatch(List<String> tokens, int pos, String... words) {
        pos += 2;
        for (String s : words) {
            if (pos < tokens.size() && tokens.get(pos).equals(s)) {
                pos += 2;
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
}
