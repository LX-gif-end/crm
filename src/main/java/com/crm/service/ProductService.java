package com.crm.service;

import com.crm.common.result.PageResult;
import com.crm.entity.Product;
import com.baomidou.mybatisplus.extension.service.IService;
import com.crm.query.ProductQuery;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author crm
 * @since 2025-10-12
 */
public interface ProductService extends IService<Product> {
    /**
     * 商品列表-分页
     *
     * @param query 查询参数
     * @return 分页结果
     */
    PageResult<Product> getPage(ProductQuery query);
    /**
     * 保存或更新商品
     *
     * @param product 商品信息
     */

    void saveOrEdit(Product product);
    /**
     * 批量更新商品状态
     */
    void batchUpdateProductStatus();
}
