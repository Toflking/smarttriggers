package toflking.smarttriggers.feature.trigger.text;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public final class LegacyFormattingTextParser {
    private static final char SECTION_SIGN = '§';
    private static final char AMPERSAND = '&';

    private LegacyFormattingTextParser() {
    }

    public static MutableComponent parse(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }

        MutableComponent root = Component.empty();
        StringBuilder segment = new StringBuilder();
        Style currentStyle = Style.EMPTY;

        for (int i = 0; i < input.length(); i++) {
            char current = input.charAt(i);
            if (!isFormatPrefix(current) || i + 1 >= input.length()) {
                segment.append(current);
                continue;
            }

            char code = Character.toLowerCase(input.charAt(i + 1));
            Style nextStyle = applyFormatting(currentStyle, code);

            if (nextStyle == null) {
                segment.append(current);
                continue;
            }

            appendSegment(root, segment, currentStyle);
            currentStyle = nextStyle;
            i++;
        }

        appendSegment(root, segment, currentStyle);
        return root;
    }

    private static boolean isFormatPrefix(char c) {
        return c == SECTION_SIGN || c == AMPERSAND;
    }

    private static void appendSegment(
            MutableComponent root, StringBuilder segment, Style style
    ) {
        if (segment.isEmpty()) {
            return;
        }

        root.append(Component.literal(segment.toString()).setStyle(style));
        segment.setLength(0);
    }

    private static Style applyFormatting(Style baseStyle, char code) {
        return switch (code) {
            case '0' -> Style.EMPTY.withColor(0x000000);
            case '1' -> Style.EMPTY.withColor(0x0000AA);
            case '2' -> Style.EMPTY.withColor(0x00AA00);
            case '3' -> Style.EMPTY.withColor(0x00AAAA);
            case '4' -> Style.EMPTY.withColor(0xAA0000);
            case '5' -> Style.EMPTY.withColor(0xAA00AA);
            case '6' -> Style.EMPTY.withColor(0xFFAA00);
            case '7' -> Style.EMPTY.withColor(0xAAAAAA);
            case '8' -> Style.EMPTY.withColor(0x555555);
            case '9' -> Style.EMPTY.withColor(0x5555FF);
            case 'a' -> Style.EMPTY.withColor(0x55FF55);
            case 'b' -> Style.EMPTY.withColor(0x55FFFF);
            case 'c' -> Style.EMPTY.withColor(0xFF5555);
            case 'd' -> Style.EMPTY.withColor(0xFF55FF);
            case 'e' -> Style.EMPTY.withColor(0xFFFF55);
            case 'f' -> Style.EMPTY.withColor(0xFFFFFF);

            case 'k' -> baseStyle.withObfuscated(true);
            case 'l' -> baseStyle.withBold(true);
            case 'm' -> baseStyle.withStrikethrough(true);
            case 'n' -> baseStyle.withUnderlined(true);
            case 'o' -> baseStyle.withItalic(true);
            case 'r' -> Style.EMPTY;

            default -> null;
        };
    }
}