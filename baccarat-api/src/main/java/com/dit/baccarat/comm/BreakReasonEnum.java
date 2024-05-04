package com.dit.baccarat.comm;

public enum BreakReasonEnum {
    REACHED_BREAK_AMOUNT("BAmount"), REACHED_MAX_WIN_LOOSE_PAIRS("BPair"), REACHED_BREAK_BALANCE("BBalance");

    private String code;

    BreakReasonEnum(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
