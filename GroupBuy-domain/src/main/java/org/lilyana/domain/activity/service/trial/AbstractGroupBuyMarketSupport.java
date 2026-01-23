package org.lilyana.domain.activity.service.trial;

import org.lilyana.domain.activity.service.trial.factory.DefaultActivityStrategyFactory;
import org.lilyana.types.design.framework.tree.AbstractStrategyRouter;

public abstract class AbstractGroupBuyMarketSupport<MarketProductEntity, DynamicContext, TrialBalanceEntity> extends AbstractStrategyRouter<org.lilyana.domain.activity.model.entity.MarketProductEntity, DefaultActivityStrategyFactory.DynamicContext, org.lilyana.domain.activity.model.entity.TrialBalanceEntity> {
}
