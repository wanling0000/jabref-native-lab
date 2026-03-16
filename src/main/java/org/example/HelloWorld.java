package org.example;

import java.io.StringWriter;

import com.google.common.base.Joiner;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;

public class HelloWorld {
    public static void main(String[] args) throws Exception {
        System.out.println("Round3 commons/helper test");

        // Guava
        String joined = Joiner.on(", ").join("jabref", "native", "image");
        System.out.println("Guava Joiner: " + joined);

        // commons-io
        String extension = FilenameUtils.getExtension("paper.pdf");
        System.out.println("Filename extension: " + extension);

        // commons-lang3
        String capitalized = StringUtils.capitalize("jabref");
        System.out.println("Capitalized: " + capitalized);

        // commons-text
        String escaped = StringEscapeUtils.escapeHtml4("<jabref>");
        System.out.println("Escaped HTML: " + escaped);

        // commons-csv
        StringWriter writer = new StringWriter();

        try (CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)) {
            printer.printRecord("title", "author");
            printer.printRecord("Native Image", "JabRef");
        }

        System.out.println("CSV output:");
        System.out.println(writer.toString());

//        // java-string-similarity
//        Levenshtein levenshtein = new Levenshtein();
//        double distance = levenshtein.distance("jabref", "jabkit");
//        System.out.println("Levenshtein distance: " + distance);
    }
}