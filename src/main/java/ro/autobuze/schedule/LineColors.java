package ro.autobuze.schedule;

import java.util.Locale;

/**
 * Culorile etichetei liniei (D-071, DESIGN.md → Eticheta liniei), hex fără „#”: fundalul și textul din light;
 * {@link #darkBackground()} e fundalul din dark, unde textul e mereu alb.
 */
public record LineColors(String background, String text) {

    static final String WHITE = "FFFFFF";
    static final String BLACK = "000000";
    /** {@code --color-surface} din tema dark (tokens.css). */
    static final String DARK_SURFACE = "1A2734";

    /**
     * Din {@code route_color} al feed-ului; lipsă → valoarea implicită GTFS (fundal alb). Textul e alb dacă albul
     * are contrast ≥ 4,5:1 pe fundal, altfel negru; {@code route_text_color} nu se mai folosește (D-071).
     */
    public static LineColors of(String routeColor, String routeTextColor) {
        String background = hexOr(routeColor, WHITE);
        return new LineColors(background, contrast(background, WHITE) >= 4.5 ? WHITE : BLACK);
    }

    /** Fundalul din dark: 40% culoarea liniei peste suprafața dark, cu 5 puncte mai puțin până când albul are ≥ 4,5:1. */
    public String darkBackground() {
        return darkBackground(background);
    }

    /** Ca {@link #darkBackground()}, pentru o culoare de linie hex fără „#”. */
    public static String darkBackground(String background) {
        for (int percent = 40; ; percent -= 5) {
            String mixed = mix(background, DARK_SURFACE, percent);
            if (percent == 0 || contrast(mixed, WHITE) >= 4.5) {
                return mixed;
            }
        }
    }

    private static String mix(String color, String base, int percent) {
        int c = Integer.parseInt(color, 16);
        int b = Integer.parseInt(base, 16);
        StringBuilder hex = new StringBuilder();
        for (int shift = 16; shift >= 0; shift -= 8) {
            int value = (int) Math.round((((c >> shift) & 0xFF) * percent + ((b >> shift) & 0xFF) * (100 - percent)) / 100.0);
            hex.append(String.format("%02X", value));
        }
        return hex.toString();
    }

    /** O culoare care nu e hex de 6 cifre (GTFS) se tratează ca lipsă. */
    private static String hexOr(String value, String fallback) {
        String hex = value == null ? "" : value.strip().toUpperCase(Locale.ROOT);
        return hex.matches("[0-9A-F]{6}") ? hex : fallback;
    }

    /** Raportul de contrast WCAG 2 între două culori. */
    static double contrast(String a, String b) {
        double la = luminance(a);
        double lb = luminance(b);
        return (Math.max(la, lb) + 0.05) / (Math.min(la, lb) + 0.05);
    }

    private static double luminance(String hex) {
        int rgb = Integer.parseInt(hex, 16);
        return 0.2126 * channel(rgb >> 16) + 0.7152 * channel(rgb >> 8) + 0.0722 * channel(rgb);
    }

    private static double channel(int value) {
        double c = (value & 0xFF) / 255.0;
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }
}
