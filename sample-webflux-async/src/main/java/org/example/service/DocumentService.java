package org.example.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import org.example.domain.Document;
import org.springframework.stereotype.Service;

@Service
public class DocumentService {

    // Имитация хранилища паспортных данных по id пользователя
    private final Map<Long, Document> documentData = new HashMap<>();

    public DocumentService() {
        documentData.put(1L, new Document("4500", "123456"));
        documentData.put(2L, new Document("4600", "654321"));
        documentData.put(3L, new Document("4700", "112233"));
    }

    public Document getDocument(Long id) {
        try {
            // Имитация задержки
            System.out.println(Thread.currentThread().getName());
            randomSleep();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return documentData.getOrDefault(id, new Document("Неизвестно", "Неизвестно"));
    }

    private void randomSleep() throws InterruptedException {
        Random rnd = new Random();
        int i = rnd.nextInt(10);
        System.out.println(
                "Sleep by: " + i + "second" + "Tread: " + Thread.currentThread().getName());
        if (i < 4) {
            throw new RuntimeException("TIMEOUT " + i);
        }
        Thread.sleep(i * 1000);
    }
}
