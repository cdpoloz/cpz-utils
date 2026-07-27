package com.cpz.utils.color;

/**
 * Utility methods for packed ARGB colors.
 * <p>
 * Colors are represented as {@code int} values in {@code 0xAARRGGBB} format:
 * alpha in the most significant byte, followed by red, green, and blue.
 * <p>
 * This class builds, adjusts, interpolates, and reads packed color values. It
 * has no dependency on Processing, AWT, CSS parsing, color spaces, gradients, or
 * rendering frameworks.
 * <p>
 * Channel values are explicit byte channels. Values below {@code 0} are
 * clamped to {@code 0}; values above {@code 255} are clamped to {@code 255}.
 * Percentage methods accept values in the {@code 0..100} range and clamp
 * values outside that range before converting them to byte channels.
 *
 * @author CPZ
 */
public final class Colors {
    private Colors() {
    }

    /**
     * Creates a grayscale color with an explicit alpha channel.
     * <p>
     * The same clamped value is used for red, green, and blue.
     *
     * @param alpha alpha channel, clamped to {@code 0..255}
     * @param value grayscale channel value, clamped to {@code 0..255}
     * @return packed {@code 0xAARRGGBB} color
     */
    public static int agray(int alpha, int value) {
        return argb(alpha, value, value, value);
    }

    /**
     * Creates an opaque grayscale color.
     * <p>
     * The same clamped value is used for red, green, and blue. The alpha channel
     * is set to {@code 255}.
     *
     * @param value grayscale channel value, clamped to {@code 0..255}
     * @return packed opaque {@code 0xAARRGGBB} color
     */
    public static int gray(int value) {
        return rgb(value, value, value);
    }

    /**
     * Creates an opaque RGB color.
     * <p>
     * The alpha channel is set to {@code 255}.
     *
     * @param red   red channel, clamped to {@code 0..255}
     * @param green green channel, clamped to {@code 0..255}
     * @param blue  blue channel, clamped to {@code 0..255}
     * @return packed opaque {@code 0xAARRGGBB} color
     */
    public static int rgb(int red, int green, int blue) {
        return argb(255, red, green, blue);
    }

    /**
     * Creates a color from explicit alpha, red, green, and blue byte channels.
     *
     * @param alpha alpha channel, clamped to {@code 0..255}
     * @param red   red channel, clamped to {@code 0..255}
     * @param green green channel, clamped to {@code 0..255}
     * @param blue  blue channel, clamped to {@code 0..255}
     * @return packed {@code 0xAARRGGBB} color
     */
    public static int argb(int alpha, int red, int green, int blue) {
        alpha = clamp(alpha);
        red = clamp(red);
        green = clamp(green);
        blue = clamp(blue);
        return (alpha & 255) << 24 | (red & 255) << 16 | (green & 255) << 8 | blue & 255;
    }

    /**
     * Creates an opaque RGB color from percentage channels.
     * <p>
     * Each percentage is clamped to {@code 0..100} and converted to a byte
     * channel using integer arithmetic.
     *
     * @param redPercent   red percentage, clamped to {@code 0..100}
     * @param greenPercent green percentage, clamped to {@code 0..100}
     * @param bluePercent  blue percentage, clamped to {@code 0..100}
     * @return packed opaque {@code 0xAARRGGBB} color
     */
    public static int rgbPct(int redPercent, int greenPercent, int bluePercent) {
        return rgb(pctToByte(redPercent), pctToByte(greenPercent), pctToByte(bluePercent));
    }

    /**
     * Creates a color from alpha, red, green, and blue percentage channels.
     * <p>
     * Each percentage is clamped to {@code 0..100} and converted to a byte
     * channel using integer arithmetic.
     *
     * @param alphaPercent alpha percentage, clamped to {@code 0..100}
     * @param redPercent   red percentage, clamped to {@code 0..100}
     * @param greenPercent green percentage, clamped to {@code 0..100}
     * @param bluePercent  blue percentage, clamped to {@code 0..100}
     * @return packed {@code 0xAARRGGBB} color
     */
    public static int argbPct(int alphaPercent, int redPercent, int greenPercent, int bluePercent) {
        return argb(pctToByte(alphaPercent), pctToByte(redPercent), pctToByte(greenPercent), pctToByte(bluePercent));
    }

    /**
     * Creates an opaque grayscale color from a percentage channel.
     * <p>
     * The percentage is clamped to {@code 0..100}, converted to a byte channel,
     * and reused for red, green, and blue.
     *
     * @param valuePercent grayscale percentage, clamped to {@code 0..100}
     * @return packed opaque {@code 0xAARRGGBB} color
     */
    public static int grayPct(int valuePercent) {
        return gray(pctToByte(valuePercent));
    }

