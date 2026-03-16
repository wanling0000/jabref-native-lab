package org.example;

import java.net.URI;
import java.net.http.HttpRequest;

import org.apache.hc.core5.http.HttpVersion;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

public class HelloWorld {
    public static void main(String[] args) throws Exception{
        System.out.println("Round4A HTTP/JSoup test");

        // java.net.http
        HttpRequest request = HttpRequest.newBuilder()
                                         .uri(new URI("https://example.com"))
                                         .GET()
                                         .build();
        System.out.println("JDK HttpRequest method: " + request.method());
        System.out.println("JDK HttpRequest host: " + request.uri().getHost());

        // Apache HttpCore
        System.out.println("HttpCore version constant: " + HttpVersion.HTTP_1_1);

        // jsoup
        String html = "<html><head><title>JabRef</title></head><body><p>Native Image</p></body></html>";
        Document doc = Jsoup.parse(html);
        System.out.println("Parsed title: " + doc.title());
        System.out.println("Paragraph text: " + doc.select("p").text());
    }
}