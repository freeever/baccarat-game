package com.dit.baccarat.web.controller;

import com.dit.baccarat.comm.Constants;
import com.dit.baccarat.dto.GameParameter;
import com.dit.baccarat.dto.GameResult;
import com.dit.baccarat.service.BaccaratService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.dit.baccarat.comm.Constants.DEFAULT_SHOES;

@Slf4j
@CrossOrigin
@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
public class BaccaratController {

    private final BaccaratService baccaratService;

    @PostMapping("/baccarat/play")
    public ResponseEntity<GameResult> dealCards(@RequestBody GameParameter gameParameter) {
        log.info("Starting Baccarat Game ... ...");

        GameResult result = baccaratService.play(gameParameter);
        return ResponseEntity.ok(result);
    }
}
