package com.rev.puzzles.math.linalg.vec;

import lombok.Getter;

import java.util.Objects;

public final class Vec2 {
    @Getter
    private double x;
    @Getter
    private double y;

    public Vec2(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Vec2(final Vec2 v) {
        x = v.x;
        y = v.y;
    }

    public double dot(final Vec2 v) {
        return x * v.x + y * v.y;
    }

    public double abs() {
        return Math.sqrt(this.dot(this));
    }

    public Vec2 plus(final Vec2 v) {
        x += v.x;
        y += v.y;
        return this;
    }

    public Vec2 mult(double a) {
        x *= a;
        y *= a;
        return this;
    }

    private static final double EPSILON = 0.001;

    public void normalize() {
        double abs = this.abs();
        this.x /= abs;
        this.y /= abs;
    }

    public static Vec2 normalize(final Vec2 p) {
        double x = p.x;
        double y = p.y;
        double magnitude = Math.sqrt(x * x + y * y);

        if (magnitude < EPSILON) {
            return new Vec2(0, 0);
        }
        return new Vec2(x / magnitude, y / magnitude);
    }

    @Override
    public boolean equals(final Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final Vec2 vec2 = (Vec2) o;
        return Double.compare(x, vec2.x) == 0 && Double.compare(y, vec2.y) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}
