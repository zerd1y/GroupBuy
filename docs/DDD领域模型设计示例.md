# DDD领域模型设计完整示例

## 📋 业务场景
**拼团活动营销试算**：用户查询商品时，系统计算该商品在拼团活动中的优惠价格。

---

## 🏗️ 完整的分层架构与对象流转

```
┌─────────────────────────────────────────────────────────────┐
│                    API层 (接口层)                            │
│  - Controller: 接收HTTP请求                                 │
│  - RequestDTO: 请求数据传输对象                             │
│  - ResponseDTO: 响应数据传输对象                            │
└───────────────────────┬─────────────────────────────────────┘
                        │ DTO → Entity 转换
┌───────────────────────▼─────────────────────────────────────┐
│                  Application层 (应用层)                    │
│  - ApplicationService: 编排领域服务                         │
│  - 负责：DTO ↔ Entity/VO 转换                              │
└───────────────────────┬─────────────────────────────────────┘
                        │ 调用领域服务
┌───────────────────────▼─────────────────────────────────────┐
│                  Domain层 (领域层) ⭐                       │
│  - Entity: 业务实体（有唯一标识）                           │
│  - VO: 值对象（无唯一标识，不可变）                         │
│  - Service: 领域服务（业务逻辑）                            │
│  - Repository接口: 仓储接口定义                              │
└───────────────────────┬─────────────────────────────────────┘
                        │ 调用仓储接口
┌───────────────────────▼─────────────────────────────────────┐
│            Infrastructure层 (基础设施层)                     │
│  - Repository实现: 实现仓储接口                              │
│  - PO: 持久化对象（对应数据库表）                           │
│  - DAO: 数据访问对象                                        │
│  - 负责：PO ↔ VO/Entity 转换                               │
└─────────────────────────────────────────────────────────────┘
```

---

## 📦 各层对象类型详解

### 1️⃣ API层 - DTO（Data Transfer Object）

**作用**：跨层数据传输，无业务语义，纯数据结构

#### RequestDTO - 请求对象
```java
package cn.bugstack.api.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 拼团活动试算请求DTO
 * 作用：接收前端HTTP请求参数
 */
@Data
public class GroupBuyTrialRequestDTO implements Serializable {
    
    /** 用户ID */
    private String userId;
    
    /** 商品ID */
    private String goodsId;
    
    /** 来源（如：APP、H5） */
    private String source;
    
    /** 渠道（如：IOS、Android、Web） */
    private String channel;
}
```

#### ResponseDTO - 响应对象
```java
package cn.bugstack.api.dto;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 拼团活动试算响应DTO
 * 作用：返回给前端的数据结构
 */
@Data
public class GroupBuyTrialResponseDTO implements Serializable {
    
    /** 商品ID */
    private String goodsId;
    
    /** 商品名称 */
    private String goodsName;
    
    /** 原始价格 */
    private BigDecimal originalPrice;
    
    /** 折扣价格 */
    private BigDecimal deductionPrice;
    
    /** 拼团目标数量 */
    private Integer targetCount;
    
    /** 拼团开始时间 */
    private Date startTime;
    
    /** 拼团结束时间 */
    private Date endTime;
    
    /** 是否可见拼团 */
    private Boolean isVisible;
    
    /** 是否可参与进团 */
    private Boolean isEnable;
}
```

---

### 2️⃣ Domain层 - Entity（实体对象）

**作用**：有唯一标识的业务实体，可变，有生命周期

```java
package cn.bugstack.domain.activity.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 营销商品实体对象
 * 特点：
 * 1. 有业务含义（用户+商品+渠道的组合）
 * 2. 虽然没有显式ID，但通过userId+goodsId+source+channel可以唯一标识
 * 3. 可变（可以修改状态）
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
    
    /** 来源 */
    private String source;
    
    /** 渠道 */
    private String channel;
}
```

```java
package cn.bugstack.domain.activity.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 试算结果实体对象
 * 特点：
 * 1. 表示一个业务计算结果
 * 2. 通过goodsId可以标识（虽然这里没有显式ID）
 * 3. 可变（计算结果可能变化）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TrialBalanceEntity {
    
    /** 商品ID */
    private String goodsId;
    
    /** 商品名称 */
    private String goodsName;
    
    /** 原始价格 */
    private BigDecimal originalPrice;
    
    /** 折扣价格 */
    private BigDecimal deductionPrice;
    
    /** 拼团目标数量 */
    private Integer targetCount;
    
    /** 拼团开始时间 */
    private Date startTime;
    
    /** 拼团结束时间 */
    private Date endTime;
    
    /** 是否可见拼团 */
    private Boolean isVisible;
    
    /** 是否可参与进团 */
    private Boolean isEnable;
}
```

