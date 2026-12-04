# 22世纪未来道具 (Future Gadgets) — 设计文档

> 状态：Draft v0.1  
> 日期：2026-11-26  
> 目标：Forge 1.20.1（首发）→ NeoForge 1.21.1（跟进）  
> 文档性质：设计稿，不含实现代码

---

## 1. 项目概述

### 1.1 一句话

> 找到并修好一个“破旧的四次元口袋”，用 7 件经典道具完成移动、探索、战斗和整活；所有效果服务端权威、可配置、可禁用。

### 1.2 目标

- 做一个** Java 版 1.20.1+ 上完整、可持续维护的哆啦A梦同人道具模组**。
- 首版聚焦 7 件核心道具 + 四次元口袋，打磨操作、同步、平衡和服务器兼容性。
- 默认生存平衡，配置可放开到创意/整活模式。
- 核心零硬依赖，Curios / Pehkui / GeckoLib 等按需软依赖。
- 先跑通 Forge 1.20.1，再移植 NeoForge 1.21.1。

### 1.3 非目标（0.1 明确不做）

- 时光机、如果电话亭、时间暂停表、独裁者按钮、恶魔护照、翻译魔芋、透视眼镜、换装相机。
- 自定义维度、平行世界、真正的“时间旅行”。
- 哆啦A梦 NPC（0.2 再加）。
- Fabric / Quilt 支持。
- 官方美术、官方音效、官方 logo。
- 1.20.2~1.20.6、1.21.2+ 的逐版本支持。
- “上千件道具全收录”。首版只做 7 件，做透。

### 1.4 目标平台

| 平台 | 版本 | Java | 构建 | 优先级 |
|---|---|---|---|---|
| Forge | 1.20.1（47.x） | 17 | ForgeGradle 6 + Parchment | **P0** |
| NeoForge | 1.21.1（21.1.x） | 21 | ModDevGradle 2 + 官方映射 | **P1** |
| NeoForge | 1.20.1（47.1.x） | 17 | 复用 Forge 构建，实测兼容性 | P2（不承诺） |
| Forge | 1.21.1（52.x） | 21 | 暂不做 | 不做 |
| 其他 | 1.20.2~1.20.6 / 1.21.2+ | — | 暂不做 | 不做 |

> 说明：1.20.1 的 Forge jar 有机会直接在 NeoForge 1.20.1 上运行（两者 1.20.1 分支兼容度较高，Curios 就是同一份文件同时标注 Forge/NeoForge）。可以实测，但不作为正式支持承诺。

### 1.5 依赖策略

| 依赖 | 用途 | 策略 |
|---|---|---|
| **Curios** | 头部/背部饰品栏 | 软依赖：有就用 `head` 槽，没有就退回头盔槽 |
| **Pehkui** | 缩小/放大 | 软依赖：没有就禁用大小灯并提示 |
| **GeckoLib** | 哆啦A梦 NPC 动画（0.2） | 可选，首版不做 NPC |
| **JEI / EMI** | 配方查看 | 可选，标准兼容 |
| **Patchouli** | 指南书（0.3） | 可选，首版用进度/工具提示 |

核心原则：**不装任何前置也能进游戏、能玩**。

### 1.6 命名与版权

- Mod ID：`futuregadgets`
- 显示名：`22世纪未来道具` / `Future Gadgets`
- 包名：`com.futuregadgets`（可改）
- 版本：`0.1.0`
- 代码许可：MIT
- 美术/音效许可：CC BY-NC-SA 4.0（禁止商用）
- 不在 mod id、包名、资源路径中使用 `doraemon`；简介中注明“受《哆啦A梦》秘密道具启发”。
- 不使用官方立绘、动画截图、官方音效、官方 logo。
- 免责声明：非官方粉丝作品，与藤子·F·不二雄、小学馆、朝日电视台等无关联。

---

## 2. 核心概念

### 2.1 四次元口袋（道具收藏夹）

- 物品 ID：`four_dimensional_pocket`
- 最大堆叠：1
- 定位：**道具收藏夹 + 能力菜单 + 能量池**，不是储物容器。
- 玩家制作出的道具会**自动存入并解锁**，之后**不能取出**；所有功能都从口袋界面/轮盘直接使用。
- 收藏夹显示全部道具（首版 4 件）；未解锁的显示剪影和“未解锁”，解锁后点亮。
- 右键打开收藏夹；按 `G`（可改键）打开径向轮盘。
- 星标 = 收藏；**轮盘只显示已收藏道具**。未收藏道具仍在收藏夹里，可以直接点击使用，只是不出现在轮盘。
- 口袋本身只占 1 格物品栏，不再额外占用 8 格存储，也不需要扩容槽位。
- 首次使用后绑定玩家；绑定后别人无法使用。0.1 暂未实现“不可丢弃/死亡保留”，见 README 已知限制。
- 死亡是否保留：0.1 会正常掉落；0.2 加 `keepPocketOnDeath`。
- 口袋本身不占饰品栏，放在物品栏即可；0.2 再考虑 Curios 专属槽。

#### 解锁与重复

- 制作道具时，如果玩家携带已绑定的口袋，成品会被自动吸入并解锁对应功能，物品本身不留在背包。
- 如果制作时没有口袋，成品会留在背包，工具提示“右键四次元口袋解锁”；右键口袋后吸入。
- 已解锁的道具再次制作：吸入时转化为 **500 FP**，不产生第二份；工具提示会说明。
- 解锁记录绑定在口袋上；首版用物品 NBT/DataComponent 保存，0.2 可改为玩家绑定数据，避免丢失口袋导致进度丢失。

