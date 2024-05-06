package com.dit.baccarat.service.v4;

import com.dit.baccarat.comm.ResultEnum;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public interface V4TestingData {

    List<ResultEnum> TEST_MANUAL_1 = new ArrayList<>(Arrays.asList(
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,    // #5
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,   // #10
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,     // #15
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,    // #20
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,    // #25
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER
    ));

    /**
     * For betting on PLAYER. Testing #14
     *  #1   #2   #3   #4   #5   #6   #7   #8   #9   #10  #11  #12  #13  #14  #15  #16  #17  #18  #19  #20  #21  #22  #23  #24  #25  #26  #27  #28
     *  1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0
     *  10   20   21   20   21   20   24   20   24   41   44   41   44   20   24   20   24   20   24   48   51  48    59   48   59   99   93   45
     *  20                       21   48   21                       41   21        21   48   21                 51    72   51        93   186
     *                           24   48   24                       20             24   41   24                            59        93   150
     *                           24   45                            20             24        24                                      93   72
     *                           24   20                            20             24        24
     *                           24   20                            20                       24
     *                           24   20                            20
     *                           24                                 20
     *                                                              20
     */
    List<Double> TEST_MANUAL_1_VALUES = new ArrayList(Arrays.asList(
            10.0, 20.0,
            20.0,
            21.0,
            20.0,
            21.0,                                            // #5
            20.0, 21.0, 24.0, 24.0, 24.0, 24.0, 24.0, 24.0,
            24.0, 48.0, 48.0, 45.0, 20.0, 20.0, 20.0,
            20.0, 21.0, 24.0,
            24.0,
            41.0,                                           // #10
            44.0,
            41.0,
            44.0, 41.0, 20.0, 20.0, 20.0, 20.0, 20.0, 20.0, 20.0,
            20.0, 21.0,
            24.0,                                           // #15
            20.0, 21.0, 24.0, 24.0, 24.0,
            24.0, 48.0, 41.0,
            20.0, 21.0, 24.0, 24.0, 24.0, 24.0,
            24.0,
            48.0,                                           // #20
            51.0,
            48.0, 51.0,
            59.0, 72.0,
            48.0, 51.0, 59.0,
            59.0,                                           // #25
            99.0, 93.0, 93.0, 93.0,
            93.0, 186.0, 150.0, 72.0,
            45.0
    ));
}