---

### 3️⃣ Domain层 - VO（Value Object - 值对象）

**作用**：无唯一标识的领域概念，不可变，通过属性值判断相等

```java
package cn.bugstack.domain.activity.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * 商品信息值对象
 * 特点：
 * 1. 无唯一标识（没有ID）
 * 2. 不可变（只有getter，没有setter）
 * 3. 表示一个领域概念（商品信息）
 * 4. 通过goodsId+goodsName+originalPrice判断相等
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkuVO {
    
    /** 商品ID */
    private String goodsId;
    
    /** 商品名称 */
    private String goodsName;
    
    /** 原始价格 */
    private BigDecimal originalPrice;
    
    // 注意：没有setter方法，体现不可变性
}
```

```java
package cn.bugstack.domain.activity.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.Date;

/**
 * 拼团活动营销配置值对象
 * 特点：
 * 1. 封装拼团活动的完整配置信息
 * 2. 不可变（只有getter）
 * 3. 包含嵌套值对象GroupBuyDiscount
 * 4. 用于在领域层传递活动配置
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GroupBuyActivityDiscountVO {
    
    /** 活动ID */
    private Long activityId;
    
    /** 活动名称 */
    private String activityName;
    
    /** 来源 */
    private String source;
    
    /** 渠道 */
    private String channel;
    
    /** 商品ID */
    private String goodsId;
    
    /** 折扣配置（嵌套值对象） */
    private GroupBuyDiscount groupBuyDiscount;
    
    /** 拼团方式（0自动成团、1达成目标拼团） */
    private Integer groupType;
    
    /** 拼团次数限制 */
    private Integer takeLimitCount;
    
    /** 拼团目标 */
    private Integer target;
    
    /** 拼团时长（分钟） */
    private Integer validTime;
    
    /** 活动状态（0创建、1生效、2过期、3废弃） */
    private Integer status;
    
    /** 活动开始时间 */
    private Date startTime;
    
    /** 活动结束时间 */
    private Date endTime;
    
    /** 人群标签规则标识 */
    private String tagId;
    
    /** 人群标签规则范围 */
    private String tagScope;
    
    /**
     * 折扣配置值对象（嵌套值对象）
     */
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class GroupBuyDiscount {
        
        /** 折扣标题 */
        private String discountName;
        
        /** 折扣描述 */
        private String discountDesc;
        
        /** 折扣类型（0:base、1:tag） */
        private Byte discountType;
        
        /** 营销优惠计划（ZJ:直减、MJ:满减、N元购） */
        private String marketPlan;
        
        /** 营销优惠表达式 */
        private String marketExpr;
        
        /** 人群标签，特定优惠限定 */
        private String tagId;
    }
}
```

---

### 4️⃣ Infrastructure层 - PO（Persistent Object）

**作用**：对应数据库表结构，包含数据库相关字段

```java
package cn.bugstack.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品信息持久化对象
 * 特点：
 * 1. 对应数据库表 sku
 * 2. 包含数据库字段：id、createTime、updateTime
 * 3. 包含业务字段：goodsId、goodsName、originalPrice等
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Sku {
    
    /** 自增ID（数据库主键） */
    private Long id;
    
    /** 来源 */
    private String source;
    
    /** 渠道 */
    private String channel;
    
    /** 商品ID */
    private String goodsId;
    
    /** 商品名称 */
    private String goodsName;
    
    /** 原始价格 */
    private BigDecimal originalPrice;
    
    /** 创建时间（数据库字段） */
    private Date createTime;
    
    /** 更新时间（数据库字段） */
    private Date updateTime;
}
```

```java
package cn.bugstack.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

/**
 * 拼团活动持久化对象
 * 对应数据库表 group_buy_activity
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GroupBuyActivity {
    
    /** 活动ID（数据库主键） */
    private Long activityId;
    
    /** 折扣ID（外键） */
    private String discountId;
    
    /** 活动名称 */
    private String activityName;
    
    /** 来源 */
    private String source;
    
    /** 渠道 */
    private String channel;
    
    /** 商品ID */
    private String goodsId;
    
    /** 拼团方式 */
    private Integer groupType;
    
    /** 拼团次数限制 */
    private Integer takeLimitCount;
    
    /** 拼团目标 */
    private Integer target;
    
    /** 拼团时长（分钟） */
    private Integer validTime;
    
    /** 活动状态 */
    private Integer status;
    
    /** 活动开始时间 */
    private Date startTime;
    
    /** 活动结束时间 */
    private Date endTime;
    
    /** 人群标签规则标识 */
    private String tagId;
    
    /** 人群标签规则范围 */
    private String tagScope;
    
    /** 创建时间 */
    private Date createTime;
    
    /** 更新时间 */
    private Date updateTime;
}
```

