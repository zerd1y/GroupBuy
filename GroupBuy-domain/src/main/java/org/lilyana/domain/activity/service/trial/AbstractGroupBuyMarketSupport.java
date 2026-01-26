package org.lilyana.domain.activity.service.trial;

import org.lilyana.domain.activity.adapter.repository.IActivityRepository;
import org.lilyana.domain.activity.model.entity.MarketProductEntity;
import org.lilyana.domain.activity.service.trial.factory.DefaultActivityStrategyFactory;
import org.lilyana.types.design.framework.tree.AbstractMultiThreadStrategyRouter;

import javax.annotation.Resource;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;


public abstract class AbstractGroupBuyMarketSupport<MarketProductEntity, DynamicContext, TrialBalanceEntity> extends AbstractMultiThreadStrategyRouter<org.lilyana.domain.activity.model.entity.MarketProductEntity, DefaultActivityStrategyFactory.DynamicContext, org.lilyana.domain.activity.model.entity.TrialBalanceEntity> {

    protected long timeout = 500;
    @Resource
    protected IActivityRepository repository;
    @Override
    protected void multiThread(org.lilyana.domain.activity.model.entity.MarketProductEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws ExecutionException, InterruptedException, TimeoutException {

    }
}
