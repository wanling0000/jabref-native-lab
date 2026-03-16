package org.example;

import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.Query;

public class HelloWorld {
    public static void main(String[] args) throws Exception {
        System.out.println("Round5A Lucene parser test");

        StandardAnalyzer analyzer = new StandardAnalyzer();
        QueryParser parser = new QueryParser("content", analyzer);
        Query query = parser.parse("JabRef AND Lucene");

        System.out.println("Parsed query: " + query.toString());
    }
}