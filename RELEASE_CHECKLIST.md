# 发版 / 验收清单

> 每次做完一个可交付版本，按这个流程走。

## 1. 构建

- [ ] `gradlew.bat build`
- [ ] jar 在 `build/libs/`，复制到 `dist/`
- [ ] 检查 `META-INF/mods.toml` 的 `modId` / `version` / `displayName`
- [ ] 检查 lang、配方、贴图是否进 jar

## 2. 服务端冒烟

- [ ] `gradlew.bat runServer -x downloadAssets -x extractNatives`
- [ ] 日志出现 `Done (...)!`
- [ ] 无 `ModLoadingException` / `NoClassDefFoundError` / missing registry
- [ ] 配方数量符合预期

## 3. 启动客户端

- [ ] `gradlew.bat runClient`
- [ ] 主菜单出现，模组列表里有 Future Gadgets
- [ ] 创建/进入测试世界

## 4. 验收项

- [ ] 创造模式物品栏有全部道具，贴图不缺
- [ ] 口袋右键打开，能量条/解锁状态正确
- [ ] 制作道具自动解锁
- [ ] 竹蜻蜓：启用/飞行/耗电/收起/摔落保护
- [ ] 空气炮：粒子/击退/冷却
- [ ] 石头帽：怪物不锁定；攻击后失效
- [ ] 时间包袱皮：作物/幼年生物/副手修复
- [ ] 四次元口袋：FP 耐久条随能量变化
- [ ] 飘飘药：5 秒冷却、每次 +1 格、水平锁定、潜行+R 取消一层
- [ ] 桃太郎饭团：群体驯服动物（含马/驴/骡子/羊驼）/魅惑敌对生物
- [ ] 适应灯：清除全部正面/负面效果 + 水下气泡不消耗 + 岩浆/火焰免伤（无 Buff）
- [ ] 复原光线：5% 修复 + 工作台/熔炉逆向合成
- [ ] 壁垒球：半透明球壳/过滤 GUI（B 键）/破坏模式秒破且由近到远
- [ ] 收藏 + `G` 轮盘只显示收藏
- [ ] 未来电池补充能量
- [ ] 中英文 tooltip 正常
- [ ] 多人：两名玩家同步/无复制漏洞
- [ ] 详细步骤见 `TEST_PLAN_0.2.5.md`

## 5. 交付

- [ ] 更新 `CHANGELOG.md`
- [ ] 告诉用户 jar 路径
- [ ] 提醒用户按本清单验收，并收集反馈
- [ ] **提交 Git**：`git add -A` + `git commit -m "..."`
- [ ] 以后每次修改完成都先构建，再提交 Git
