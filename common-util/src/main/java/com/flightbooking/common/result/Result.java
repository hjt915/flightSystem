package com.flightbooking.common.result;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结果封装类
 * 用于所有接口的标准化返回
 *
 * @param <T> 返回数据类型
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Data
@ApiModel("统一返回结果")
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 成功状态码
     */
    public static final Integer SUCCESS_CODE = 200;

    /**
     * 失败状态码
     */
    public static final Integer ERROR_CODE = 500;

    /**
     * 未登录状态码
     */
    public static final Integer UNAUTHORIZED_CODE = 401;

    /**
     * 无权限状态码
     */
    public static final Integer FORBIDDEN_CODE = 403;

    /**
     * 参数错误状态码
     */
    public static final Integer PARAM_ERROR_CODE = 400;

    @ApiModelProperty("状态码：200成功，500失败，401未登录，403无权限，400参数错误")
    private Integer code;

    @ApiModelProperty("返回消息")
    private String message;

    @ApiModelProperty("返回数据")
    private T data;

    @ApiModelProperty("时间戳")
    private Long timestamp;

    /**
     * 私有构造方法
     */
    private Result() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功返回结果
     *
     * @param <T> 数据类型
     * @return 成功结果
     */
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(SUCCESS_CODE);
        result.setMessage("操作成功");
        return result;
    }

    /**
     * 成功返回结果（带数据）
     *
     * @param data 返回数据
     * @param <T>  数据类型
     * @return 成功结果
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(SUCCESS_CODE);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    /**
     * 成功返回结果（带消息和数据）
     *
     * @param message 返回消息
     * @param data    返回数据
     * @param <T>     数据类型
     * @return 成功结果
     */
    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(SUCCESS_CODE);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    /**
     * 成功返回结果（带消息，无数据）
     *
     * @param message 返回消息
     * @return 成功结果
     */
    public static Result<Void> successMessage(String message) {
        Result<Void> result = new Result<>();
        result.setCode(SUCCESS_CODE);
        result.setMessage(message);
        return result;
    }

    /**
     * 失败返回结果
     *
     * @param <T> 数据类型
     * @return 失败结果
     */
    public static <T> Result<T> error() {
        Result<T> result = new Result<>();
        result.setCode(ERROR_CODE);
        result.setMessage("操作失败");
        return result;
    }

    /**
     * 失败返回结果（带消息）
     *
     * @param message 错误消息
     * @param <T>     数据类型
     * @return 失败结果
     */
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(ERROR_CODE);
        result.setMessage(message);
        return result;
    }

    /**
     * 失败返回结果（带状态码和消息）
     *
     * @param code    状态码
     * @param message 错误消息
     * @param <T>     数据类型
     * @return 失败结果
     */
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    /**
     * 未登录返回结果
     *
     * @param <T> 数据类型
     * @return 未登录结果
     */
    public static <T> Result<T> unauthorized() {
        Result<T> result = new Result<>();
        result.setCode(UNAUTHORIZED_CODE);
        result.setMessage("用户未登录，请先登录");
        return result;
    }

    /**
     * 判断是否成功
     *
     * @return true-成功，false-失败
     */
    public boolean isSuccess() {
        return SUCCESS_CODE.equals(this.code);
    }
}