    /**
     * Creates a grayscale color from alpha and grayscale percentage channels.
     * <p>
     * Percentages are clamped to {@code 0..100}. The grayscale percentage is
     * converted to a byte channel and reused for red, green, and blue.
     *
     * @param alphaPercent alpha percentage, clamped to {@code 0..100}
     * @param valuePercent grayscale percentage, clamped to {@code 0..100}
     * @return packed {@code 0xAARRGGBB} color
     */
    public static int agrayPct(int alphaPercent, int valuePercent) {
        return agray(pctToByte(alphaPercent), pctToByte(valuePercent));
    }

    private static int pctToByte(int value) {
        return Math.max(0, Math.min(100, value)) * 255 / 100;
    }

    /**
     * Returns the given color with its alpha channel replaced.
     * <p>
     * Red, green, and blue are preserved from {@code color}. The provided alpha
     * value is clamped to {@code 0..255}.
     *
     * @param alpha replacement alpha channel, clamped to {@code 0..255}
     * @param color packed {@code 0xAARRGGBB} color whose RGB channels are kept
     * @return packed {@code 0xAARRGGBB} color with the replaced alpha channel
     */
    public static int withAlpha(int alpha, int color) {
        return color & 16777215 | (clamp(alpha) & 255) << 24;
    }

    /**
     * Returns the red channel from a packed ARGB color.
     * <p>
     * The input color is interpreted as {@code 0xAARRGGBB}. The returned value
     * is in the {@code 0..255} range.
     *
     * @param color packed {@code 0xAARRGGBB} color
     * @return red channel in {@code 0..255}
     */
    public static int red(int color) {
        return color >> 16 & 255;
    }

    /**
     * Returns the green channel from a packed ARGB color.
     * <p>
     * The input color is interpreted as {@code 0xAARRGGBB}. The returned value
     * is in the {@code 0..255} range.
     *
     * @param color packed {@code 0xAARRGGBB} color
     * @return green channel in {@code 0..255}
     */
    public static int green(int color) {
        return color >> 8 & 255;
    }

    /**
     * Returns the blue channel from a packed ARGB color.
     * <p>
     * The input color is interpreted as {@code 0xAARRGGBB}. The returned value
     * is in the {@code 0..255} range.
     *
     * @param color packed {@code 0xAARRGGBB} color
     * @return blue channel in {@code 0..255}
     */
    public static int blue(int color) {
        return color & 255;
    }

    /**
     * Returns the alpha channel from a packed ARGB color.
     * <p>
     * The input color is interpreted as {@code 0xAARRGGBB}. The returned value
     * is in the {@code 0..255} range. This method reads the existing alpha
     * channel; use {@link #withAlpha(int, int)} to replace it.
     *
     * @param color packed {@code 0xAARRGGBB} color
     * @return alpha channel in {@code 0..255}
     */
    public static int alpha(int color) {
        return color >>> 24 & 255;
    }

    /**
     * Returns the given color with its alpha channel replaced.
     * <p>
     * This two-argument overload is kept for compatibility with older code.
     * Prefer {@link #withAlpha(int, int)} for replacing alpha, and
     * {@link #alpha(int)} for reading the existing alpha channel.
     *
     * @param alpha replacement alpha channel, clamped to {@code 0..255}
     * @param color packed {@code 0xAARRGGBB} color whose RGB channels are kept
     * @return packed {@code 0xAARRGGBB} color with the replaced alpha channel
     */
    @Deprecated
    public static int alpha(int alpha, int color) {
        return withAlpha(alpha, color);
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }

    /**
     * Linearly interpolates between two packed ARGB colors.
     * <p>
     * The interpolation factor is clamped to {@code 0..1}. Alpha, red, green,
     * and blue are interpolated separately and rounded to byte channel values.
     *
     * @param c1 first packed {@code 0xAARRGGBB} color
     * @param c2 second packed {@code 0xAARRGGBB} color
     * @param t  interpolation factor, clamped to {@code 0..1}
     * @return interpolated packed {@code 0xAARRGGBB} color
     */
    public static int lerpColor(int c1, int c2, float t) {
        float clampedT = Math.max(0f, Math.min(1f, t));

        int a1 = alpha(c1);
        int r1 = red(c1);
        int g1 = green(c1);
        int b1 = blue(c1);

        int a2 = alpha(c2);
        int r2 = red(c2);
        int g2 = green(c2);
        int b2 = blue(c2);

        int a = Math.round(a1 + (a2 - a1) * clampedT);
        int r = Math.round(r1 + (r2 - r1) * clampedT);
        int g = Math.round(g1 + (g2 - g1) * clampedT);
        int b = Math.round(b1 + (b2 - b1) * clampedT);

        return argb(a, r, g, b);
    }