### 2.2 未来能量（Future Power, FP）

- 口袋内部统一能量池，初始上限 **10,000 FP**。
- 道具按次或按 tick 消耗能量。
- 所有已解锁道具都在口袋里，统一从口袋能量池扣费；没有口袋则无法使用。
- 补充方式：`future_battery`（未来电池），每个 +2,500 FP。
- 不做被动发电、不做能量网络，保持简单。
- 配置 `energyMode`：
  - `OFF`：不消耗能量，只保留冷却。
  - `SOFT`：默认，按表消耗。
  - `HARD`：消耗翻倍，冷却 +50%。

### 2.3 道具等级

| 等级 | 颜色 | 含义 | 服务器默认 |
|---|---|---|---|
| `DAILY` | 绿 | 日常便利，弱影响平衡 | 开启 |
| `UTILITY` | 蓝 | 强力实用，影响探索/资源 | 开启 |
| `DANGEROUS` | 橙 | 影响其他玩家/PVP/经济 | 开启，可单独禁用 |
| `FORBIDDEN` | 红 | 服务器破坏性 | 默认禁用 |

首版 7 件道具都不属于 `FORBIDDEN`；大小灯标记为 `DANGEROUS`，因为可以对其他玩家使用。

### 2.4 冷却与故障

- 每件道具独立冷却，存在口袋数据里。
- 全局“动画式故障率”默认 **2%**，配置 `malfunctionChance` 可设 0~1。
- 故障不是单纯削弱，而是还原原作的搞笑感：竹蜻蜓熄火、任意门开错地方、缩小灯打喷嚏、空气炮后坐力。
- 故障效果必须**可配置、可关闭**，且不能导致永久损失（不毁物品、不删世界）。

### 2.5 数据存储

| 数据 | 1.20.1 | 1.21.1 |
|---|---|---|
| 口袋能量/解锁/收藏/冷却/绑定 | `ItemStack` 的 `CompoundTag` | 自定义 `DataComponent` |
| 任意门目的地/能量/owner | `BlockEntity` NBT | `BlockEntity` NBT |
| 目的地卡片 | `ItemStack` NBT | 自定义 `DataComponent` |
| 缩放状态 | Pehkui 自身持久化 | Pehkui 自身持久化 |

common 层定义 `PocketData`、`DoorData`、`DestinationCardData` 三个不可变数据类， loader 层负责序列化。

---

## 3. 道具设计

### 3.1 四次元口袋（Four-Dimensional Pocket）

- **ID**：`four_dimensional_pocket`
- **等级**：`UTILITY`
- **获取**：大雄的房间书桌里获得“破旧口袋”，修复后得到；首版也可直接合成用于测试。
- **定位**：道具收藏夹 + 能力菜单 + 能量池，不是容器。
- **解锁**：
  - 制作出的道具会自动存入口袋并解锁，不留在背包。
  - 制作时没有口袋，成品会留在背包；右键口袋可存入。
  - 已解锁道具重复制作会转化为 500 FP。
- **操作**：
  - 右键：打开收藏夹界面。
  - `G`：打开径向轮盘，只显示已收藏且已解锁的道具。
  - 左键收藏夹里的道具：使用/启用。
  - 右键收藏夹里的道具：收藏/取消收藏。
- **界面**：
  - 4×2 网格，首版显示 4 件道具；未解锁显示 `?`。
  - 每格右上角有收藏标记；绿色边框表示正在生效。
  - 顶部能量条：`7,500 / 10,000 FP`。
  - 底部显示悬停道具的名称、冷却/就绪状态。
  - 不需要扩容槽位，也不支持取出。
- **边界**：
  - 口袋不在身上时，轮盘无法打开。
  - 口袋被移除/死亡掉落时，正在生效的竹蜻蜓/石头帽立即失效。
  - 口袋首次使用后绑定玩家；绑定后别人无法使用。
  - 收藏只是轮盘的显示筛选，不影响道具在收藏夹里直接使用。
- **音效**：打开/关闭口袋有轻微“布料+机械”声。

### 3.2 任意门（Anywhere Door）

> 0.3.0 变更：不再使用目的地卡片。现在放两扇门自动配对，走进去传送；出口被堵时清理 3×3×3 小片区域；拆一扇两边一起消失。0.3.1 在门 GUI 中加入 X/Y/Z 坐标输入和全部已加载维度选择。0.3.2 起，坐标传送会在目的地自动生成返回门、无支撑时放石头平台，虚空目标直接拒绝。以下目的地卡片/门 GUI 细节为早期设计，实际以 `GADGETS.md` 和代码为准。

- **ID**：`anywhere_door`（物品）、`anywhere_door_block`（方块）
- **等级**：`UTILITY`
- **获取**：合成。
- **放置**：
  - 2 格高门方块，朝向玩家，类似原版门。
  - 需要下方固体方块和 2 格空气。
- **目的地卡片**：
  - 物品 `destination_card`。
  - 右键方块：记录维度、坐标、朝向、名称。
  - 潜行右键：清空。
  - 工具提示显示维度 + 坐标。
- **使用**：
  - 右键门方块打开界面：卡片槽、能量条、传送按钮。
  - 插入卡片后点“传送”，消耗 **500 FP**，冷却 3 秒。
  - 支持跨维度。
