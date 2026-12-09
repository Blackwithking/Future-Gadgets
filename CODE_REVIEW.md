# Future Gadgets 代码评审

> 版本：0.3.3 · 平台：Forge 1.20.1 / Java 17
> 结论：代码能构建，但有几处会直接影响玩法和服务器安全的问题。**先修下面的 P0/P1，不要先重写架构。** 修完后再抽一个小的 `PocketService`，足够支撑后续道具。
> 本次已按 P0/P1 与 P2 生命周期项实施；`gradlew build` 通过，专用服务器已达到 `Done`。客户端交互仍按第 10 节逐项验收。实现后行号会移动，定位以类/方法为准。

## 1. 先改什么

| 顺序 | 级别 | 问题 | 主要位置 | 改完后应看到 |
|---|---|---|---|---|
| 1 | P0 | 竹蜻蜓、壁垒球扣的能量大部分丢失 | `FlightHelper.java`、`BarrierManager.java`、`PocketData.java` | 飞行/开盾每一 tick 的扣能都能持久化 |
| 2 | P0 | 时间包袱皮会直接 tick 任意方块实体，包括刷怪笼 | `GadgetUseHandler.timeCloth`、`TimeClothManager` | 只允许白名单目标，刷怪笼/未知模组 BE 被拒绝 |
| 3 | P0 | 飘飘药跨维度后还会按旧坐标抓玩家 | `UtilityStates.startFloat/tickFloat` | 跨维度自动取消浮空，正常恢复重力 |
| 4 | P1 | 壁垒球破坏模式没有每 tick 上限 | `BarrierManager.breakBlocks` | 每秒破坏方块有硬上限，不再瞬间刷掉落物 |
| 5 | P1 | 任意门目标没有世界边界/未加载区块保护 | `AnywhereDoorManager.teleportTo/forceDoorSpot` | 先校验再读区块，越界/未加载目标直接拒绝 |
| 6 | P1 | 每 tick 为每个玩家扫描背包、解析 NBT | `CommonEvents.onPlayerTick`、`FlightHelper.tick`、`PocketService` | 未使用道具的玩家不解析口袋 NBT |
| 7 | P2 | 适应灯每 tick 执行两次 | `CommonEvents.onPlayerTick` | 每 tick 只执行一次 |
| 8 | P2 | 克隆后激怒状态未清理 | `CommonEvents.onClone` | 死亡/重生后旧仇恨不残留 |

---

## 2. P0：扣能丢失

**原因已经完全确定，不是猜的：**

```text
每次 tick：
  PocketData data = PocketHelper.getData(player); // 从物品 NBT 新建对象
  data.spendEnergy(1);                            // 只改这个临时对象
  if (tickCount % 20 == 0) save(...);             // 20 tick 才写回
```

下一条 tick 又重新读取旧的 NBT，所以中间 19 次扣能根本没有保存。竹蜻蜓和壁垒球都受影响。

**最小修法：**

把“扣能成功”与“保存”绑定在同一个分支里；同步频率可以保持 20 tick：

```java
if (!data.spendEnergy(1)) {
    deactivate(player, data, true);
} else {
    PocketHelper.save(player, data); // 每 tick 都保存
    if (player.tickCount % 20 == 0) {
        PocketHelper.sync(player);   // 客户端显示仍可低频
    }
}
```

壁垒球同理，`ENERGY_PER_TICK` 的那次 `spendEnergy` 成功后立刻 `save`。

**注意：** 这是先修正确性。每 tick 保存会增加 NBT 写入与物品槽同步，所以第二步要做 `PocketService` 缓存；但在缓存完成前，不能再用“延迟保存”掩盖扣能丢失。

**验收：** 记录初始能量 `E0`，竹蜻蜓飞行 `N` tick 后，重新读取 NBT 应为 `E0 - N`；壁垒球同理，按实际每 tick 消耗结算，而不是每 20 tick 才减一次。

---

## 3. P0：时间包袱皮不能 tick 任意方块实体

原实现 `GadgetUseHandler.accelerateBlock` 会取得 `BlockEntityTicker` 并同步循环调用，现已移除。普通熔炉尚可讨论，**刷怪笼也会被连续执行**，可能在一次使用中快速生成生物；未知模组 BE 还可能执行任意副作用。现在的白名单和分 tick 逻辑在 `TimeClothManager`。

**先做最小安全版：**

