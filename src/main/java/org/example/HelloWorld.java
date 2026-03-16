package org.example;

import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.ByteBuffersDirectory;

public class HelloWorld {
    public static void main(String[] args) throws Exception {
        System.out.println("Round5 Lucene test");

        StandardAnalyzer analyzer = new StandardAnalyzer();
        ByteBuffersDirectory directory = new ByteBuffersDirectory();

        IndexWriterConfig config = new IndexWriterConfig(analyzer);
        IndexWriter writer = new IndexWriter(directory, config);

        Document doc = new Document();
        doc.add(new TextField("content", "JabRef native image Lucene test", Field.Store.YES));
        writer.addDocument(doc);
        writer.close();

        DirectoryReader reader = DirectoryReader.open(directory);
        IndexSearcher searcher = new IndexSearcher(reader);

        QueryParser parser = new QueryParser("content", analyzer);
        Query query = parser.parse("Lucene");

        TopDocs results = searcher.search(query, 10);

        System.out.println("Hits: " + results.totalHits.value());

        if (results.scoreDocs.length > 0) {
            var storedFields = searcher.storedFields();
            Document found = storedFields.document(results.scoreDocs[0].doc);
            System.out.println("Top document: " + found.get("content"));
        }

        reader.close();
        directory.close();
    }
}