- **能量**：
  - 门自身有 **4,000 FP** 缓冲，可用未来电池补充。
  - 每次传送消耗 500 FP；缓冲不足时无法传送。
- **权限**：
  - 默认仅 owner 可用。
  - 配置 `doorAccess`：`OWNER_ONLY` / `EVERYONE`。
  - 0.2 再加白名单 GUI / 命令。
- **安全**：
  - 目标点必须 2 格空气 + 下方固体；否则在 5 格范围内寻找安全点。
  - 找不到安全点则失败，返还能量，提示“目的地被阻挡”。
  - 配置 `blockedDimensions` 禁止传送的维度。
  - 不主动加载目标区块；传送时临时加载，传送后释放。
- **破坏**：
  - 破坏门掉落门物品；如果插着卡片，卡片一并掉落。
- **故障（2%）**：
  - 传送到目标点 64 格范围内的随机安全点，并提示“任意门好像开错地方了……”。
- **音效/粒子**：开门“叮”，传送粉色粒子。

### 3.3 竹蜻蜓（Bamboo Copter）

- **ID**：`bamboo_copter`
- **等级**：`DAILY`
- **获取**：合成。
- **启用**：
  - 在口袋收藏夹里点击竹蜻蜓，切换“生效/收起”，不占装备栏。
  - 同一时间只能有一个“头部道具”生效（竹蜻蜓或石头帽）。
- **飞行**：
  - 生效且口袋能量 > 0 时，给予类似创造飞行的能力：双击跳跃起飞，跳跃上升、潜行下降。
  - 服务端每 tick 校验：口袋存在、已解锁、处于生效状态、能量足够、玩家未死亡。
  - 能量耗尽：立即取消生效与飞行，给予 10 秒缓降，提示“竹蜻蜓没电了！”。
  - 关闭/死亡/退出/切换维度：立即取消飞行。
  - 玩家原本就有飞行能力（创造模式/其他模组）时，不回收。
- **能量**：飞行时 **1 FP/tick**（20 FP/秒）。
- **摔落保护**：
  - 能量耗尽时给 10 秒缓降。
  - 缓降结束后仍按原版摔落伤害；配置 `copterFallProtection` 可改为完全免摔落。
- **视觉**：头顶竹蜻蜓模型，飞行时旋转；地面时缓慢旋转或静止。
- **故障（每秒 0.5%）**：
  - 熄火 1 秒，失去升力并下坠一小段，播放“咳嗽”声。
- **边界**：
  - 不能在液体中飞行？可以，但速度减半（配置）。
  - 不能穿越方块；使用原版碰撞。
  - 不能与鞘翅同时生效；装备竹蜻蜓时禁用鞘翅滑翔。

### 3.4 缩小灯 / 放大灯（Size Light）

- **ID**：`size_light`
- **等级**：`DANGEROUS`
- **获取**：合成。
- **模式**：
  - 默认缩小模式。
  - 潜行右键切换缩小/放大。
- **使用**：
  - 右键：从玩家视线射线检测 16 格，命中生物则改变大小。
  - 每次改变 ±0.25x；范围 0.25x ~ 4.0x。
  - 永久生效，直到被相反模式照回 1.0x（配置 `scaleDurationSeconds`，0 = 永久）。
- **能量/冷却**：300 FP，5 秒冷却。
- **Pehkui**：
  - 软依赖。未安装时物品提示“需要 Pehkui”，无法使用。
  - 通过反射/软 API 调用 `ScaleTypes.BASE`。
- **黑名单**：
  - 标签 `#futuregadgets:unscalable`：末影龙、凋灵、监守者、Boss 等。
  - 配置 `allowPlayersToScale` 默认 `true`；PVP 服务器可关。
- **边界**：
  - 不能对已死亡/移除实体生效。
  - 不能缩放投掷物、掉落物（首版只做生物）。
  - 玩家缩放后视距/碰撞箱由 Pehkui 处理。
- **故障（2%）**：
  - 打喷嚏：目标不变，玩家自己缩小/放大一档，持续 10 秒后恢复。
- **音效/粒子**：光束 + “叮”声；缩小时音调升高，放大时降低。

### 3.5 空气炮（Air Cannon）

- **ID**：`air_cannon`
- **等级**：`DAILY`
- **获取**：合成。
- **使用**：
  - 右键发射看不见的冲击波，射程 8 格。
  - 命中生物：击退 1.5，伤害 2 点，不破坏方块。
  - 命中方块：产生粒子后消失。
- **能量/冷却**：20 FP，1 秒冷却。
- **实体**：
  - `air_blast`，无重力，寿命 20 tick，速度 1.5。
  - 服务端生成，客户端渲染粒子。
- **故障（2%）**：
  - 后坐力：自己后退 2 格，或炮口冒烟无效果。
- **平衡**：
  - 对 Boss 击退减半。
  - 不触发方块破坏、不点燃、不推动掉落物。
- **音效**：短促“噗”。

### 3.6 时间包袱皮（Time Cloth）

- **ID**：`time_cloth`
- **等级**：`UTILITY`
- **获取**：合成。
- **使用**：
  - 右键方块：对作物/树苗/植物催熟，相当于 3 次骨粉；对未成熟作物增加 1~3 个 age。
  - 右键生物：幼年生物直接成年；成年生物无效果（首版不做逆生长）。
  - 潜行右键空气：修复副手物品 25% 最大耐久。
