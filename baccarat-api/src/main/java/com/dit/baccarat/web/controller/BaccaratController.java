package com.dit.baccarat.web.controller;

import com.dit.baccarat.dto.comm.GameParameter;
import com.dit.baccarat.dto.comm.v3.GameParameterV3;
import com.dit.baccarat.dto.comm.GameResult;
import com.dit.baccarat.dto.comm.v4.GameParameterV4;
import com.dit.baccarat.service.v1.BaccaratServiceV1;
import com.dit.baccarat.service.v2.BaccaratServiceV2;
import com.dit.baccarat.service.v3.BaccaratServiceV3;
import com.dit.baccarat.service.v4.BaccaratServiceV4;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    @PostMapping("/v1/baccarat/play")
    public ResponseEntity<GameResult> dealCardsV1(@RequestBody GameParameter gameParameter) {
        log.info("Starting Baccarat Game V1 ... ...");

        GameResult result = baccaratServiceV1.play(gameParameter);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/v2/baccarat/play")
    public ResponseEntity<GameResult> dealCardsV2(@RequestBody GameParameter gameParameter) {
        log.info("Starting Baccarat Game V2 ... ...");

        GameResult result = baccaratServiceV2.play(gameParameter);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/v3/baccarat/play")
    public ResponseEntity<GameResult> dealCardsV3(@RequestBody GameParameterV3 gameParameter) {
        log.info("Starting Baccarat Game V3 ... ...");

        GameResult result = baccaratServiceV3.play(gameParameter);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/v4/baccarat/play")
    public ResponseEntity<GameResult> dealCardsV4(@RequestBody GameParameterV4 gameParameter) {
        log.info("Starting Baccarat Game V4 ... ...");

        GameResult result = baccaratServiceV4.play(gameParameter);
        return ResponseEntity.ok(result);
    }

}