1. 幼年动物和副手修复保持原逻辑。
2. 方块目标只接受明确白名单：
   - 作物：`minecraft:wheat`、`carrots`、`potatoes`、`beetroots`；
   - 方块实体：`FURNACE`、`BLAST_FURNACE`、`SMOKER`。
3. 刷怪笼、未知 BE、其他模组 BE 在**扣能量和设置冷却之前**直接返回失败。
4. 不要再调用从 `state.getTicker(...)` 得到的任意 `ticker`。熔炉使用精确类型适配器。
5. 把配置的加速量拆到多个服务器 tick（例如每 tick 一小批），避免一次调用执行几百上千步。

**验收：** 对刷怪笼使用不会执行它的 ticker、不会刷怪；四种作物和三种熔炉仍能生效；连续使用时服务器不出现单帧长卡顿。

---

## 4. P0：飘飘药跨维度坐标

`FloatState` 只保存 `x/y/z`，没有维度；`tickFloat` 会把玩家传送回这个坐标。任意门或其他传送换维度后，旧坐标会被错误套到新维度。

**修法：**

```java
public record FloatState(int level, double x, double y, double z,
                         long expiresAt, ResourceKey<Level> dimension) {}
```

- `startFloat` 记录 `player.level().dimension()`。
- `tickFloat` 开头检查：
  ```java
  if (!player.level().dimension().equals(state.dimension())) {
      stopFloat(player);
      return;
  }
  ```
- `stopFloat` 只恢复一次重力。

**验收：** 开启飘飘药后使用任意门跨维度，进入新维度后不再被拉回旧 XYZ，重力正常恢复。

---

## 5. P1：壁垒球破坏上限

`BarrierManager.java:168-207` 会扫描固定区域，然后把所有候选方块都 `destroyBlock(pos, true, player)`。走进建筑时可能同时产生大量掉落物、邻居更新和客户端方块包。

**最小修法：**

```java
int maxPerTick = 8; // 先做硬上限，之后放进 Config
int broken = 0;
for (BlockPos pos : candidates) {
    if (broken >= maxPerTick) break;
    if (level.destroyBlock(pos, true, player)) broken++;
}
```

后续如果希望“持续挖穿”而不是瞬间挖完，把剩余方块交给每 tick 有预算的任务队列；第一版不要直接把上限去掉。

**验收：** 开启破坏模式走进密集方块区域，单 tick 的方块掉落/破坏数量不超过上限。

---

## 6. P1：任意门先校验，再读目标区块

当前 `teleportTo` 只校验维度、Y、门主和能量，然后马上读取/清理/放置目标方块。`Level.getBlockState`/`getBlockEntity` 可能加载或生成区块；`forceDoorSpot` 还会直接破坏目标方块。

**修法顺序：**

```java
BlockPos arrival = new BlockPos(x, y, z);

if (!targetLevel.getWorldBorder().isWithinBounds(arrival)) {
    fail(...);
    return;
}
if (!targetLevel.hasChunksAt(arrival.offset(-1, -1, -1),
                             arrival.offset(1, 1, 1))) {
    fail(...); // 目标或门/平台的周边区块未加载，拒绝
    return;
}
// 这里之后才允许 getBlockState / clearArrivalArea / ensurePlatform
```

另外：

- 配对门的 partner 区块也要在读取前检查；未加载就视为无效。
- `forceDoorSpot` 必须像 `clearArrivalArea` 一样跳过方块实体、不可破坏方块和不可替换方块，不能直接两格 `destroyBlock`。
- 这是有意的行为变化：远距离未加载坐标不再自动生成区块。需要这个功能时再加显式配置，默认不开。

**验收：** 世界边界外、未加载目标、旧 partner 所在区块未加载时，均拒绝且不改变世界方块；普通已加载目标仍能生成返回门。

---

## 7. P1：先把口袋状态集中，再谈“性能优化”

`CommonEvents.java:74` 每 tick 对所有玩家调用 `FlightHelper.tick`，而 `getData` 会线性扫描背包并完整解析 NBT；未使用道具的玩家也在付这个成本。

**第二步的最小框架（不是现在马上重写）：**

```java
final class PocketSession {
    ItemStack pocket;
    PocketData data;
}

final class PocketService {
    PocketSession get(ServerPlayer player); // 缓存、移动时更新槽位
    void save(ServerPlayer player, PocketSession session);
}
```

规则：

