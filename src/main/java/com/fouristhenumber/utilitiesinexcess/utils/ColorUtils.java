package com.fouristhenumber.utilitiesinexcess.utils;

public class ColorUtils {

    public static int getHexColorFromWoolMeta(int meta) {
        return switch (meta) {
            case 0 -> 0xffffff; // White
            case 1 -> 0xd0803b; // Orange
            case 2 -> 0xb055d3; // Magenta
            case 3 -> 0x6c99d3; // Light Blue
            case 4 -> 0xe0e03f; // Yellow
            case 5 -> 0x7fc423; // Lime
            case 6 -> 0xec85a7; // Pink
            case 7 -> 0x4c4c4c; // Gray
            case 8 -> 0x999999; // Light Gray
            case 9 -> 0x517f96; // Cyan
            case 10 -> 0x7f46ad; // Purple
            case 11 -> 0x384fab; // Blue
            case 12 -> 0x634c36; // Brown
            case 13 -> 0x657c37; // Green
            case 14 -> 0x923636; // Red
            case 15 -> 0x1a1a1a; // Black
            default -> 0xffffff;
        };
    }
}
