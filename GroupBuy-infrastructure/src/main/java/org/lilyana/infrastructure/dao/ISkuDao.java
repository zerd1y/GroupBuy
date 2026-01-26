package org.lilyana.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.lilyana.infrastructure.dao.po.Sku;

@Mapper
public interface ISkuDao {
    Sku querySkuByGoodsId(String goodsId);
}
