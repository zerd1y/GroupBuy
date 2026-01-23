package org.lilyana.domain.activity.service.trial.node;

import lombok.extern.slf4j.Slf4j;
import org.lilyana.domain.activity.model.entity.MarketProductEntity;
import org.lilyana.domain.activity.model.entity.TrialBalanceEntity;
import org.lilyana.domain.activity.service.trial.AbstractGroupBuyMarketSupport;
import org.lilyana.domain.activity.service.trial.factory.DefaultActivityStrategyFactory;
import org.lilyana.types.design.framework.tree.StrategyHandler;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SwitchRoot extends AbstractGroupBuyMarketSupport<MarketProductEntity, DefaultActivityStrategyFactory.DynamicContext, TrialBalanceEntity> {
    @Override
    public TrialBalanceEntity apply(MarketProductEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws Exception {
        return null;
    }

    @Override
    public StrategyHandler<MarketProductEntity, DefaultActivityStrategyFactory.DynamicContext, TrialBalanceEntity> get(MarketProductEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws Exception {
        return null;
    }
}