---

## 🔄 对象转换流程示例

### 完整业务流程：查询拼团活动试算

#### 步骤1：API层接收请求
```java
@RestController
@RequestMapping("/api/group-buy")
public class GroupBuyController {
    
    @Resource
    private IIndexGroupBuyMarketService indexGroupBuyMarketService;
    
    @PostMapping("/trial")
    public Response<GroupBuyTrialResponseDTO> trial(
            @RequestBody GroupBuyTrialRequestDTO requestDTO) {
        
        // DTO → Entity 转换
        MarketProductEntity entity = MarketProductEntity.builder()
                .userId(requestDTO.getUserId())
                .goodsId(requestDTO.getGoodsId())
                .source(requestDTO.getSource())
                .channel(requestDTO.getChannel())
                .build();
        
        // 调用领域服务
        TrialBalanceEntity trialEntity = 
            indexGroupBuyMarketService.indexMarketTrial(entity);
        
        // Entity → DTO 转换
        GroupBuyTrialResponseDTO responseDTO = GroupBuyTrialResponseDTO.builder()
                .goodsId(trialEntity.getGoodsId())
                .goodsName(trialEntity.getGoodsName())
                .originalPrice(trialEntity.getOriginalPrice())
                .deductionPrice(trialEntity.getDeductionPrice())
                .targetCount(trialEntity.getTargetCount())
                .startTime(trialEntity.getStartTime())
                .endTime(trialEntity.getEndTime())
                .isVisible(trialEntity.getIsVisible())
                .isEnable(trialEntity.getIsEnable())
                .build();
        
        return Response.<GroupBuyTrialResponseDTO>builder()
                .code("0000")
                .info("成功")
                .data(responseDTO)
                .build();
    }
}
```

#### 步骤2：Domain层处理业务逻辑
```java
@Service
public class IndexGroupBuyMarketServiceImpl implements IIndexGroupBuyMarketService {
    
    @Resource
    private DefaultActivityStrategyFactory defaultActivityStrategyFactory;
    
    @Override
    public TrialBalanceEntity indexMarketTrial(
            MarketProductEntity marketProductEntity) throws Exception {
        
        // 使用策略模式处理业务逻辑
        StrategyHandler<MarketProductEntity, DynamicContext, TrialBalanceEntity> 
            strategyHandler = defaultActivityStrategyFactory.strategyHandler();
        
        // 创建上下文，包含VO值对象
        DynamicContext context = new DynamicContext();
        
        // 调用仓储获取VO（值对象）
        // 注意：这里使用VO，而不是PO
        GroupBuyActivityDiscountVO activityVO = 
            activityRepository.queryGroupBuyActivityDiscountVO(
                marketProductEntity.getSource(), 
                marketProductEntity.getChannel());
        
        SkuVO skuVO = activityRepository.querySkuByGoodsId(
            marketProductEntity.getGoodsId());
        
        context.setGroupBuyActivityDiscountVO(activityVO);
        context.setSkuVO(skuVO);
        
        // 执行策略链，返回Entity
        TrialBalanceEntity trialBalanceEntity = 
            strategyHandler.apply(marketProductEntity, context);
        
        return trialBalanceEntity;
    }
}
```