- **能量/冷却**：100 FP，10 秒冷却。
- **边界**：
  - 不能修复不可破坏物品、创造模式物品。
  - 修复消耗与耐久缺口挂钩：每修复 100 耐久额外 10 FP（上限 500 FP）。
  - 不能对已成年生物反复刷。
- **故障（2%）**：
  - 时间倒流：作物 age -1，或副手物品耐久 -10（不会损坏到 0 以下）。
- **音效/粒子**：布料挥动 + 时钟粒子。

### 3.7 石头帽（Stone Hat）

- **ID**：`stone_hat`
- **等级**：`UTILITY`
- **获取**：合成。
- **启用**：
  - 在口袋收藏夹里点击石头帽，切换“生效/收起”，不占装备栏。
  - 同一时间只能有一个“头部道具”生效。
- **效果**：
  - 生效时，敌对生物不会主动把玩家设为目标。
  - 玩家攻击生物后，10 秒内该生物（及其同类）仍可锁定玩家。
  - 生物距离玩家 2 格以内时仍会锁定（“踩到脸上了”）。
  - Boss、`#futuregadgets:stone_hat_ignores` 标签内的生物不受影响。
- **能量**：生效时 **5 FP/秒**。
- **边界**：
  - 不提供隐身，其他玩家仍能看到你。
  - 不免疫范围伤害、火焰、摔落。
  - 已经锁定你的生物不会立刻丢失目标；只在重新选择目标时生效。
- **视觉**：灰色石头帽模型；触发“丢失目标”时冒小粒子。
- **故障**：无（被动道具）。

### 3.8 数值总表

| 道具 | 能量 | 冷却 | 等级 | 故障 |
|---|---:|---:|---|---|
| 四次元口袋 | 容量 10,000 | — | UTILITY | — |
| 任意门 | 500 / 次 | 3 秒 | UTILITY | 2% 开错门 |
| 竹蜻蜓 | 1 / tick | — | DAILY | 0.5% / 秒熄火 |
| 缩小/放大灯 | 300 / 次 | 5 秒 | DANGEROUS | 2% 打喷嚏 |
| 空气炮 | 20 / 发 | 1 秒 | DAILY | 2% 后坐力 |
| 时间包袱皮 | 100 / 次 | 10 秒 | UTILITY | 2% 倒流 |
| 石头帽 | 5 / 秒 | — | UTILITY | — |

---

## 4. 进度与内容

### 4.1 大雄的房间（Nobita's Room）

- **结构 ID**：`futuregadgets:nobita_room`
- **生成**：平原/向日葵平原，低概率；0.2 再考虑接入村庄。
- **尺寸**：约 9×6×9，含卧室、书桌、书架、窗户、衣柜。
- **战利品**：
  - 书桌：`worn_pocket` ×1（每个结构一次）。
  - 箱子：`future_alloy` ×2~4、`future_circuit` ×1、`destination_card` ×1、`future_battery` ×1。
- **书桌交互**：
  - 自定义方块 `nobita_desk`，带 `looted` 标记。
  - 右键弹出战利品并标记已领取；每个玩家一次？首版按结构一次，防止刷。
- **氛围**：
  - 留一张床、一个书桌、一个抽屉；不还原整栋房子，避免工程量失控。

### 4.2 材料与配方

| 物品 | 配方草案 | 说明 |
|---|---|---|
| `future_alloy` | 紫水晶碎片 + 铁锭 + 红石（无序） | 基础材料，避免新增矿石 |
| `future_circuit` | `future_alloy` + 铜锭 + 红石 | 中级材料 |
| `future_battery` | `future_alloy` + 紫水晶碎片 + 红石块 | 每个 +2,500 FP |
| `worn_pocket` → `four_dimensional_pocket` | 破旧口袋 + 4×`future_alloy` + 1×`future_circuit` | 修复 |
| `bamboo_copter` | 竹子×3 + 铁锭 + `future_circuit` | 口袋道具 |
| `air_cannon` | 铁锭×2 + `future_alloy`×2 + 红石 + `future_circuit` | 手持 |
| `time_cloth` | 白色羊毛×4 + 时钟 + `future_circuit` | 手持 |
| `stone_hat` | 圆石×4 + `future_circuit` | 头部装备 |
| `size_light` | `future_alloy`×2 + 紫水晶×2 + 红石灯 + `future_circuit` | 手持 |
| `anywhere_door` | `future_alloy`×4 + 橡木门 + 末影珍珠 + `future_circuit`×2 | 门物品 |
| `destination_card` | 纸×2 + 紫水晶碎片 + `future_circuit` | 记录坐标 |

> 以上为草案，具体形状和数量在 datagen 阶段再平衡；目标是“中期可做，不用刷地狱”。

### 4.3 成就

| 成就 | 触发 |
|---|---|
| `futuregadgets:root` | 获得 `future_alloy` |
| `futuregadgets:pocket` | 修复四次元口袋 |
| `futuregadgets:first_flight` | 用竹蜻蜓飞行 10 秒 |
| `futuregadgets:first_door` | 第一次用任意门传送 |
| `futuregadgets:first_scale` | 第一次用大小灯 |
| `futuregadgets:collector` | 集齐 7 件道具 |

### 4.4 后续内容（0.2+）

