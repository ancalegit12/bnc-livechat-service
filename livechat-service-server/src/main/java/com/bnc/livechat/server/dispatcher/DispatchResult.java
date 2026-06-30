package com.bnc.livechat.server.dispatcher;


public class DispatchResult {
    private Boolean successFlag = true;
    private String errorCode = "0";

    public static final DispatchResult SUCCESS = new DispatchResult(true, "0");
    public static final DispatchResult FAIL = new DispatchResult(false, "1");
    public DispatchResult() {
    }

    public DispatchResult(Boolean successFlag, String errorCode) {
        this.successFlag = successFlag;
        this.errorCode = errorCode;
    }

    public Boolean getSuccessFlag() {
        return successFlag;
    }

    public void setSuccessFlag(Boolean successFlag) {
        this.successFlag = successFlag;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
}
