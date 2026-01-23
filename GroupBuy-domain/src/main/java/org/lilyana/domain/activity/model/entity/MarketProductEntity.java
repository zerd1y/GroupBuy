package org.lilyana.domain.activity.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 输入（MarketProductEntity）：
 *   └─ 最小化：只包含查询条件（4个字段）
 *      ├─ userId（用于权限判断）
 *      ├─ goodsId（定位商品）
 *      ├─ source（匹配来源）
 *      └─ channel（匹配渠道）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MarketProductEntity {

    /** 用户ID */
    private String userId;
    /** 商品ID */
    private String goodsId;
    /** 渠道 */
    private String source;
    /** 来源 */
    private String channel;

}