- 哆啦A梦 NPC：流浪商人式，卖图纸/零件，随机刷新。
- 秘密道具博物馆：后期 dungeon，掉稀有图纸。
- 更多道具：复原光线、隐身斗篷、竹马、适应灯、桃太郎饭团、复制镜、天气箱、云朵制造机、追踪徽章、取物皮包、缩小/放大隧道。
- 时光机：独立“时间旅行”维度或时间线系统，单独立项。
- 0.2 不做“如果电话亭”“独裁者按钮”“恶魔护照”。

---

## 5. UI / UX

### 5.1 口袋管理界面

```
┌────────────────────────────────────┐
│  四次元口袋            7,500/10,000 │
│  ████████████████░░░░░░            │
│                                    │
│  ┌────┐ ┌────┐ ┌────┐ ┌────┐      │
│  │🚁 ★│ │💨 ☆│ │🪨 ☆│ │🧣 ☆│      │
│  └────┘ └────┘ └────┘ └────┘      │
│  ┌────┐ ┌────┐ ┌────┐ ┌────┐      │
│  │ ?  │ │ ?  │ │ ?  │ │    │      │
│  └────┘ └────┘ └────┘ └────┘      │
│                                    │
│  竹蜻蜓 · 生效中                   │
│  左键使用   右键收藏               │
│                              [关闭]│
└────────────────────────────────────┘
```

- 网格显示所有道具；未解锁显示 `?`，解锁后显示图标。
- 右上角黄色小方块 = 已收藏，会出现在径向轮盘。
- 绿色边框 / `ON` = 当前生效的头部道具（竹蜻蜓或石头帽）。
- 左键使用/启用；右键收藏/取消收藏。
- 不需要拖拽、取出、扩容；道具永远在收藏夹里。

### 5.2 径向轮盘

- 按住 `G` 打开，鼠标指向扇区，松开选择。
- 8 个扇区，**只显示已收藏道具**；未收藏槽位显示虚线圆。
- 布局默认固定 8 扇区；收藏少于 8 个时，空扇区显示虚线。0.2 可改为按收藏数量动态排布。
- 如果没有任何收藏，显示提示“在口袋里给道具打星标”。
- 中心显示能量百分比。
- 冷却中的道具显示灰色遮罩和剩余秒数。
- 选中后：
  - 被动/自身道具（竹蜻蜓、石头帽）立即切换装备/生效。
  - 需要目标的道具由服务端按视线使用。
- 未收藏道具仍在收藏夹里，可以直接点击使用，只是不出现在轮盘。
- 松开 `G` 不选择则关闭。

### 5.3 任意门界面

```
┌──────────────────────────────┐
│  任意门            3,500/4,000│
│  ██████████████████░░        │
│                              │
│  目的地卡片：                │
│  ┌──────────┐                │
│  │ 主世界   │  [取出]        │
│  │ 120,64,-30│               │
│  └──────────┘                │
│                              │
│  [传送]              [关闭]  │
└──────────────────────────────┘
```

- 卡片槽只接受 `destination_card`。
- 没有卡片时“传送”按钮禁用。
- 能量不足时按钮禁用并显示提示。

### 5.4 提示与反馈

- 成功：短促音效 + 少量粒子 + action bar 文案。
- 失败：红色 action bar 文案 + 低音“错误”声。
- 故障：专属音效 + 幽默文案（“好像哪里不对……”）。
- 所有提示走 `Component.translatable`，支持中英文。

---

## 6. 技术架构

### 6.1 模块划分

```
futuregadgets/
├── common/                 # 纯 Java：逻辑、数据、网络包定义
│   └── src/main/java/com/futuregadgets/
│       ├── FutureGadgets.java
│       ├── item/           # 道具基类与 7 件道具
│       ├── pocket/         # PocketData / 能量 / 冷却
│       ├── data/           # DoorData / DestinationCardData
│       ├── network/        # payload 定义（不含 loader 注册）
│       ├── config/         # 配置接口与默认值
│       └── util/           # 射线、安全传送、能量工具
├── forge-1.20.1/           # ForgeGradle 6 + Parchment + Java 17
├── neoforge-1.21.1/        # ModDevGradle 2 + 官方映射 + Java 21
├── assets/                 # 贴图、模型、lang、声音
└── datagen/                # 配方、标签、进度、战利品表
```

### 6.2 平台抽象

common 只依赖 Minecraft 原版类，不 import loader 包。loader 模块实现：

| 接口 | 职责 |
|---|---|
| `IPlatform` | 当前 loader、是否客户端、ModList 查询 |
| `IRegistryHelper` | 注册物品/方块/方块实体/实体/音效/创造栏 |
| `INetworkHelper` | 注册并发送网络包 |
| `IConfigHelper` | 注册/读取服务端与客户端配置 |
| `IClientHelper` | 键位、Screen、渲染层、模型 |

### 6.3 注册

- 物品：`DeferredRegister.Items`（NeoForge）/ `DeferredRegister<Item>`（Forge）。
- 方块、方块实体、实体、音效、创造模式标签页同理。
- 1.20.1 使用 `RegistryObject`；1.21.1 使用 `DeferredItem` / `DeferredBlock`。
- 注册列表集中放在 loader 模块，common 只提供 `Supplier`/工厂。

### 6.4 网络

