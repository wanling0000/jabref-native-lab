package org.example;

import info.debatty.java.stringsimilarity.Levenshtein;

public class HelloWorld {
    public static void main(String[] args) {
        Levenshtein levenshtein = new Levenshtein();
        double distance = levenshtein.distance("jabref", "jabkit");
        System.out.println("Distance: " + distance);
    }
}