package org.lilyana.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.lilyana.infrastructure.dao.po.GroupBuyDiscount;

import java.util.List;

@Mapper
public interface IGroupBuyDiscountDao {

    List<GroupBuyDiscount> queryGroupBuyDiscountList();

    GroupBuyDiscount queryGroupBuyActivityDiscountByDiscountId(String discountId);
}