| 包 | 方向 | 内容 | 用途 |
|---|---|---|---|
| `sync_pocket` | S2C | 能量、容量、解锁/收藏集合、冷却、生效头部 | 同步口袋 |
| `open_pocket` | S2C | 是否轮盘 | 打开界面 |
| `use_gadget` | C2S | 道具 ID | 使用道具 |
| `toggle_favorite` | C2S | 道具 ID | 收藏切换 |
| `request_pocket` | C2S | 是否轮盘 | 请求同步/打开 |
| `feedback` | S2C | 文案 key | 反馈 |
| `door_*` | — | — | 0.2 任意门 |

- 所有 C2S 包必须服务端校验：玩家 online、口袋存在、道具已解锁、能量足够、冷却结束、目标距离合理。
- 1.20.1：`SimpleChannel` + `IMessage`。
- 1.21.1：`RegisterPayloadHandlersEvent` + `CustomPacketPayload` + `StreamCodec`。

### 6.5 数据与序列化

```java
// common
public record PocketData(
    int energy,
    Set<String> unlocked,    // 已解锁的道具 ID
    Set<String> favorites,   // 收藏的道具 ID
    Map<String, Long> cooldowns,
    String activeHead,       // 当前生效的头部道具，空字符串 = 无
    UUID owner
) {}
```

- 1.20.1：`CompoundTag` 读写，`unlocked` / `favorites` 用 `ListTag<String>`。
- 1.21.1：自定义 `DataComponentType<PocketData>`；`ItemStack` 上通过 `DataComponents` 存取。
- 反序列化必须容错：未知道具 ID 忽略、能量为负时重置/裁剪、`favorites` 必须是 `unlocked` 的子集。
- 收藏按道具 ID 保存；解锁后永久保留在口袋里。
- 冷却存绝对 tick 或剩余 tick；跨存档时用游戏时间，避免重启失效。

### 6.6 客户端

- 键位：`G` 轮盘，可在控制设置中修改。
- Screen：`PocketScreen`、`RadialMenuScreen`、`AnywhereDoorScreen`。
- 渲染：
  - 竹蜻蜓头部模型（JSON 模型或 GeckoLib 后期）。
  - 石头帽头部模型/盔甲模型。
  - 任意门方块模型（粉色门框 + 门板）。
  - 空气炮粒子、大小灯光束、时间包袱皮粒子。
- HUD：可选的小能量条，显示在快捷栏上方；默认关闭，配置开启。

### 6.7 数据生成

- 配方、标签、进度、战利品表、方块状态/模型尽量 datagen。
- 1.20.1 和 1.21.1 的 datagen API 有差异，分别写小型 provider；配方 JSON 可共享模板。
- 语言文件手动维护（`zh_cn.json`、`en_us.json`）。

### 6.8 测试

- GameTest：
  - 口袋能量增减、制作自动解锁、重复道具转化、收藏轮盘、未解锁不可用。
  - 口袋丢失/未持有时道具禁用。
  - 任意门跨维度传送、安全点搜索、能量不足失败。
  - 大小灯缩放/还原（Pehkui 存在时）。
  - 竹蜻蜓飞行授予/回收。
  - 时间包袱皮作物催熟/物品修复。
- 多人手动测试：
  - 2 名玩家：门权限、缩放同步、飞行同步、复制漏洞。
  - 专用服务器：无客户端崩溃、无 NPE、配置生效。
- 反作弊/防刷：
  - 所有 C2S 包校验道具 ID、冷却、能量。
  - 禁止通过改包复制物品/刷能量。

### 6.9 构建

- `forge-1.20.1`：ForgeGradle 6，Parchment  mappings，Java 17。
- `neoforge-1.21.1`：ModDevGradle 2，官方 mappings，Java 21。
- 两个独立 Gradle 构建，共享 `common/src`（通过 `sourceSets` 或 composite build）。
- CI：两个 loader 分别 `build` + `runGameTestServer`；产物命名带 MC 版本和 loader。
- 版本号：`0.1.0+1.20.1-forge`、`0.1.0+1.21.1-neoforge`。

---

## 7. 配置项

### 7.1 服务端（`server` / `common`）

| 配置 | 默认 | 说明 |
|---|---|---|
| `energyMode` | `SOFT` | `OFF` / `SOFT` / `HARD` |
| `malfunctionChance` | `0.02` | 0~1 |
| `keepPocketOnDeath` | `true` | 死亡保留口袋及内容 |
| `pocketEnergyCapacity` | `10000` | 口袋上限 |
| `maxFavorites` | `8` | 轮盘最多收藏位（首版不强制限制） |
| `doorAccess` | `OWNER_ONLY` | `OWNER_ONLY` / `EVERYONE` |
| `doorEnergyPerTrip` | `500` | 每次传送 |
| `doorBufferCapacity` | `4000` | 门缓冲 |
| `blockedDimensions` | `[]` | 禁止传送维度 |
| `bambooCopterEnergyPerTick` | `1` | 飞行消耗 |
| `bambooCopterFallProtection` | `true` | 能量耗尽给缓降 |
| `stoneHatEnergyPerSecond` | `5` | 石头帽消耗 |
| `stoneHatProvokedSeconds` | `10` | 攻击后失效时间 |
| `sizeLightEnergy` | `300` | 每次 |
| `sizeLightCooldownTicks` | `100` | 5 秒 |
| `sizeLightMin` | `0.25` | 最小缩放 |
| `sizeLightMax` | `4.0` | 最大缩放 |
| `allowPlayersToScale` | `true` | 允许对玩家使用 |
| `requirePehkui` | `true` | 没有 Pehkui 时禁用大小灯 |
| `airCannonEnergy` | `20` | 每发 |
| `airCannonCooldownTicks` | `20` | 1 秒 |
| `timeClothEnergy` | `100` | 每次 |
| `timeClothCooldownTicks` | `200` | 10 秒 |
| `timeClothRepairPercent` | `0.25` | 修复比例 |
| `dangerousGadgetsEnabled` | `true` | 危险等级总开关 |
| `nobitaRoomRarity` | `0.15` | 结构生成概率 |

