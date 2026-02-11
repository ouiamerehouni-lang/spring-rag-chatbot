package com.s3.genai.chatbot.ui;

import com.s3.genai.chatbot.service.ChatService;
import com.s3.genai.chatbot.service.DocumentService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.listbox.MultiSelectListBox;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.messages.MessageListItem;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.router.Route;
import org.springframework.core.io.InputStreamResource;

import java.io.InputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

// Main View
@Route("")
public class MainView extends VerticalLayout {

    private final DocumentService documentService;
    private final ChatService chatService;
    private String chatId; // Not final to allow reset

    private final MultiSelectListBox<String> fileSelector = new MultiSelectListBox<>();
    private final MessageList messageList = new MessageList();
    private final List<String> uploadedFiles = new ArrayList<>();

    public MainView(DocumentService documentService, ChatService chatService) {
        this.documentService = documentService;
        this.chatService = chatService;
        this.chatId = UUID.randomUUID().toString();

        setSizeFull();
        setAlignItems(Alignment.CENTER);

        // Header
        add(new H1("Spring RAG Chatbot"));

        // File Upload
        MultiFileMemoryBuffer buffer = new MultiFileMemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.addSucceededListener(event -> {
            String fileName = event.getFileName();
            InputStream inputStream = buffer.getInputStream(fileName);
            documentService.ingest(new InputStreamResource(inputStream), fileName);
            uploadedFiles.add(fileName);
            fileSelector.setItems(uploadedFiles);
        });

        // Document Selection
        fileSelector.setItems(uploadedFiles);
        
        // Chat Area
        messageList.setSizeFull();
        
        // Input Area
        MessageInput input = new MessageInput();
        input.addSubmitListener(event -> {
            String text = event.getValue();
            Set<String> selected = fileSelector.getSelectedItems();
            
            // User Message
            MessageListItem userItem = new MessageListItem(text, Instant.now(), "User");
            List<MessageListItem> items = new ArrayList<>(messageList.getItems());
            items.add(userItem);
            messageList.setItems(items);
            
            // Assistant Response
            String response = chatService.chat(chatId, text, selected);
            MessageListItem botItem = new MessageListItem(response, Instant.now(), "Assistant");
            items.add(botItem);
            messageList.setItems(items);
        });

        // Clear History
        Button clearButton = new Button("Clear History", e -> {
            this.chatId = UUID.randomUUID().toString();
            messageList.setItems(new ArrayList<>());
        });

        // Layout
        HorizontalLayout controls = new HorizontalLayout(upload, fileSelector, clearButton);
        controls.setWidthFull();
        controls.setAlignItems(Alignment.BASELINE);
        
        add(controls, messageList, input);
        expand(messageList);
    }
}
