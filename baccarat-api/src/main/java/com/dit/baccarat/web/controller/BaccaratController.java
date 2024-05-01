package com.dit.baccarat.web.controller;

import com.dit.baccarat.comm.Constants;
import com.dit.baccarat.dto.GameResult;
import com.dit.baccarat.service.BaccaratService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@CrossOrigin
@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
public class BaccaratController {

    private final BaccaratService baccaratService;

    @GetMapping("/deal/{numberOfShoes}")
    public ResponseEntity<GameResult> dealCards(@PathVariable(required = false) Integer numberOfShoes) {
        numberOfShoes = numberOfShoes == null ? Constants.DEFAULT_SHOES : numberOfShoes; // Default to 8 decks if not specified
        log.info("Dealing {} decks of cards", Constants.DECKS_PER_SHOE * numberOfShoes);

        GameResult result = baccaratService.play(numberOfShoes);
        return ResponseEntity.ok(result);
    }
}