    /**
     * Creates an opaque color from HSL components.
     * <p>
     * Hue is expressed in degrees and normalized cyclically to {@code 0..<360}.
     * Saturation and lightness are expressed as percentages and clamped to
     * {@code 0..100}. The resulting color is converted to RGB and packed as
     * {@code 0xAARRGGBB} with an alpha channel of {@code 255}.
     *
     * @param hue               hue in degrees
     * @param saturationPercent saturation percentage, clamped to {@code 0..100}
     * @param lightnessPercent  lightness percentage, clamped to {@code 0..100}
     * @return packed opaque {@code 0xAARRGGBB} color
     * @throws IllegalArgumentException if any HSL component is not finite
     */
    public static int hsl(
            double hue,
            double saturationPercent,
            double lightnessPercent) {

        return ahsl(255, hue, saturationPercent, lightnessPercent);
    }

    /**
     * Creates a color from an alpha channel and HSL components.
     * <p>
     * Hue is expressed in degrees and normalized cyclically to {@code 0..<360}.
     * Saturation and lightness are expressed as percentages and clamped to
     * {@code 0..100}. The resulting HSL color is converted to RGB and packed as
     * {@code 0xAARRGGBB}.
     *
     * @param alpha             alpha channel, clamped to {@code 0..255}
     * @param hue               hue in degrees
     * @param saturationPercent saturation percentage, clamped to {@code 0..100}
     * @param lightnessPercent  lightness percentage, clamped to {@code 0..100}
     * @return packed {@code 0xAARRGGBB} color
     * @throws IllegalArgumentException if any HSL component is not finite
     */
    public static int ahsl(
            int alpha,
            double hue,
            double saturationPercent,
            double lightnessPercent) {

        requireFinite(hue, "hue");
        requireFinite(saturationPercent, "saturationPercent");
        requireFinite(lightnessPercent, "lightnessPercent");

        double normalizedHue = ((hue % 360.0) + 360.0) % 360.0;
        double saturation = clampPercent(saturationPercent) / 100.0;
        double lightness = clampPercent(lightnessPercent) / 100.0;

        double chroma = (1.0 - Math.abs(2.0 * lightness - 1.0))
                * saturation;

        double hueSector = normalizedHue / 60.0;
        double intermediate = chroma
                * (1.0 - Math.abs(hueSector % 2.0 - 1.0));

        double redComponent;
        double greenComponent;
        double blueComponent;

        if (hueSector < 1.0) {
            redComponent = chroma;
            greenComponent = intermediate;
            blueComponent = 0.0;
        } else if (hueSector < 2.0) {
            redComponent = intermediate;
            greenComponent = chroma;
            blueComponent = 0.0;
        } else if (hueSector < 3.0) {
            redComponent = 0.0;
            greenComponent = chroma;
            blueComponent = intermediate;
        } else if (hueSector < 4.0) {
            redComponent = 0.0;
            greenComponent = intermediate;
            blueComponent = chroma;
        } else if (hueSector < 5.0) {
            redComponent = intermediate;
            greenComponent = 0.0;
            blueComponent = chroma;
        } else {
            redComponent = chroma;
            greenComponent = 0.0;
            blueComponent = intermediate;
        }

        double match = lightness - chroma / 2.0;

        int red = (int) Math.round((redComponent + match) * 255.0);
        int green = (int) Math.round((greenComponent + match) * 255.0);
        int blue = (int) Math.round((blueComponent + match) * 255.0);

        return argb(alpha, red, green, blue);
    }

    /**
     * Creates a color from an alpha percentage and HSL components.
     *
     * @param alphaPercent      alpha percentage, clamped to {@code 0..100}
     * @param hue               hue in degrees
     * @param saturationPercent saturation percentage, clamped to {@code 0..100}
     * @param lightnessPercent  lightness percentage, clamped to {@code 0..100}
     * @return packed {@code 0xAARRGGBB} color
     * @throws IllegalArgumentException if any HSL component is not finite
     */
    public static int ahslPct(
            int alphaPercent,
            double hue,
            double saturationPercent,
            double lightnessPercent) {

        return ahsl(
                pctToByte(alphaPercent),
                hue,
                saturationPercent,
                lightnessPercent
        );
    }

    private static double clampPercent(double value) {
        return Math.max(0.0, Math.min(100.0, value));
    }

    private static void requireFinite(double value, String name) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be finite");
        }
    }

}
