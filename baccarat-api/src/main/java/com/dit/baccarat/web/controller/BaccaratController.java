package com.dit.baccarat.web.controller;

import com.dit.baccarat.dto.GameResult;
import com.dit.baccarat.dto.ResultEnum;
import com.dit.baccarat.service.BaccaratService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@CrossOrigin
@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
public class BaccaratController {

    private final BaccaratService baccaratService;

    @GetMapping("/deal/{betType}/{numberOfDecks}")
    public ResponseEntity<List<GameResult>> dealCards(@PathVariable ResultEnum betType,
                                                      @PathVariable(required = false) Integer numberOfDecks) {
        numberOfDecks = numberOfDecks == null ? 8 : numberOfDecks; // Default to 8 decks if not specified
        log.info("Dealing {} decks of cards", numberOfDecks);

        List<GameResult> results = baccaratService.dealCards(betType, numberOfDecks);
        return ResponseEntity.ok(results);
    }
}