### 7.2 客户端（`client`）

| 配置 | 默认 | 说明 |
|---|---|---|
| `radialMenuKey` | `G` | 轮盘键 |
| `showEnergyHud` | `false` | 快捷栏能量条 |
| `particleLevel` | `NORMAL` | `NORMAL` / `REDUCED` |
| `showTooltips` | `true` | 详细工具提示 |

---

## 8. 本地化

- 语言：`zh_cn`、`en_us`（0.2 加 `ja_jp`）。
- 所有玩家可见文本走翻译 key，不硬编码中文。
- 命名示例：
  - `item.futuregadgets.bamboo_copter`
  - `item.futuregadgets.bamboo_copter.desc`
  - `gui.futuregadgets.pocket.energy`
  - `message.futuregadgets.door.blocked`
- 工具提示统一格式：
  - 第一行：名称
  - 第二行：等级（颜色）
  - 第三行：能量/冷却
  - 第四行：说明
  - Shift：详细说明

---

## 9. 美术与音效（占位阶段）

### 9.1 占位贴图

| 资源 | 尺寸 | 占位方案 |
|---|---|---|
| 口袋 | 16×16 | 蓝色圆角方块 + 白色口袋线 |
| 竹蜻蜓 | 16×16 | 黄色竹蜻蜓剪影 |
| 空气炮 | 16×16 | 灰色炮管 + 白色气团 |
| 时间包袱皮 | 16×16 | 粉白格子布 |
| 石头帽 | 16×16 | 灰色帽子 |
| 大小灯 | 16×16 | 黄色手电 + 蓝/红镜片 |
| 任意门 | 16×16 / 方块 | 粉色门框 |
| 目的地卡片 | 16×16 | 白色卡片 + 坐标线 |
| 未来合金 | 16×16 | 蓝紫色金属锭 |
| 未来电路 | 16×16 | 绿色电路板 |
| 未来电池 | 16×16 | 蓝色电池 |

### 9.2 模型

- 竹蜻蜓：头部模型，2 片/4 片竹叶，中心轴。
- 石头帽：头盔模型，灰色。
- 任意门：2 格高门方块模型，粉色门框 + 浅色门板。
- 空气炮：手持物品模型，炮口朝前。
- 口袋：物品模型，打开时 GUI 贴图。

### 9.3 音效

- 全部使用占位原版音效，后续替换为原创 ogg：
  - 竹蜻蜓：`block.beehive.work` 变调 / 自定义循环。
  - 任意门：`block.end_portal_frame.fill` + `entity.enderman.teleport`。
  - 空气炮：`entity.arrow.shoot` 变调。
  - 时间包袱皮：`block.wool.place` + `block.note_block.chime`。
  - 大小灯：`block.beacon.activate` 变调。
  - 故障：`block.note_block.didgeridoo` 低音。
- 不直接使用动画原声。

---

## 10. 里程碑与验收

### M0 — 骨架 + 竹蜻蜓

**内容**
- 项目骨架、common/forge 模块、Gradle 构建。
- 注册系统、配置系统、网络系统最小闭环。
- `bamboo_copter` 物品、占位贴图、头盔模型。
- 装备/卸下、飞行、能量、缓降、配置。

**验收**
- Forge 1.20.1 客户端能启动，创造栏能拿到竹蜻蜓。
- 戴上能飞，能量耗尽会掉落并缓降。
- 专用服务器能启动，无客户端类加载崩溃。
- 配置文件生成，修改能量消耗生效。

### M1 — 口袋 + 3 件道具

**内容**
- 四次元口袋物品、`PocketData`、收藏夹 GUI、径向轮盘。
- 制作自动解锁、重复道具转化、收藏/取消收藏。
- 竹蜻蜓、空气炮、石头帽、时间包袱皮。
- 网络同步、冷却、能量、生效状态。

**验收**
- 制作道具后自动存入并解锁，收藏夹显示图标。
- 点击已解锁道具能使用；未解锁显示 `?` 且不可用。
- 轮盘只显示收藏且已解锁的道具；未收藏道具仍可在收藏夹里点击使用。
- 竹蜻蜓/石头帽的生效状态在多人服务器同步正常。
- 没有复制物品/刷能量的漏洞。

### M2 — 任意门 + 时间包袱皮 + 大小灯

**内容**
- 任意门方块、目的地卡片、门 GUI、跨维度传送、权限。
- 时间包袱皮：作物/物品/幼年生物。
- 大小灯：Pehkui 软依赖、缩放/还原、黑名单。

**验收**
- 门能跨维度传送，目标被阻挡时安全失败。
- 时间包袱皮能催熟/修复/催熟幼年生物。
- 有 Pehkui 时缩放正常；没有时提示且不崩溃。

### M3 — 结构、配方、进度、本地化

**内容**
- 大雄的房间结构、书桌、战利品。
- 全部配方、标签、成就。
- `zh_cn` / `en_us`。
- 配置完善、服务器测试、平衡调整。

