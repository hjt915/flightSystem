package com.flightbooking.common.result;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 分页返回结果封装类
 * 用于分页查询的统一返回格式
 *
 * @param <T> 列表数据类型
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Data
@ApiModel("分页返回结果")
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("当前页码")
    private Long current;

    @ApiModelProperty("每页大小")
    private Long size;

    @ApiModelProperty("总记录数")
    private Long total;

    @ApiModelProperty("总页数")
    private Long pages;

    @ApiModelProperty("数据列表")
    private List<T> records;

    @ApiModelProperty("是否有下一页")
    private Boolean hasNext;

    @ApiModelProperty("是否有上一页")
    private Boolean hasPrevious;

    /**
     * 私有构造方法
     */
    private PageResult() {
    }

    /**
     * 构建分页结果
     *
     * @param current  当前页
     * @param size     每页大小
     * @param total    总记录数
     * @param pages    总页数
     * @param records  数据列表
     * @param hasNext  是否有下一页
     * @param hasPrev  是否有上一页
     * @param <T>      数据类型
     * @return 分页结果
     */
    public static <T> PageResult<T> build(Long current, Long size, Long total, Long pages,
                                          List<T> records, Boolean hasNext, Boolean hasPrev) {
        PageResult<T> result = new PageResult<>();
        result.setCurrent(current);
        result.setSize(size);
        result.setTotal(total);
        result.setPages(pages);
        result.setRecords(records);
        result.setHasNext(hasNext);
        result.setHasPrevious(hasPrev);
        return result;
    }

    /**
     * 从MyBatis-Plus的Page对象构建
     *
     * @param page MyBatis-Plus分页对象
     * @param <T>  数据类型
     * @return 分页结果
     */
    public static <T> PageResult<T> fromMyBatisPage(com.baomidou.mybatisplus.core.metadata.IPage<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setCurrent(page.getCurrent());
        result.setSize(page.getSize());
        result.setTotal(page.getTotal());
        result.setPages(page.getPages());
        result.setRecords(page.getRecords());
        result.setHasNext(page.getCurrent() < page.getPages());
        result.setHasPrevious(page.getCurrent() > 1);
        return result;
    }
}
