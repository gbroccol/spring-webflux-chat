package org.example.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Async
public class NameService {

    // Имитация хранилища ФИО по id пользователя
    private final Map<Long, String> nameData = new HashMap<>();

    public NameService() {
        // Предзаполнение данными для демонстрации
        nameData.put(1L, "Иванов Иван Иванович");
        nameData.put(2L, "Петров Пётр Петрович");
        nameData.put(3L, "Сидоров Сидор Сидорович");
    }

    public CompletableFuture<String> getFullName(Long id) {
        try {
            System.out.println(Thread.currentThread().getName());
            // Имитация длительной операции (например, обращение к БД)
            randomSleep();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return CompletableFuture.completedFuture(nameData.getOrDefault(id, "ФИО не найдено"));
    }

    private void randomSleep() throws InterruptedException {
        Random rnd = new Random();
        int i = rnd.nextInt(10);
        System.out.println(
                "Sleep by: " + i + "second" + "Tread: " + Thread.currentThread().getName());
        if (i < 4) {
            Thread.currentThread().interrupt();
        }
        Thread.sleep(i * 1000);
    }
}
