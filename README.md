# VTX Support for Minecraft

Fabric 26.3 / Loader 0.20.1 / Fabric API 0.169.0+26.3.

## 已实现（源码）

- 银行卡物品 `bank_card`，卡号 `ABCD1234` 格式，卡密码与卡余额存在物品组件中
- 17 种硬币/纸币物品
- ATM、收款机、小票机、售票机、1×1 / 2×1 / 2×2 票安检门方块
- `/bank` 命令：
  - `set/add/remove/amount`（作弊权限 2）
  - `new/del/transform/charge`
- `VTXClient`：登录 VTX、付款充值
- 中文/英文语言文件

## 构建状态
已成功构建：`build/libs/vtxsupport-0.1.0.jar`（Fabric 26.3 / Loader 0.20.1）。

## 当前未完成

- ATM / 收款机 / 售票机的完整 GUI（目前右键只显示说明）
- 小票机与收款机联动、商品清单、支付找零
- 票安检门的实际验票与碰撞检测
- `/bank charge` 提现分支的 VTX 入账后端接口
- 已构建 jar；GUI 与售票/收款机联动仍是占位

## 构建

需要 Gradle 9.8+ 与 JDK 25+：

```bash
./gradlew build
```

构建成功后在 `build/libs/vtxsupport-0.1.0.jar`。

## 注意

这是源码骨架，不能当作完整可玩的银行/商店系统。后续需要补齐 GUI、方块实体、网络包和 VTX 后端提现接口。
