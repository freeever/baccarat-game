package com.dit.baccarat.service.v2;

import com.dit.baccarat.comm.ResultEnum;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ServieV2TestingData {

    public static final List<ResultEnum> TEST_MANUAL_1 = new ArrayList<>(Arrays.asList(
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

    /**
     * For betting on PLAYER
     *  #1   #2   #3   #4   #5   #6   #7   #8   #9   #10  #11  #12  #13  #14  #15  #16  #17  #18
     *  1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0    1    0
     *  10   10   10   10   12   10   16   10   24   16   18   18   18   18   21   10   10   10
     *            10        12   12   16   12   24                       18   21
     *                           14        14                                 14
     *                                     16                                 14
     *                                     18                                 10
     *                                     21
     *
     */
    public static final List<Double> TEST_MANUAL_1_VALUES = new ArrayList(Arrays.asList(
            10.0,
            10.0,
            10.0, 10.0,
            10.0,
            12.0, 12.0,
            10.0, 12.0, 14.0,
            16.0, 16.0,
            10.0, 12.0, 14.0, 16.0, 18.0, 21.0,
            24.0, 24.0,
            16.0,
            18.0,
            18.0,
            18.0,
            18.0, 18.0,
            21.0, 21.0, 14.0, 14.0, 10.0,
            10.0,
            10.0,
            10.0
    ));

}