**验收**
- 新世界能找到结构，拿到破旧口袋并修复。
- 7 件道具都能在生存中制作。
- 专用服务器 + 2 名玩家完整流程无致命问题。
- 所有危险道具可被服务器配置禁用。

### M4 — NeoForge 1.21.1 移植

**内容**
- 新建 `neoforge-1.21.1` 模块。
- 适配注册、网络、配置、DataComponents、渲染。
- 共用 common 逻辑。

**验收**
- NeoForge 1.21.1 客户端/服务器能启动。
- 7 件道具功能与 Forge 版一致。
- 配方、进度、语言文件正常。

---

## 11. 风险

| 风险 | 影响 | 应对 |
|---|---|---|
| 版权/商标 | 被下架、无法发布 | 原创美术/音效；不在 ID 中用商标；非商用；免责声明 |
| 道具过强 | 生存/服务器失衡 | 能量、冷却、故障、危险等级、配置禁用 |
| 多版本维护 | 工期翻倍 | 先 Forge 1.20.1，稳定后再移植；common 抽象 |
| 美术瓶颈 | 还原感不足 | 先占位，后续替换；优先保证 7 件道具辨识度 |
| 范围蔓延 | 永远发不了 0.1 | 锁定 7 件 + 口袋；0.2 再加 |
| 服务器 griefing | 玩家流失 | 门权限、缩放开关、危险道具默认限制 |
| 网络/复制漏洞 | 经济崩溃 | 所有 C2S 校验；GameTest + 多人测试 |
| 性能 | 粒子/实体卡顿 | 粒子分级；投掷物寿命短；避免每 tick 大范围扫描 |

---

## 12. 待定问题

1. **最终 mod id / 显示名**：`futuregadgets` + `22世纪未来道具` 是否确定？
2. **结构风格**：大雄的房间是“独立小结构”还是“村庄附属建筑”？
3. **未来合金**：保持“紫水晶+铁+红石”合成，还是新增“未来矿”？
4. **哆啦A梦 NPC**：0.2 做，还是更晚？
5. **Fabric**：确认不做，还是以后用 Architectury 另开分支？
6. **美术合作**：占位阶段持续多久？是否找美术？

---

## 附录 A：术语表

| 术语 | 含义 |
|---|---|
| FP | Future Power，未来能量 |
| 口袋 | 四次元口袋，模组核心物品 |
| 道具 | 带 `#futuregadgets:gadgets` 标签的物品 |
| 故障 | 使用道具时低概率触发的搞笑失败效果 |
| 危险等级 | DAILY / UTILITY / DANGEROUS / FORBIDDEN |
| 目的地卡片 | 记录维度+坐标的卡片，供任意门使用 |

## 附录 B：配方草案（形状待定）

```
future_alloy（无序）: 紫水晶碎片 + 铁锭 + 红石

future_circuit:
  A F A
  F C F
  A F A
  A=紫水晶碎片, F=future_alloy, C=铜锭

bamboo_copter:
  . B .
  B I B
  . C .
  B=竹子, I=铁锭, C=future_circuit

air_cannon:
  F A F
  A C A
  F A F
  F=future_alloy, A=铁锭, C=future_circuit

stone_hat:
  C C C
  C F C
  . C .
  C=圆石, F=future_circuit

time_cloth:
  W W W
  W K W
  W W W
  W=白色羊毛, K=时钟 + future_circuit（无序替换中心）

size_light:
  F A F
  A L A
  F A F
  F=future_alloy, A=紫水晶碎片, L=红石灯

anywhere_door:
  F E F
  F D F
  F C F
  F=future_alloy, E=末影珍珠, D=橡木门, C=future_circuit

destination_card:
  P A P
  A C A
  P A P
  P=纸, A=紫水晶碎片, C=future_circuit

future_battery:
  F A F
  A R A
  F A F
  F=future_alloy, A=紫水晶碎片, R=红石块
```

## 附录 C：网络包草案

```java
// common
public record PocketSyncPayload(int energy, int capacity, Set<String> unlocked, Set<String> favorites, Map<String, Long> cooldowns, String activeHead) {}
// Action: USE / TOGGLE_FAVORITE
public record PocketActionPayload(Action action, String gadgetId) {}
public record GadgetUsePayload(int slot, TargetType type, BlockPos pos, int entityId) {}
public record GadgetFeedbackPayload(boolean success, String messageKey) {}
public record DoorSyncPayload(BlockPos pos, int energy, ItemStack card, UUID owner) {}
public record DoorActionPayload(BlockPos pos, Action action) {}
public record RadialSelectPayload(int slot) {}
```

> 具体字段在实现阶段按 loader 的序列化方式调整；本表只约定语义。

---

## 附录 D：参考作品

- **Doraemon's Props**（TeaCon 2021，Forge 1.16.5）：竹蜻蜓 demo，开源，可参考头部模型与基础飞行；但其逻辑在客户端改 motion，多人同步不够规范。
- **Anywhere Door**（Forge 1.20.1，服务端）：单件任意门，可参考跨维度传送、坐标卡片、权限思路。
- **Pehkui / ShrinkRays**：缩放 API 与光束实现参考。
- **Waystones / Dimensional Doors**：传送网络与门方块 UX。
- **Time in a Bottle**：时间加速/储存。
- **ProjectE**：复制/等价交换的经济限制。
- **Curios**：饰品栏接入。
- **The Doraemon Addon / Mr ahil's Future Gadgets**（基岩版）：功能范围参考。
