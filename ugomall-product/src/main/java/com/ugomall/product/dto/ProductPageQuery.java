package com.ugomall.product.dto;

import com.ugomall.common.page.PageQuery;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductPageQuery extends PageQuery {

    @Override
    @Min(value = 1, message = "pageNum must be greater than or equal to 1")
    public long getPageNum() {
        return super.getPageNum();
    }

    @Override
    @Min(value = 1, message = "pageSize must be greater than or equal to 1")
    @Max(value = 100, message = "pageSize must be less than or equal to 100")
    public long getPageSize() {
        return super.getPageSize();
    }
}
