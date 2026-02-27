package com.news.recommend.pojo;

import lombok.Data;
import java.util.List;

@Data
public class PageBean<T> {
    private Long total;
    private List<T> rows;
}
