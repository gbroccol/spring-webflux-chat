package org.example.service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;

import lombok.RequiredArgsConstructor;
import org.example.domain.Document;
import org.example.domain.UserInfo;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InboundService {
    private final Map<Long, UserInfo> userInfoCache = new ConcurrentHashMap<>();
    // Множество для контроля уже запущенных задач по сбору данных, чтобы не запускать повторно
    private final Set<Long> inProgress = ConcurrentHashMap.newKeySet();

    private final NameService nameService;

    private final PhoneService phoneService;

    private final DocumentService documentService;

    /**
     * Если данные уже собраны – возвращаем их.
     */
    public UserInfo getCachedUserInfo(Long id) {
        return userInfoCache.get(id);
    }

    /**
     * Инициирует асинхронный сбор данных по пользователю, если такая задача ещё не запущена.
     */
    public void processUserInfo(Long id) {
        if (inProgress.contains(id)) {
            // Если сбор данных для данного id уже запущен – ничего не делаем
            return;
        }
        inProgress.add(id);

        // Запуск асинхронного сбора с использованием CompletableFuture
        CompletableFuture<String> fullNameFuture = nameService.getFullName(id);

        CompletableFuture<String> phoneFuture = CompletableFuture.supplyAsync(() -> phoneService.getPhoneNumber(id))
                .completeOnTimeout("Не удалось загрузить номер телефона", 3, TimeUnit.SECONDS);
        CompletableFuture<Document> documentFuture = CompletableFuture.supplyAsync(
                        () -> documentService.getDocument(id))
                .completeOnTimeout(new Document(), 10, TimeUnit.SECONDS)
                .exceptionally((ex) -> {
                    if (ex.getMessage().startsWith("TIMEOUT")) {
                        return documentService.getDocument(id);
                    }
                    return null;
                });

        CompletableFuture.allOf(fullNameFuture, phoneFuture, documentFuture).thenAccept(voidResult -> {
            try {
                String fullName = fullNameFuture.get();
                String phoneNumber = phoneFuture.get();
                Document doc = documentFuture.get();

                UserInfo userInfo = new UserInfo();
                userInfo.setId(id);
                userInfo.setFullName(fullName);
                userInfo.setPhoneNumber(phoneNumber);
                userInfo.setPassportSeries(doc.getSeries() == null ? "МВД недоступно" : doc.getSeries());
                userInfo.setPassportNumber(doc.getNumber() == null ? "" : doc.getNumber());

                // Сохраняем собранные данные в кэше
                userInfoCache.put(id, userInfo);
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            } finally {
                // Убираем id из множества inProgress, даже если произошла ошибка
                inProgress.remove(id);
            }
        });
    }
}
