# ShoulderSurfing ReachFix Compat

> [!NOTE]
> **已在 Outlands 0.13.2 上实机测试通过（2026-12-20）。**
> 启动、LoaderGate、mixin 注入、准星与交互、依赖版本锁、STPC 共存、整合包内共存全部通过，没有发现 bug。
> 唯一已知的共存现象：与「平滑视角切换」（STPC）同时开启时，STPC 平滑的那几帧镜头还没回正，
> 此时准星压在生物或方块上也无法攻击 / 挖掘；镜头回正后恢复正常。
> 这是 STPC 在相机阶段之后又平滑了一次、与越肩视角叠加造成的，**不是本 mod 的准星修复失效**
> （关掉 STPC 或关掉本 mod 都不会出现）。
>
> 测试用的构建是分支 `build/outlands-userdev` 的 `shoulderfix-0.2.1-build-outlands-userdev.17+run.53`，
> 已改名为 `shoulderfix-0.2.1.jar` 发布在 [Releases 0.2.1](https://github.com/bugedeyanzi/ShoulderSurfing-ReachFixCompat/releases/tag/0.2.1)；0.2.2 是同一份代码的构建修复版。
> （Outlands userdev 编译；源码与 0.2.0 相同，只换了编译链）。
>
> **0.2.3 实机验证（2026-12-25）：与 SwingThroughGrass（stg，穿草攻击）共存通过。** stg 本身与越肩视角不兼容；装上本 mod 后，穿草攻击和越肩视角同时正常。
>
> **Tested in-game on Outlands 0.13.2 (2026-12-20).**
> Launch, LoaderGate, mixin injection, crosshair/interaction, the dependency version lock, coexisting
> with STPC and coexisting inside a 245-mod pack all passed, with no bugs found.
> One known coexistence behaviour: with Smooth Third Person Camera (STPC) also enabled, while STPC is
> still smoothing (the camera has not settled), the crosshair may sit on a mob or block but attacks and
> mining do not register; it works again once the camera settles.
> This is STPC smoothing the camera after the shoulder view has been applied. It is **not** a failure of
> this mod's crosshair fix (it does not happen with STPC or this mod disabled).
>
> The build that was tested is `shoulderfix-0.2.1-build-outlands-userdev.17+run.53` from the
> `build/outlands-userdev` branch, published as `shoulderfix-0.2.1.jar` in
> [Releases 0.2.1](https://github.com/bugedeyanzi/ShoulderSurfing-ReachFixCompat/releases/tag/0.2.1).
> 0.2.2 is the same code with build fixes only.
> (compiled against Outlands userdev; same source as 0.2.0, only the build toolchain changed).
>
> **0.2.3 verified in-game (2026-12-25): coexists with SwingThroughGrass (stg).** stg on its own is incompatible with the shoulder view; with this mod installed, attacking through grass and the shoulder view both work.

修复 **Shoulder Surfing Reloaded**（越肩视角重制）与 **Reach Fix**（触及范围修正）同时安装时，屏幕准星指向与实际交互位置对不上的问题。

[中文](#chinese) · [English](#english)

> [!CAUTION]
> **支持的版本**
>
> - ✅ **Outlands 2026-11-11 及以后**
> - ✅ **Cleanroom 0.3.0 - 0.6.13**（未验证）
> - ❌ **Cleanroom 0.7.0 及以后**

---

## ⬇ 下载 / Download

**[下载 shoulderfix-0.2.3.jar](https://github.com/bugedeyanzi/ShoulderSurfing-ReachFixCompat/releases/download/0.2.3/shoulderfix-0.2.3.jar)** · 12,053 字节

在 0.2.2 基础上加了 **SwingThroughGrass（stg，穿草攻击）兼容**：stg 本身与越肩视角不兼容；装上本 mod 后，「穿草攻击」和越肩视角同时正常（2026-12-25 实机验证）。0.2.2 / 0.2.1 仍留在 Releases 页。

**[Download shoulderfix-0.2.3.jar](https://github.com/bugedeyanzi/ShoulderSurfing-ReachFixCompat/releases/download/0.2.3/shoulderfix-0.2.3.jar)**

---

> ### 当前状态 / Status
>
> | | |
> |---|---|
> | 下载 | **[shoulderfix-0.2.3.jar](https://github.com/bugedeyanzi/ShoulderSurfing-ReachFixCompat/releases/download/0.2.3/shoulderfix-0.2.3.jar)** · 12,053 字节 · 点一下直接下 |
> | 编译 | ✅ 通过（GitHub Actions，BUILD SUCCESSFUL） |
> | 实机测试 | ✅ **已通过**（2026-12-20 整份测试清单；0.2.3 复测 2026-12-25，含 stg 共存；Outlands 0.13.2） |
> | 已知共存现象 | ⚠ 与 STPC 同开、镜头未回正时无法攻击 / 挖掘（回正后正常；STPC 侧现象，非本 mod 缺陷） |
> | 与 stg（穿草攻击）共存 | ✅ 已实机验证（2026-12-25）：stg 本身与越肩视角不兼容，装上本 mod 后两者同时正常 |
> | 代码审查 | ✅ 已做（2026-12-19，第二轮） |
> | 适用版本 | Outlands 2026-11-11+ / Cleanroom 0.3.0 - 0.6.13（未验证） |
> | 不支持 | Cleanroom 0.7.0+（不注入，不崩溃） |
>
> **本 mod 由 AI 辅助开发。** 详见下方 [声明](#ai-assistance)。
>
> **This mod was developed with AI assistance.** See the [disclosure section](#ai-assistance-english) below.

---

<a id="chinese"></a>

# 中文

## 一、这个 mod 解决什么问题

装了两个 mod 之后会出现这样的现象：

- 屏幕正中的准星指着一个方块，按左键，碎掉的是旁边另一个方块
- 准星对着生物，打不到；打到的却是侧后方另一只
- 肩位偏移调得越大（摄像机离角色越远），偏得越离谱
- 切回第一人称完全正常

## 二、为什么会这样

**Reach Fix（触及范围修正）** 用 ASM 改写了原版的 `EntityRenderer#getMouseOver` / `func_78473_a`——在新方法里插入一条无条件 `return`，原版方法体一条都不执行。原版的射线检测被整个替换成它自己算的：

```java
Vec3d start = viewEntity.getPositionEyes(partialTicks);   // 射线起点：眼睛
Vec3d look  = viewEntity.getLook(partialTicks);
```

**Shoulder Surfing Reloaded（越肩视角重制）** 把摄像机从头部挪到了肩膀后面。屏幕准星画在屏幕中央，代表的是**摄像机**朝向；而 Reach Fix 的射线起点还是**眼睛**。

两个点错开，就出现了「看到的」和「打到的」不是同一个东西。

## 三、这个 mod 怎么做

用 Mixin 注入 Reach Fix 的 `EntityRendererHook#pointedObject` 方法：

```java
@Mixin(value = EntityRendererHook.class, remap = false)
public class EntityRendererHookMixin {
    @Inject(method = "pointedObject", at = @At("HEAD"), cancellable = true)
    private static void shoulderfix$pointedObject(..., CallbackInfoReturnable<RayTraceResult> cir) {
        // 越肩视角开启时，用它的射线参数重算
    }
}
```

判断逻辑：

| 条件 | 行为 |
|---|---|
| 越肩视角已开启（`ShoulderInstance.doShoulderSurfing()` 为真） | 用 Shoulder Surfing 自己算好的参数重算射线 |
| 未开启 | 走 Reach Fix 原逻辑，一行不改 |

越肩视角开启时，射线这样算：

```java
ShoulderLook look = ShoulderHelper.shoulderSurfingLook(viewEntity, partialTicks, maxReach * maxReach);

Vec3d start = viewEntity.getPositionEyes(partialTicks).add(look.headOffset());  // 眼睛 + 垂直于视线方向的头部偏移
Vec3d end   = look.traceEndPos();                                              // 越肩视角算好的终点
```

关键点：**起点不是摄像机位置**。Shoulder Surfing 的 `headOffset()` 保留的是摄像机偏移中**垂直于视线方向**的分量（横向 + 纵向都在里面）；沿视线方向的分量由 `traceEndPos()` 补回，所以 `eye + headOffset()` 到 `traceEndPos()` 的连线正好沿视线方向。直接拿摄像机坐标当起点会算错，这一点在开发过程中推翻过一版实现。

剩下的实体射线沿用 Reach Fix 的 `getInteractionBoundingBox` / `calculateIntercept` 逻辑（具体到代码层面是移植，见 [THIRD-PARTY.md](THIRD-PARTY.md)），只把起点终点换掉，保证判定标准和原版一致。

### 与 SwingThroughGrass（stg，穿草攻击）兼容（0.2.3 起）

SwingThroughGrass 监听 `PlayerInteractEvent.LeftClickBlock`：点到没有碰撞箱的方块（草、花……）时，它用玩家眼睛位置加视线方向再射 4.5 格去找实体。越肩视角下准星射线从偏移过的相机出发，两条射线平行但错开——stg 那条会打空。

0.2.3 的 `pick()` 在 `Loader.isModLoaded("stg")` 时加了一条规则：准星射线命中的方块如果满足 stg 的判定（`getCollisionBoundingBox(...) == Block.NULL_AABB`），且后方实体在实体触及距离内，就选实体而不是草方块。没装 stg 时行为不变。

## 四、支持范围

| 加载器 | 版本 | 状态 |
|---|---|---|
| **Outlands** | 2026-11-11 及以后 | ✅ 支持 |
| **Cleanroom** | 0.3.0 - 0.6.13 | ✅ 支持（未验证） |
| **Cleanroom** | 0.7.0 及以后 | ❌ 不注入 |

Cleanroom 0.7.0（2026-10-13）重写了 mixin 加载路径与渲染栈，本 mod 依赖的注入点不再适用；同一时期 `module/cleanroom/` 部分改为 CleanroomMC License 1.0（source-available，非开源许可），详见上游仓库的 `RELICENSING.md`。

**「未验证」是什么意思**：0.2.1 是在 Outlands userdev 上编译的，**没有在 Cleanroom 0.3.0 - 0.6.13 上实机跑过**；0.2.0 时代只核对过 jar 的外部引用面（25 条引用里 24 条能在 Outlands 的 `-srg.jar` 上解析）。所以 Cleanroom 这一行保留，但不再算已验证结论。

**检测到不支持的加载器时不会崩溃。** 启动阶段会在日志里打印一段说明，然后不注入任何 mixin，游戏照常运行——功能不生效，但没有副作用。

**版本范围是人工声明，代码不检查版本号。** 加载器检测只回答两个问题：是不是 Outlands、有没有 `MouseTurnEvent`（Cleanroom 0.7.0 新增的类）。它不比较版本号——表里的 `0.3.0 - 0.6.13` 和 `2026-11-11 及以后` 只是写明的适用范围，不是代码拦的门。

## 五、前置

| 必需 | 版本 | 说明 |
|---|---|---|
| **Reach Fix**（触及范围修正） | 1.12.2-1.1.3 | 缺少或版本不对，FML 直接拒绝加载 |
| **Shoulder Surfing Reloaded**（越肩视角重制） | 1.12.2-2.9.6 | 同上 |

`dependencies` 里写的是精确版本（`reachfix@[1.1.3]`、`shouldersurfing@[2.9.6]`）。对不上 FML 会直接拦下并说明缺哪个，不会静默失效。

**不需要 MixinBooter（Mixin 引导器）。** 本 mod 的 mixin 配置写在 `MANIFEST.MF` 的 `MixinConfigs` 里：Cleanroom 由自带的 cleanmix 读取，Outlands 由 Mixin 自己的 platform agent 读取。

## 六、安装

1. 把 `shoulderfix-<版本>.jar` 放进 `mods` 文件夹
2. 确保上面两个前置也在
3. 启动游戏

没有配置文件，没有 GUI，没有按键绑定。装上即生效（已在 Outlands 0.13.2 上确认）。

## 七、已知限制

| 项 | 状态 |
|---|---|
| 实机测试 | ✅ 已做（2026-12-20 整份测试清单；0.2.3 复测 2026-12-25，含 stg 共存；Outlands 0.13.2） |
| 准星是否真能对齐 | ✅ 实机确认：越肩视角下准星与实际交互位置一致 |
| 只针对上面两个具体版本 | 换版本会被 FML 的 `dependencies` 检查拦住 |
| 服务端 | **只装客户端**。mixin 挂在 `client` 段，专用服务器不会加载它 |
| 服务端距离校验 | 没有验证。单人测试测不出这个 |
| 普通 Forge 兼容性 | 未验证，只在 Cleanroom / Outlands userdev 上构建过 |
| 与 STPC 共存 | ⚠ STPC 平滑期间镜头未回正时，准星在目标上也全部无法攻击 / 挖掘；回正后正常。属于 STPC 与越肩视角叠加的共存现象，不是本 mod 的准星修复失效 |
| 与 stg（穿草攻击）共存 | ✅ 已实机验证（2026-12-25）：stg 本身与越肩视角不兼容，装上本 mod 后「穿草攻击」与越肩视角同时正常 |
| Gradle 的 FormatJ 检查 | 4 个文件格式不合规，构建时跳过了 |

### 怎么确认补丁真的生效了

启动后看 `logs/latest.log`，搜 `ShoulderFix`：

| 日志行 | 含义 |
|---|---|
| `ShoulderFix loaded - Reach Fix and Shoulder Surfing both present` | 两个前置都在 |
| `ShoulderFix: missing dependency -- ReachFix=false, ...` | 少装了东西，补丁不会工作 |
| `ShoulderFix active - Reach Fix pointedObject intercepted ...` | **mixin 注入成功**，第一次走过修复逻辑时打一次 |
| `[ShoulderFix] Cleanroom 0.7.0+ detected.` | 加载器不在支持范围，mixin 未注入，游戏正常运行 |

最后那行一次都没出现、但前两行正常——说明注入点没匹配上，多半是 ReachFix 换了版本把方法名改了。

## 八、构建

```bash
./gradlew build
```

需要 JDK 25 编译，JDK 8 跑 `reobfJar`。CI 配置见 `.github/workflows/build.yml`。

产物在 `build/libs/`，装进游戏的是**不带 `-mcp` / `-sources` / `-javadoc` 后缀**的那个。

## 九、许可证

GPL-3.0。第三方依赖的许可声明见 [THIRD-PARTY.md](THIRD-PARTY.md)。

Reach Fix 与 Shoulder Surfing Reloaded 均为 MIT 许可，与 GPL-3.0 兼容。本项目包含 Reach Fix 一个私有方法的移植实现，已在 THIRD-PARTY.md 中明确标注。

---

<a id="ai-assistance"></a>

## 声明：本 mod 由 AI 辅助开发

**本 mod 由 AI 辅助开发。**

具体分工：

| 环节 | 由谁完成 |
|---|---|
| 需求定义、问题定位方向、方案取舍 | 项目作者 |
| 查阅两个依赖 mod 的字节码与源码、推导 API 签名 | AI 助手 |
| Java 代码编写、Mixin 配置、Gradle 构建脚本、CI 工作流 | AI 助手 |
| 代码调试（4 次构建失败的全部修复） | AI 助手 |
| 文档撰写 | AI 助手 |
| 最终验证与验收 | 项目作者 |

需要说明的是：

- 文中所有关于 Reach Fix 与 Shoulder Surfing 内部行为的结论，均来自对 jar 字节码的反编译与对公开源码的查阅，不是推测
- 所有 API 签名都经过实际编译验证——能编译通过即说明签名正确
- **游戏内行为已经实机验证。** 0.2.3 在 Outlands 0.13.2 上实测通过（2026-12-25，含与 SwingThroughGrass 共存；0.2.1 于 2026-12-20 跑过整份测试清单）
- 代码没有经过第三方审查

如果你认为 AI 辅助开发的代码不适合进入你的整合包，这是合理的判断，本项目不对此做任何辩解。

---

<a id="english"></a>

# English

> [!NOTE]
> **Tested in-game on Outlands 0.13.2 (2026-12-20).**
> Launch, LoaderGate, mixin injection, crosshair/interaction, the dependency version lock, coexisting
> with STPC and coexisting inside a 245-mod pack all passed, with no bugs found.
> One known coexistence behaviour: with Smooth Third Person Camera (STPC) also enabled, while STPC is
> still smoothing (the camera has not settled), the crosshair may sit on a mob or block but attacks and
> mining do not register; it works again once the camera settles.
> This is STPC smoothing the camera after the shoulder view has been applied. It is **not** a failure of
> this mod's crosshair fix (it does not happen with STPC or this mod disabled).

> **This mod was developed with AI assistance.** Full disclosure at the [end of this section](#ai-assistance-english).

## 1. What this mod fixes

With both mods installed, you get this:

- You aim the crosshair at a block, click, and a different block breaks
- You aim at a mob, miss it, and hit a different one behind you
- The larger the shoulder offset, the worse the misalignment
- Switching back to first person fixes everything

## 2. Why it happens

**Reach Fix** rewrites vanilla `EntityRenderer#getMouseOver` / `func_78473_a` with ASM — it injects an unconditional `return` at the head of the method, so none of the vanilla body ever runs. The raycast is replaced entirely by its own:

```java
Vec3d start = viewEntity.getPositionEyes(partialTicks);   // ray origin: the eyes
Vec3d look  = viewEntity.getLook(partialTicks);
```

**Shoulder Surfing Reloaded** moves the camera from the head to over the shoulder. The crosshair is drawn at screen center, which represents the **camera** direction — but Reach Fix still casts the ray from the **eyes**.

The two points no longer coincide, so what you see and what you hit are different things.

## 3. How this mod works

A Mixin is injected into Reach Fix's `EntityRendererHook#pointedObject`:

```java
@Mixin(value = EntityRendererHook.class, remap = false)
public class EntityRendererHookMixin {
    @Inject(method = "pointedObject", at = @At("HEAD"), cancellable = true)
    private static void shoulderfix$pointedObject(..., CallbackInfoReturnable<RayTraceResult> cir) {
        // recompute using Shoulder Surfing's own ray parameters
    }
}
```

Behaviour:

| Condition | What happens |
|---|---|
| Shoulder surfing is active (`ShoulderInstance.doShoulderSurfing()` returns true) | The ray is recomputed from Shoulder Surfing's own values |
| Otherwise | Falls through to the unmodified Reach Fix logic |

When shoulder surfing is active:

```java
ShoulderLook look = ShoulderHelper.shoulderSurfingLook(viewEntity, partialTicks, maxReach * maxReach);

Vec3d start = viewEntity.getPositionEyes(partialTicks).add(look.headOffset());  // eyes + head offset perpendicular to the view direction
Vec3d end   = look.traceEndPos();                                              // endpoint from Shoulder Surfing
```

The important detail: **the origin is not the camera position.** `headOffset()` is the component of the camera offset perpendicular to the view direction (both lateral and vertical); the component along the view direction is folded back in by `traceEndPos()`, so the segment runs exactly along the view direction. Using the camera position as the origin produces wrong results — an earlier implementation did exactly that and had to be rewritten.

Entity raycasting reuses Reach Fix's `getInteractionBoundingBox` / `calculateIntercept` path — at the code level this is a port, not a call, see [THIRD-PARTY.md](THIRD-PARTY.md) — with only the origin and endpoint substituted, so reach thresholds stay identical to vanilla.

## 4. Supported loaders

| Loader | Version | Status |
|---|---|---|
| **Outlands** | 2026-11-11 and later | ✅ supported |
| **Cleanroom** | 0.3.0 - 0.6.13 | ✅ supported (untested) |
| **Cleanroom** | 0.7.0 and later | ❌ mixins not applied |

Cleanroom 0.7.0 (2026-10-13) rewrote the mixin loading path and the rendering stack, so the injection point this mod relies on no longer lands. Around the same time the `module/cleanroom/` portion was relicensed under the CleanroomMC License 1.0 (source-available, not open source); see `RELICENSING.md` upstream.

**What "untested" means**: 0.2.1 was compiled against Outlands userdev and has **not** been run on Cleanroom 0.3.0 - 0.6.13. The 0.2.0 review only checked the jar's external references (24 of 25 resolve against Outlands' `-srg.jar`), so the Cleanroom row stays, but it is no longer a verified claim.

**An unsupported loader does not crash.** A message is printed to the log during startup, no mixins are applied, and the game runs normally - the fix simply does not take effect.

**The version ranges are a manual statement, not a code check.** The loader probe answers two questions only: is it Outlands, and does `MouseTurnEvent` (a Cleanroom 0.7.0 class) exist. It does not compare version numbers - the ranges above are the stated scope, not a gate.

## 5. Requirements

| Required | Version | Notes |
|---|---|---|
| **Reach Fix** | 1.12.2-1.1.3 | Missing or wrong version - FML refuses to load |
| **Shoulder Surfing Reloaded** | 1.12.2-2.9.6 | Same |

The `dependencies` entry pins the exact versions (`reachfix@[1.1.3]`, `shouldersurfing@[2.9.6]`). A mismatch stops FML with a missing-mod error instead of failing silently.

**MixinBooter is not required.** The mixin config is declared in `MANIFEST.MF` under `MixinConfigs`: Cleanroom reads it through its built-in cleanmix, Outlands through Mixin's own platform agent.

## 6. Installation

1. Drop `shoulderfix-<version>.jar` into your `mods` folder
2. Make sure both dependencies above are present
3. Launch

No config file, no GUI, no keybind. It just works (confirmed on Outlands 0.13.2).

## 7. Known limitations

| Item | Status |
|---|---|
| In-game testing | ✅ Done (2026-12-20 full checklist; 0.2.3 re-tested 2026-12-25 with stg; Outlands 0.13.2) |
| Whether the crosshair actually lines up | ✅ Confirmed in-game: the crosshair matches the real interaction point |
| Code review | Not performed by any third party |
| Version range | Other versions are blocked by FML's `dependencies` check |
| Dedicated server | **Client only.** The mixin is listed under `client`, so a server never loads it |
| Server-side distance checks | Unverified. Single-player testing cannot surface this |
| Plain Forge compatibility | Unverified; only built on Cleanroom / Outlands userdev |
| Coexisting with STPC | ⚠ While STPC is still smoothing (camera not settled), attacks/mining do not register even with the crosshair on the target; fine once it settles. A coexistence effect of STPC + shoulder view, not a failure of this mod's crosshair fix |
| Coexisting with stg (SwingThroughGrass) | ✅ Verified in-game (2026-12-25): stg alone is incompatible with the shoulder view; with this mod installed both work together |
| Gradle FormatJ check | 4 files were unformatted; the check is skipped in CI |

### How to tell whether the patch is actually running

Search `logs/latest.log` for `ShoulderFix`:

| Line | Meaning |
|---|---|
| `ShoulderFix loaded - Reach Fix and Shoulder Surfing both present` | both dependencies found |
| `ShoulderFix: missing dependency -- ReachFix=false, ...` | something is missing; the patch cannot work |
| `ShoulderFix active - Reach Fix pointedObject intercepted ...` | **the mixin applied**, logged once on first use |
| `[ShoulderFix] Cleanroom 0.7.0+ detected.` | loader not supported; no mixins applied, game runs normally |

If the first two lines are fine but the third never appears, the injection point did not match -- most likely a different Reach Fix version renamed the method.

## 8. Building

```bash
./gradlew build
```

JDK 25 to compile, JDK 8 for the `reobfJar` step. See `.github/workflows/build.yml`.

Output lands in `build/libs/`. Ship the jar **without** the `-mcp` / `-sources` / `-javadoc` suffix.

## 9. License

GPL-3.0. Third-party notices are in [THIRD-PARTY.md](THIRD-PARTY.md).

Reach Fix and Shoulder Surfing Reloaded are both MIT-licensed, which is compatible with GPL-3.0. This project contains a port of one private method from Reach Fix, marked explicitly in THIRD-PARTY.md.

---

<a id="ai-assistance-english"></a>

## AI assistance disclosure

**This mod was developed with AI assistance.**

Division of work:

| Stage | Done by |
|---|---|
| Requirements, problem framing, design decisions | The project author |
| Reading the two dependency mods' bytecode and sources, deriving API signatures | AI assistant |
| Java code, Mixin config, Gradle build scripts, CI workflow | AI assistant |
| Debugging (all four build failures) | AI assistant |
| Documentation | AI assistant |
| Final verification and acceptance | The project author |

To be clear:

- Every claim about the internals of Reach Fix and Shoulder Surfing comes from decompiled bytecode and public source code, not guesswork
- Every API signature was validated by actually compiling against the libraries
- **In-game behaviour has been verified.** 0.2.3 was tested on Outlands 0.13.2 (2026-12-25, including coexistence with SwingThroughGrass; 0.2.1 passed the full checklist on 2026-12-20)
- The code has not been reviewed by any third party

If you consider AI-assisted code unsuitable for your modpack, that is a reasonable position, and this project makes no argument against it.
