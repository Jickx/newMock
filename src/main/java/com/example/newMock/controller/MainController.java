package com.example.newMock.controller;

import com.example.newMock.model.RequestDTO;
import com.example.newMock.model.ResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.ThreadLocalRandom;

@RestController
public class MainController {

    private static final Logger log = LoggerFactory.getLogger(MainController.class);

    private final ObjectMapper mapper = new ObjectMapper();

    @PostMapping(
            value = "/info/postBalances",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> postBalances(@RequestBody RequestDTO requestDTO) {

        try {
            long delay = ThreadLocalRandom.current().nextLong(1000, 2001);
            Thread.sleep(delay);
            log.info("Задержка ответа: {} мс", delay);

            String clientId = requestDTO.getClientId();
            char firstDigit = clientId.charAt(0);
            String rqUID = requestDTO.getRqUID();
            BigDecimal maxLimit;
            String currency;

            if (firstDigit == '8') {
                currency = "US";
                maxLimit = new BigDecimal("2000.00");
            } else if (firstDigit == '9') {
                currency = "EU";
                maxLimit = new BigDecimal("1000.00");
            } else {
                currency = "RUB";
                maxLimit = new BigDecimal("10000.00");
            }

            BigDecimal balance = BigDecimal
                    .valueOf(ThreadLocalRandom.current().nextDouble(0, maxLimit.doubleValue()))
                    .setScale(2, RoundingMode.HALF_UP);

            ResponseDTO responseDTO = new ResponseDTO();
            responseDTO.setRqUID(rqUID);
            responseDTO.setClientId(clientId);
            responseDTO.setAccount(requestDTO.getAccount());
            responseDTO.setCurrency(currency);
            responseDTO.setBalance(balance);
            responseDTO.setMaxLimit(maxLimit);

            log.info("\n ************** RequestDTO **************\n"
                    + mapper.writerWithDefaultPrettyPrinter().writeValueAsString(requestDTO));
            log.info("\n ************** ResponseDTO **************\n"
                    + mapper.writerWithDefaultPrettyPrinter().writeValueAsString(responseDTO));

            return ResponseEntity.ok(responseDTO);

        } catch (Exception e) {
            log.error("Ошибка обработки запроса", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}