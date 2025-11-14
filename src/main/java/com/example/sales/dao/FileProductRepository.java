package com.example.sales.dao;

import com.example.sales.model.Product;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileProductRepository {

    private final Path dataDir;
    private final ObjectMapper mapper = new ObjectMapper();

    public FileProductRepository(String dir) throws IOException {
        this.dataDir = Paths.get(dir);
        if (!Files.exists(dataDir)) {
            Files.createDirectories(dataDir);
        }
    }

    // TXT (CSV)
    public void saveAsText(List<Product> products) throws IOException {
        Path file = dataDir.resolve("products.txt");
        try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (Product p : products) {
                w.write(p.getId() + ";" + p.getName() + ";" +
                        p.getPrice() + ";" + p.getQuantity());
                w.newLine();
            }
        }
    }
}