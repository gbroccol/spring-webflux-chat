package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.domain.UserInfo;
import org.example.service.InboundService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserInfoController {

    private final InboundService inboundService;

    /**
     * GET /user/{id}
     * При первом запросе возвращает статус 203 и сообщение,
     * а после завершения асинхронного сбора данных – 200 с информацией.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<?>> getUserInfoById(@PathVariable Long id) {
        // Пытаемся получить готовые данные
        UserInfo userInfo = inboundService.getCachedUserInfo(id);
        if (userInfo != null) {
            // Если данные уже собраны, возвращаем их
            return Mono.just(ResponseEntity.ok(userInfo));
        } else {
            // Если данных ещё нет, инициируем сбор (если не запущен) и возвращаем 203
            inboundService.processUserInfo(id);
            return Mono.just(ResponseEntity.status(HttpStatus.NON_AUTHORITATIVE_INFORMATION)
                    .body("Идёт получение информации, повторите запрос через несколько секунд"));
        }
    }
}
