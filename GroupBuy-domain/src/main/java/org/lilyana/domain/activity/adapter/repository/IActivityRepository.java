package org.lilyana.domain.activity.adapter.repository;

import org.lilyana.domain.activity.model.valobj.GroupBuyActivityDiscountVO;
import org.lilyana.domain.activity.model.valobj.SkuVO;

public interface IActivityRepository {

    GroupBuyActivityDiscountVO queryGroupBuyActivityDiscountVO(String source, String channel);

    SkuVO querySkuByGoodsId(String goodsId);
}
