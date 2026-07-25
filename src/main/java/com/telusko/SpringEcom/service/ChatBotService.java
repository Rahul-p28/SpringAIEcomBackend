package com.telusko.SpringEcom.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatBotService {
    @Autowired
    private ResourceLoader  resourceLoader;
    
    @Autowired
    private PgVectorStore pgVectorStore;

    @Autowired
    private ChatClient chatClient;

    public String getBotResponse(String userQuery) throws IOException {

        String prompt_Template = Files.readString(resourceLoader.getResource("classpath:prompts/chatbot-rag-prompt.st").getFile().toPath());

        String context =  fetchSemanticSearch(userQuery);

        Map<String,Object> map = new HashMap<>();
        map.put("context",context);
        map.put("userQuery",userQuery);

        PromptTemplate promptTemplate = PromptTemplate.builder()
                .template(prompt_Template)
                .variables(map)
                .build();

        return chatClient.prompt(promptTemplate.create()).call().content();
    }

    private String fetchSemanticSearch(String query) throws IOException {

        List<Document>documents = pgVectorStore.similaritySearch(SearchRequest.builder()
                        .query(query)
                        .topK(5)
                        .similarityThreshold(0.7f)
                .build());

        StringBuilder context = new StringBuilder();
        for (Document document : documents) {
            context.append(document.getFormattedContent()).append("\n");
        }
        return context.toString();
    }
}
