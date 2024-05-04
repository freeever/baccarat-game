package com.dit.baccarat.service.v1;

import com.dit.baccarat.comm.ResultEnum;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ServiceV1TestingData {

    public static final List<ResultEnum> TEST_WINNERS_1 = new ArrayList<>(Arrays.asList(
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER
    ));

    public static final List<ResultEnum> TEST_WINNERS_2 = new ArrayList<>(Arrays.asList(
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER,ResultEnum.BANKER,ResultEnum.BANKER,ResultEnum.BANKER,ResultEnum.BANKER,ResultEnum.BANKER,ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER
    ));

    /**
     *  1, 0, 1, 0
     *     0, 1, 0
     *     0
     */
    public static final List<ResultEnum> TEST_ACTUAL_INDEX = new ArrayList<>(Arrays.asList(
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER
    ));

    /**
     * For betting on PLAYER. Testing #14
     *  #1   #2   #3   #4   #5   #6   #7   #8   #9   #10  #11  #12  #13  #14  #15  #16  #17  #18
     *  1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0
     *  10   12   12   14   14   16   16   18   18   21   21   24   24   21   21   21   21   24
     *            14        16   16   18   18   21                       21   24
     *                           16        18                                 24
     *                                     18                                 21
     *                                     18                                 21
     *                                     18
     *
     */
    public static final List<ResultEnum> TEST_CONSEQUENT_WINS = new ArrayList<>(Arrays.asList(
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER
                                                                                             ));

    public static final List<Double> TEST_CONSEQUENT_WINS_VALUES = new ArrayList(Arrays.asList(
            10.0,
            12.0,
            12.0, 14.0,
            14.0,
            14.0, 16.0,
            16.0, 16.0, 16.0,
            16.0, 18.0,
            18.0, 18.0, 18.0, 18.0, 18.0, 18.0,
            18.0, 21.0,
            21.0,
            21.0,
            24.0,
            24.0,
            21.0, 21.0,
            21.0, 24.0, 24.0, 21.0, 21.0,
            21.0,
            21.0,
            24.0
    ));

    /**
     * Testing consequent 3 or more WINs at the beginning bets, which goes back BEYOND the 1st bet.
     * E.g. For betting on PLAYER. Testing the column #4
     *
     * #1
     * 0    1    0    1
     * 10   10   10   10
     * 10   12        12
     *      12        12
     *                10
     */
    public static final List<ResultEnum> TEST_CONSEQUENT_WINS_AT_BEGINNING = new ArrayList<>(Arrays.asList(
            ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER
    ));

    public static final List<Double> TEST_CONSEQUENT_WINS_AT_BEGINNING_VALUES = new ArrayList(Arrays.asList(
            10.0, 10.0,
            10.0, 12.0, 12.0,
            10.0,
            10.0, 12.0, 12.0, 10.0
    ));

    /**
     * Testing consequent 3 or more WINs at the beginning bets, which goes back BEYOND the 1st bet.
     * E.g. For betting on PLAYER. Testing the last row of column #12.0, and the 1st row of #13
     *
     * #1   #2   #3   #4   #5   #6   #7   #8   #9   #10  #11  #12  #13
     * 0    1    0    1    0    1    0    1    0    1    0    1    0
     * 10   10   10   10   10   10   12   12   10   10   10   10   12
     * 10   12        12   10                            10   12
     * 10   12        12   10                            10   12
     *                10                                      10
     */
    public static final List<ResultEnum> TEST_CONSEQUENT_WINS_01_GROUP = new ArrayList<>(Arrays.asList(
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER,  // #4
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER,
            ResultEnum.PLAYER,
            ResultEnum.BANKER, ResultEnum.BANKER, ResultEnum.BANKER,                     // #11
            ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER, ResultEnum.PLAYER,
            ResultEnum.BANKER
    ));

    public static final List<Double> TEST_CONSEQUENT_WINS_01_GROUP_VALUES = new ArrayList(Arrays.asList(
            10.0, 10.0, 10.0,
            10.0, 12.0, 12.0,
            10.0,   // index = 6
            10.0, 12.0, 12.0, 10.0,     // index = 10
            10.0, 10.0, 10.0,
            10.0,
            12.0,   // index = 15
            12.0,
            10.0,
            10.0,
            10.0, 10.0, 10.0,         // index = 21
            10.0, 12.0, 12.0, 10.0,     // index = 25
            12.0
    ));

}