#### 步骤3：Infrastructure层 - Repository实现（PO ↔ VO转换）
```java
@Repository
public class ActivityRepository implements IActivityRepository {
    
    @Resource
    private IGroupBuyActivityDao groupBuyActivityDao;
    
    @Resource
    private IGroupBuyDiscountDao groupBuyDiscountDao;
    
    @Resource
    private ISkuDao skuDao;
    
    /**
     * 查询拼团活动配置
     * 转换：PO → VO
     */
    @Override
    public GroupBuyActivityDiscountVO queryGroupBuyActivityDiscountVO(
            String source, String channel) {
        
        // 1. 从数据库查询PO
        GroupBuyActivity groupBuyActivityReq = new GroupBuyActivity();
        groupBuyActivityReq.setSource(source);
        groupBuyActivityReq.setChannel(channel);
        GroupBuyActivity groupBuyActivityRes = 
            groupBuyActivityDao.queryValidGroupBuyActivity(groupBuyActivityReq);
        
        // 2. 查询折扣配置PO
        String discountId = groupBuyActivityRes.getDiscountId();
        GroupBuyDiscount groupBuyDiscountRes = 
            groupBuyDiscountDao.queryGroupBuyActivityDiscountByDiscountId(discountId);
        
        // 3. PO → VO 转换（构建嵌套值对象）
        GroupBuyActivityDiscountVO.GroupBuyDiscount groupBuyDiscount = 
            GroupBuyActivityDiscountVO.GroupBuyDiscount.builder()
                .discountName(groupBuyDiscountRes.getDiscountName())
                .discountDesc(groupBuyDiscountRes.getDiscountDesc())
                .discountType(groupBuyDiscountRes.getDiscountType())
                .marketPlan(groupBuyDiscountRes.getMarketPlan())
                .marketExpr(groupBuyDiscountRes.getMarketExpr())
                .tagId(groupBuyDiscountRes.getTagId())
                .build();
        
        // 4. 构建并返回VO（只包含业务字段，不包含数据库字段）
        return GroupBuyActivityDiscountVO.builder()
                .activityId(groupBuyActivityRes.getActivityId())
                .activityName(groupBuyActivityRes.getActivityName())
                .source(groupBuyActivityRes.getSource())
                .channel(groupBuyActivityRes.getChannel())
                .goodsId(groupBuyActivityRes.getGoodsId())
                .groupBuyDiscount(groupBuyDiscount)  // 嵌套值对象
                .groupType(groupBuyActivityRes.getGroupType())
                .takeLimitCount(groupBuyActivityRes.getTakeLimitCount())
                .target(groupBuyActivityRes.getTarget())
                .validTime(groupBuyActivityRes.getValidTime())
                .status(groupBuyActivityRes.getStatus())
                .startTime(groupBuyActivityRes.getStartTime())
                .endTime(groupBuyActivityRes.getEndTime())
                .tagId(groupBuyActivityRes.getTagId())
                .tagScope(groupBuyActivityRes.getTagScope())
                // 注意：不包含 createTime、updateTime 等数据库字段
                .build();
    }
    
    /**
     * 查询商品信息
     * 转换：PO → VO
     */
    @Override
    public SkuVO querySkuByGoodsId(String goodsId) {
        // 1. 从数据库查询PO
        Sku sku = skuDao.querySkuByGoodsId(goodsId);
        
        // 2. PO → VO 转换（只提取业务字段）
        return SkuVO.builder()
                .goodsId(sku.getGoodsId())
                .goodsName(sku.getGoodsName())
                .originalPrice(sku.getOriginalPrice())
                // 注意：不包含 id、source、channel、createTime、updateTime
                .build();
    }
}
```

---

## 📊 对象类型对比总结表

| 特性 | DTO | Entity | VO | PO |
|------|-----|--------|----|----|
| **所属层次** | API层 | Domain层 | Domain层 | Infrastructure层 |
| **唯一标识** | ❌ | ✅ | ❌ | ✅ |
| **可变性** | ✅ | ✅ | ❌ | ✅ |
| **业务语义** | ❌ | ✅ | ✅ | ❌ |
| **数据库关联** | ❌ | ❌ | ❌ | ✅ |
| **设计目的** | 跨层传输 | 业务实体 | 领域概念 | 数据映射 |
| **典型字段** | 请求/响应字段 | 业务标识+业务字段 | 纯业务字段 | 主键+业务字段+时间戳 |
| **使用场景** | API接口 | 领域服务 | 领域内传递 | 数据库操作 |

---

## 🎯 设计原则总结

### 1. **分层隔离**
- API层只认识DTO，不认识Entity/VO/PO
- Domain层只认识Entity/VO，不认识DTO/PO
- Infrastructure层认识PO，通过Repository接口向Domain层提供VO/Entity

### 2. **依赖方向**
```
API层 → Application层 → Domain层 ← Infrastructure层
```
- Domain层是核心，不依赖其他层
- Infrastructure层实现Domain层定义的接口

### 3. **对象转换位置**
- **DTO ↔ Entity**：Application层或Controller层
- **PO ↔ VO/Entity**：Infrastructure层的Repository实现中

### 4. **VO的使用场景**
- 在Domain层内部传递数据
- 封装无唯一标识的领域概念
- 从Repository返回给Domain层（而不是返回PO）

### 5. **为什么需要VO？**
- **领域纯净性**：Domain层不依赖数据库结构
- **业务语义**：VO表达领域概念，PO只是数据表映射
- **解耦**：数据库表结构变化不影响Domain层
- **不可变性**：保证数据安全，避免意外修改

---

## 💡 实际项目中的最佳实践

1. **VO应该不可变**：使用`@Getter`而不是`@Data`，不提供setter
2. **转换器集中管理**：可以在Application层或Repository层统一处理转换
3. **避免跨层直接使用**：不要将PO直接传给Domain层，必须转换为VO
4. **嵌套值对象**：VO可以包含其他VO（如`GroupBuyActivityDiscountVO.GroupBuyDiscount`）
5. **Builder模式**：使用Lombok的`@Builder`简化对象构建

---

这个完整的示例展示了DDD中各种对象类型的职责、关系和转换流程，帮助理解如何在实际项目中应用DDD设计模式。
