package com.enchantedwisp.betterlb.api.icon;

/** Presentation of a UV rectangle in canvas units, independent of the source texture's resolution. */
public record LayerTransform(float width, float height, float rotation, float shade) {
    public LayerTransform {
        if (!Float.isFinite(width) || !Float.isFinite(height) || width <= 0 || height <= 0)
            throw new IllegalArgumentException("display_size requires two positive dimensions");
        if (!Float.isFinite(rotation)) throw new IllegalArgumentException("Layer rotation must be finite");
        if (!(shade >= 0 && shade <= 1)) throw new IllegalArgumentException("shade must be between 0 and 1");
    }

    /** Multiply RGB only. Preserve the tint's existing alpha. */
    public int shaded(int tint) {
        if (shade == 1) return tint;
        int r = Math.round(((tint >>> 16) & 255) * shade);
        int g = Math.round(((tint >>> 8) & 255) * shade);
        int b = Math.round((tint & 255) * shade);
        return (tint & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    public float insetX() {
        double angle = Math.toRadians(rotation);
        return (float) ((width - width * Math.abs(Math.cos(angle)) - height * Math.abs(Math.sin(angle))) / 2);
    }

    public float insetY() {
        double angle = Math.toRadians(rotation);
        return (float) ((height - height * Math.abs(Math.cos(angle)) - width * Math.abs(Math.sin(angle))) / 2);
    }

    /** Precompute the inverse centre rotation once per layer, outside the pixel loop. */
    public Sampler at(float x, float y) {
        double angle = Math.toRadians(rotation);
        return new Sampler(x + width / 2.0, y + height / 2.0, Math.cos(angle), Math.sin(angle), width, height);
    }

    public record Sampler(double centerX, double centerY, double cos, double sin, float width, float height) {
        public double fractionX(double x, double y) {
            return 0.5 + ((x - centerX) * cos + (y - centerY) * sin) / width;
        }

        public double fractionY(double x, double y) {
            return 0.5 + ((y - centerY) * cos - (x - centerX) * sin) / height;
        }
    }
}
