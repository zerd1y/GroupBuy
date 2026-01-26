package org.lilyana.domain.activity.service;

import org.lilyana.domain.activity.model.entity.MarketProductEntity;
import org.lilyana.domain.activity.model.entity.TrialBalanceEntity;

public interface IIndexGroupBuyMarketService {
    TrialBalanceEntity indexMarketTrial(MarketProductEntity marketProductEntity) throws Exception;
}
