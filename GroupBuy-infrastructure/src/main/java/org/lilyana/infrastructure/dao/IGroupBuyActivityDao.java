package org.lilyana.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.lilyana.infrastructure.dao.po.GroupBuyActivity;

import java.util.List;

@Mapper
public interface IGroupBuyActivityDao {

    List<GroupBuyActivity> queryGroupBuyActivityList();

    GroupBuyActivity queryValidGroupBuyActivity(GroupBuyActivity groupBuyActivity);
}
