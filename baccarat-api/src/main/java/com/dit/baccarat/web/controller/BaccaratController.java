package com.dit.baccarat.web.controller;

import com.dit.baccarat.dto.comm.GameParameter;
import com.dit.baccarat.dto.comm.v3.GameParameterV3;
import com.dit.baccarat.dto.comm.GameResult;
import com.dit.baccarat.dto.comm.v4.GameParameterV4;
import com.dit.baccarat.dto.comm.v6.GameParameterV6;
import com.dit.baccarat.service.GameResultService;
import com.dit.baccarat.service.v5.BaccaratServiceV5;
import com.dit.baccarat.service.v1.BaccaratServiceV1;
import com.dit.baccarat.service.v2.BaccaratServiceV2;
import com.dit.baccarat.service.v3.BaccaratServiceV3;
import com.dit.baccarat.service.v4.BaccaratServiceV4;
import com.dit.baccarat.service.v6.BaccaratServiceV6;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@Slf4j
@CrossOrigin
@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
public class BaccaratController {

    private final BaccaratServiceV1 baccaratServiceV1;
    private final BaccaratServiceV2 baccaratServiceV2;
    private final BaccaratServiceV3 baccaratServiceV3;
    private final BaccaratServiceV4 baccaratServiceV4;
    private final BaccaratServiceV5 baccaratServiceV5;
    private final BaccaratServiceV6 baccaratServiceV6;

    private final GameResultService gameResultService;

    @PostMapping("/v1/baccarat/play")
    public ResponseEntity<List<GameResult>> dealCardsV1(@RequestBody GameParameter gameParameter) {
        log.info("Starting Baccarat Game V1 ... ...");

        List<GameResult> result = baccaratServiceV1.play(gameParameter);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/v2/baccarat/play")
    public ResponseEntity<List<GameResult>> dealCardsV2(@RequestBody GameParameter gameParameter) {
        log.info("Starting Baccarat Game V2 ... ...");

        List<GameResult> result = baccaratServiceV2.play(gameParameter);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/v3/baccarat/play")
    public ResponseEntity<List<GameResult>> dealCardsV3(@RequestBody GameParameterV3 gameParameter) {
        log.info("Starting Baccarat Game V3 ... ...");

        List<GameResult> result = baccaratServiceV3.play(gameParameter);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/v4/baccarat/play")
    public ResponseEntity<List<GameResult>> dealCardsV4(@RequestBody GameParameterV4 gameParameter) {
        log.info("Starting Baccarat Game V4 ... ...");

        List<GameResult> result = baccaratServiceV4.play(gameParameter);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/v5/baccarat/play")
    public ResponseEntity<List<GameResult>> dealCardsV5(@RequestBody GameParameter gameParameter) {
        log.info("Starting Baccarat Game V5 ... ...");

        List<GameResult> result = baccaratServiceV5.play(gameParameter);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/v6/baccarat/play")
    public ResponseEntity<List<GameResult>> dealCardsV6(@RequestBody GameParameterV6 gameParameter) {
        log.info("Starting Baccarat Game V6 ... ...");

        List<GameResult> result = baccaratServiceV6.play(gameParameter);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/max-playerbalance-lost/{algorithm}")
    public ResponseEntity<List<GameResult>> findMaxPlayerBalanceLost(@PathVariable("algorithm") String algorithm) {
        log.info("Find game result with the max player balance lost ... ...");
        GameResult gameResult = gameResultService.findMaxPlayerBalanceLost(algorithm);
        return ResponseEntity.ok(Arrays.asList(gameResult));
    }
}
