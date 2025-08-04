package org.example.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import org.springframework.stereotype.Service;

@Service
public class PhoneService {

    // Имитация хранилища телефонных номеров по id пользователя
    private final Map<Long, String> phoneData = new HashMap<>();

    public PhoneService() {
        phoneData.put(1L, "+7-900-111-22-33");
        phoneData.put(2L, "+7-900-222-33-44");
        phoneData.put(3L, "+7-900-333-44-55");
    }

    public String getPhoneNumber(Long id) {
        try {
            // Имитация задержки
            System.out.println(Thread.currentThread().getName());

            randomSleep();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return phoneData.getOrDefault(id, "Неизвестный номер");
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
