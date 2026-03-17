package org.example;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;

public class HelloWorld {
    public static void main(String[] args) throws Exception {
        System.out.println("Round6 PDFBox test");

        PDDocument document = new PDDocument();
        document.addPage(new PDPage());

        String outputPath = "build/round6-test.pdf";
        document.save(outputPath);
        document.close();

        System.out.println("Created PDF: " + outputPath);
    }
}