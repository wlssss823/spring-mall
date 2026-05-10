package com.ruangong234.mall.common;

public class ResponseResult {

    private int code;
    private String message;
    private Object data;

    private static final String DEFAULT_SUCCESS_MESSAGE = "SUCCESS";
    private static final String DEFAULT_FAIL_MESSAGE = "FAIL";
    private static final int DEFAULT_SUCCESS_CODE = 200;
    private static final int DEFAULT_FAIL_CODE = 500;

    public static ResponseResult success() {
        ResponseResult responseResult = new ResponseResult();
        responseResult.setResultCode(DEFAULT_SUCCESS_CODE);
        responseResult.setMessage(DEFAULT_SUCCESS_MESSAGE);
        return responseResult;
    }

    public static ResponseResult success(Object data) {
        ResponseResult responseResult = new ResponseResult();
        responseResult.setResultCode(DEFAULT_SUCCESS_CODE);
        responseResult.setMessage(DEFAULT_SUCCESS_MESSAGE);
        responseResult.setData(data);
        return responseResult;
    }

    public static ResponseResult success(Object data, String message) {
        ResponseResult responseResult = new ResponseResult();
        responseResult.setResultCode(DEFAULT_SUCCESS_CODE);
        responseResult.setData(data);
        responseResult.setMessage(message);
        return responseResult;
    }

    public static ResponseResult fail(){
        ResponseResult responseResult = new ResponseResult();
        responseResult.setResultCode(DEFAULT_FAIL_CODE);
        responseResult.setMessage(DEFAULT_FAIL_MESSAGE);
        return responseResult;
    }

    public static ResponseResult fail(String message) {
        ResponseResult responseResult = new ResponseResult();
        responseResult.setResultCode(DEFAULT_FAIL_CODE);
        if (message.isEmpty()) {
            responseResult.setMessage(DEFAULT_FAIL_MESSAGE);
        } else {
            responseResult.setMessage(message);
        }
        return responseResult;
    }

    public static ResponseResult fail(int code, String message) {
        ResponseResult responseResult = new ResponseResult();
        responseResult.setResultCode(code);
        responseResult.setMessage(message);
        return responseResult;
    }

    public int getCode() {
        return code;
    }

    public void setResultCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}