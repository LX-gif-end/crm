package com.crm.mapper;

import com.crm.entity.Product;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author crm
 * @since 2025-10-12
 */
public interface ProductMapper extends BaseMapper<Product> {
    /**
     * 更新商品库存和销量
     */
    @Update("UPDATE t_product SET stock = stock - #{count}, sales = sales + #{count} WHERE id = #{id} AND stock >= #{count}")
    int updateStockAndSales(@Param("id") Integer id, @Param("count") Integer count);

    /**
     * 恢复商品库存
     */
    @Update("UPDATE t_product SET stock = stock + #{count}, sales = sales - #{count} WHERE id = #{id} AND sales >= #{count}")
    int restoreStock(@Param("id") Integer id, @Param("count") Integer count);

}
