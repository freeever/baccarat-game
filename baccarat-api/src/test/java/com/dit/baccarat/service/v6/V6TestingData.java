package com.dit.baccarat.service.v6;

import com.dit.baccarat.comm.ResultEnum;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public interface V6TestingData {

    List<ResultEnum> TEST_MANUAL_1 = new ArrayList<>(Arrays.asList(
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,   // #5
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,   // #10
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,   // #15
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,     // #20
            ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,   // #25
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER
    ));

    /**
     * For betting on PLAYER. Testing
     *  #1   #2   #3   #4   #5   #6   #7   #8   #9   #10  #11  #12  #13  #14  #15  #16  #17  #18  #19  #20  #21  #22  #23  #24  #25  #26  #27  #28  #29  #30  #31  #32  #33
     *  1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1
     *  10   10   31   12   45   35   71   70   116  48   95   10   21   10   61   52   63   62   104  42   247  10   11   10   11   10   21   10   11   10   21   10   31
     *  10   11        23        47        93   105            11   10   11                  83   93   83   207                      11             10   11        11
     *       21        34        59                                      21                            124  207                                                    21
     *                                                                   31                            165  10
     *                                                                   41                            206  10
     *                                                                   51                                 10
     *
     *
     *
     */
    List<Double> TEST_MANUAL_1_VALUES = new ArrayList(Arrays.asList(
            10.0, 10.0,
            10.0, 11.0, 21.0,
            31.0,
            12.0, 23.0, 34.0,
            45.0,                                           // #5
            35.0, 47.0, 59.0,
            71.0,
            70.0, 93.0,
            116.0, 105.0,
            48.0,                                           // #10
            95.0,
            10.0, 11.0,
            21.0, 10.0,
            10.0, 11.0, 21.0, 31.0, 41.0, 51.0,
            61.0,                                           // #15
            52.0,
            63.0,
            62.0, 83.0,
            104.0, 93.0,
            42.0, 83.0, 124.0, 165.0, 206.0,                // #20
            247.0, 207.0, 207.0, 10.0, 10.0, 10.0,
            10.0,
            11.0,
            10.0,
            11.0,                                           // #25
            10.0, 11.0,
            21.0,
            10.0,
            11.0, 10.0,
            10.0, 11.0,                                     // 30
            21.0,
            10.0, 11.0, 21.0,
            31.0
    ));

    /**
     * For betting on PLAYER. Testing. Maximum of 3 consecutive LOSTs
     *  #1   #2   #3   #4   #5   #6   #7   #8   #9   #10  #11  #12  #13  #14  #15  #16  #17  #18  #19  #20  #21  #22  #23  #24  #25  #26  #27  #28  #29  #30  #31  #32  #33
     *  1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1
     *  10   10   31   12   45   35   71   70   116  48   95   10   21   10   0    31   41   32   54   10   0    10   11   10   11   10   21   10   11   10   21   10   31
     *  10   11        23        47        93   105            11   10   11                  43   53   11   31                       11             10   11        11
     *       21        34        59                                      21                            21   12                                                     21
     *                                                                   0                             0    10
     *                                                                   0                             0    10
     *                                                                   0                                  10
     *
     *
     *
     */
    List<Double> TEST_MANUAL_2_MAX_3_LOSTS_VALUES = new ArrayList(Arrays.asList(
            10.0, 10.0,
            10.0, 11.0, 21.0,
            31.0,
            12.0, 23.0, 34.0,
            45.0,                                          // #5  -- #10
            35.0, 47.0, 59.0,
            71.0,
            70.0, 93.0,
            116.0, 105.0,
            48.0,                                          // #10  -- #19
            95.0,
            10.0, 11.0,
            21.0, 10.0,
            10.0, 11.0, 21.0, 0.0, 0.0, 0.0,
            0.0,                                           // #15  -- #31
            31.0,
            41.0,
            32.0, 43.0,
            54.0, 53.0,
            10.0, 11.0, 21.0, 0.0, 0.0,                    // #20  -- #42
            0.0, 31.0, 12.0, 10.0, 10.0, 10.0,
            10.0,
            11.00,
            10.0,
            11.0,                                          // #25
            10.0, 11.0,
            21.0,
            10.0,
            11.0, 10.0,
            10.0, 11.0,                                    // 30
            21.0,
            10.0, 11.0, 21.0,
            31.0
    ));

    /** Test data for one Won cancels 3 LOST */
    List<ResultEnum> TEST_MANUAL_2 = new ArrayList<>(Arrays.asList(
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER
    ));

    List<Double> TEST_MANUAL_2_VALUES = new ArrayList(Arrays.asList(
            5.0, 6.0, 11.0, 22.0,
            0.0,
            38.0, 65.0, 108.0,
            178.0, 66.0,
            12.0,
            23.0, 5.0, 5.0
    ));
}
