package com.srm.common.response;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * Paginated response wrapper.
 */
@Data
@NoArgsConstructor
public class PageResult<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private long total;
    private int page;
    private int limit;
    private List<T> records;

    public static <T> PageResult<T> of(long total, int page, int limit, List<T> records) {
        PageResult<T> result = new PageResult<>();
        result.total = total;
        result.page = page;
        result.limit = limit;
        result.records = records;
        return result;
    }
}
