package com.walnut.pojo.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author walnut
 * @Date 2025/8/4 21:17
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> {

    Long totalCount;
    Integer pageSize;
    Integer pageNo;
    Integer pageTotal;
    List<T> list;

}
