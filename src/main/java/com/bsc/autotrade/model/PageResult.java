package com.bsc.autotrade.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Setter
@Getter
@ToString
@Builder
public class PageResult<T> {
    private List<T> items;
    private int page;
    private int size;
    private long total;

    public int getTotalPages() {
        if (size <= 0) return 0;
        return (int) ((total + size - 1) / size); // ceil(total/size)
    }

    public boolean getHasNext() {
        return page < getTotalPages();
    }

    public boolean isHasNext() {
        return getHasNext();
    }

    public boolean getHasPrev() {
        return page > 1;
    }

    public boolean isHasPrev() {
        return getHasPrev();
    }
}
