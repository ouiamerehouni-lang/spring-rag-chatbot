package com.s3.genai.chatbot.service;

import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Document Ingestion Service
@Service
public class DocumentService {

    private final VectorStore vectorStore;

    public DocumentService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    // Ingest Document
    public void ingest(Resource resource, String filename) {
        TikaDocumentReader reader = new TikaDocumentReader(resource);
        var documents = reader.get();

        // Add Metadata
        documents.forEach(doc -> doc.getMetadata().putAll(Map.of(
            "filename", filename,
            "id", filename
        )));

        // Split Documents
        TokenTextSplitter splitter = new TokenTextSplitter();
        var splitDocuments = splitter.apply(documents);

        // Store Embeddings
        vectorStore.add(splitDocuments);
    }
}
