package com.ugomall.common.page;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 分页请求基础参数。所有需要分页的查询 DTO 都建议继承本类。
 */
@Data
public class PageQuery implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 当前页,从 1 开始 */
    private long pageNum = 1L;

    /** 每页大小,默认 10,最大 100(由 Service 层兜底校验) */
    private long pageSize = 10L;
}
