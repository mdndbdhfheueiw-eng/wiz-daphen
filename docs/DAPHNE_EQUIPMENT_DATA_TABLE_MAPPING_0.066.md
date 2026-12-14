# WVD Pocket 0.066 — Daphne 装备数据表字段映射

根据中文 Wiki 的 Data:Equipment.tabx 页面真实表头建立字段映射。数据列包括 id、n、njp、ba、cate、sub、t、atk、c、mag、div、def、mdef、spe、acc、sur、eva、res、sk、csk、desc、req、fa_can、fa_sk、soucate、sou。

关键防错：
- t 是装备阶级，不是星级；映射到 equipmentTier。
- 此表未提供星级字段，starRating 保持 null。
- 此表没有可确认的图片 URL，imageUrl 保持 null；UI 不生成或套用其他游戏图片。
- 保留日文原名、中文名、强化基底别名 ba、属性、特效、职业限制、妖精装备字段、来源和完整 rawFields。
- 社区 Wiki 数据标记未核验，不能直接驱动自动操作。