- 一个在线玩家只保留一个活动口袋会话；
- 口袋移动后更新引用，复制/替换/丢失时失效；
- 能量、解锁、冷却、选择、开关等所有写入都经过 `PocketService`；
- 只有真正激活的持续效果才订阅 tick，不要让所有玩家每 tick 解析 NBT；
- 写入仍保持单一入口，避免 Manager 各自 `getData`/`save` 互相覆盖。

**验收：** 未启用竹蜻蜓/壁垒球的玩家不会解析口袋 NBT；能量扣能仍逐次持久化；背包移动口袋后效果不会断。

---

## 8. P2：顺手清理

- `CommonEvents.java:63,77` 删除一次 `tickAdaptation`，只保留 END phase 的调用。
- `CommonEvents.onClone` 增加 `PROVOKED_UNTIL.remove(player.getUUID())`。
- `PocketHelper.useGadget` 的选择和成功路径重复 `save/sync`；本次保留该行为，因为直接删除会改变“使用失败时仍保留选择”的旧语义，后续若要优化应配套明确的产品规则。
- `CharmedMobs` 后续用 `Map<UUID, Set<UUID>>` 做 owner → mob 索引；当前每次遍历全表。
- `TrackingManager` 先按最后已知维度查找，找不到再遍历其他维度。
- `findTrackedTarget` 先做方向和距离粗筛，再对少量候选做 `hasLineOfSight`。

这些不用阻止第一阶段修复，但做完 P0/P1 后应处理。

---

## 9. 后续代码结构（够用就行）

不要现在就拆成很多模块。先形成下面五块即可：

```text
network/       只负责收包、校验入口、切主线程
pocket/        PocketService + PocketSession + PocketData/NBT
gadget/        保留 GadgetType 和现有 GadgetUseHandler
effect/        只管理“正在生效”的持续状态和订阅
world/         主线程有限任务：壁垒破坏、时间包袱皮、门编辑
```

数据流：

```text
客户端请求
  -> 服务端校验 owner / 解锁 / 冷却 / 能量 / 目标
  -> GadgetUseHandler 产生效果
  -> PocketService 统一保存一次
  -> 需要持续效果则注册 ActiveEffect
```

接入 `GADGET_CANDIDATES.md` 时按类型处理：

| 候选类型 | 做法 |
|---|---|
| 简单即时道具 | 加 `GadgetType`、注册物品、加 `GadgetUseHandler` 方法、补资源 |
| 持续开关/限时状态 | 用 `effect` 生命周期，不让每个 Manager 自己读写 NBT |
| 方块/世界编辑 | 放入主线程有预算的任务队列 |
| 投射物/载具/同伴 | 先写具体实体类，等第二个同类需求再抽象 |
| GUI/远程观察/储存 | 独立 Menu/网络包，服务端做距离和权限校验 |
| C/D 级道具 | 单独立项，不塞进当前框架 |

暂时不要做：多加载器、通用 DSL、自由愿望、世界回档、把玩家进度迁移到 capability、异步世界编辑。

---

## 10. 完成标准

代码修改后至少执行：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
.\gradlew.bat build
.\gradlew.bat runServer
```

服务器日志应出现 `Done (...)!` 且无 `ModLoadingException`。客户端逐项验证：

- 飞行 1 秒后能量按每 tick 消耗，不是只掉一点；
- 壁垒球每 tick 扣 2 点，破坏数量受上限；
- 飘飘药跨维度不传送回旧坐标；
- 时间包袱皮对刷怪笼无效，对四种作物和三种熔炉有效；
- 任意门越界/未加载目标被拒绝；
- 普通道具、轮盘、雷达、隐身仍正常。

当前 `src/test` 为空，`test` 是 `NO-SOURCE`；以上是一次真实运行的最低验收，不等于自动化测试已经补齐。

---

## 11. 已排除的误判

不要为下面这些说法改代码：

- `setNoGravity(true)` 重复调用**不会**因为“值相同”就每 tick 发实体数据包；MC 会比较旧值。
- `/time set` 改的是 day time，不是本模组冷却使用的 `gameTime`。
- 雷达请求只返回发送者自己已标记的目标，没发现跨玩家泄漏。
- 静态 Map 并非一旦跨维度就全部有错；当前明确有问题的是 `FloatState` 的旧坐标。
- 刷怪笼不会“无限刷怪”；原版的附近实体数量等限制仍生效，但任意 tick 快进本身不能接受。

按这个顺序改，先让现有 14 件道具和服务器安全稳定，再继续加候选池里的道具。
