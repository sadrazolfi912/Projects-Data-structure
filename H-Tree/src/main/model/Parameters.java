package model;

import algorithm.HTreeGenerator;

public record Parameters(int depth, double length) {
    public static final String DEPTH = "Recursion depth must be an integer between 0 and 10.";
    public static final String LENGTH = "Enter a finite length from 50 to 800 px.";

    public Parameters {
        if (depth<0 || depth>HTreeGenerator.MAX_STREAM_DEPTH) throw new IllegalArgumentException(DEPTH);
        if (!Double.isFinite(length) || length<50 || length>800) throw new IllegalArgumentException(LENGTH);
    }

    public static int parseDepth(String text) {
        try {
            int value=Integer.parseInt(text.strip());
            if (value>=0 && value<=HTreeGenerator.MAX_STREAM_DEPTH) return value;
        } catch (NumberFormatException ignored) {}
        throw new IllegalArgumentException(DEPTH);
    }

    public static double parseLength(String text) {
        String s=text.strip();
        if (s.length()<=64 && s.matches("[+]?(?:[0-9]+\\.?[0-9]*|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?")) {
            double value=Double.parseDouble(s);
            if (value>=50 && value<=800) return value;
        }
        throw new IllegalArgumentException(LENGTH);
    }

    public static int expectedSegments(int depth) {
        if (depth<0 || depth>HTreeGenerator.MAX_STREAM_DEPTH) throw new IllegalArgumentException(DEPTH);
        return Math.toIntExact((1L << (2*depth))-1);
    }
}
