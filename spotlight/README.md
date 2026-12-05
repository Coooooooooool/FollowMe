# Spotlight 使用文档

Spotlight 是基于 Kotlin 和 Android View 的新手引导库，同时提供 Java 友好的配置和步骤 API。支持单控件和多步骤引导、圆形/圆角矩形镂空、自动定位气泡、箭头、过渡动画、全局默认配置、单步覆盖、事件回调及完成状态持久化。

## 1. 接入模块

### 通过 JitPack 集成

将项目发布到 GitHub 并创建版本标签后，其他项目可以直接依赖这个库。先在目标项目的 `settings.gradle.kts` 中添加 JitPack 仓库：

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

然后在应用模块的 `build.gradle.kts` 中添加依赖。将 `OWNER` 替换为 GitHub 用户名，将 `REPOSITORY` 替换为仓库名：

```kotlin
dependencies {
    implementation("com.github.OWNER.REPOSITORY:spotlight:v1.0.0")
}
```

首次发布时先将项目推送到 GitHub 仓库。提交发布配置后，创建并推送版本标签：

```bash
git tag v1.0.0
git push origin v1.0.0
```

在 JitPack 查询 `OWNER/REPOSITORY`，对 `v1.0.0` 点选 **Get it** 并检查构建日志。JitPack 也可以在首次解析依赖时触发构建。库的 `minSdk` 为 24，构建使用 Android SDK 37，调用引导功能的 Activity 需要继承 `AppCompatActivity`。

### 当前工程

应用模块已通过 Gradle project dependency 引用：

```kotlin
dependencies {
    implementation(project(":spotlight"))
}
```

### 复制到其他工程

1. 将整个 `spotlight` 目录复制到目标工程根目录。
2. 在 `settings.gradle.kts` 添加 `include(":spotlight")`。
3. 在应用模块添加 `implementation(project(":spotlight"))`。
4. 根工程需要加载 Android Gradle Plugin，且和库、应用模块版本兼容。库模块使用 `id("com.android.library")`，不单独指定 AGP 版本。
5. 库自身声明 AndroidX 依赖，不要求目标工程提供同名 Version Catalog 别名。

当前工程 compileSdk 37、minSdk 24、Java 兼容级别 11。迁移时沿用目标项目自己的 Gradle、AGP、JDK 和 SDK 配置。调用 Activity 应继承 `AppCompatActivity`。无需额外权限或网络访问。

## 2. 基本概念

- `GuideManager`：一个 Activity 页面上的引导控制器。
- `GuideOptions`：应用于整段流程的全局默认样式和行为。
- `GuideStep`：目标 View、标题、说明及可选的单步覆盖配置。
- `GuideListener`：步骤变化、跳过和完成事件。

`GuideStep` 中除 `target`、`title`、`description` 外，其余配置默认为 `null`，表示继承 `GuideManager.options`。设置某一步的字段后，该字段只覆盖该步骤的全局值。

## 3. Kotlin：单步骤引导

```kotlin
private val guide by lazy { GuideManager(this) }

private fun showButtonTip() {
    val button = findViewById<View>(R.id.actionButton)
    button.post {
        guide.start(listOf(
            GuideStep(button, "创建项目", "点击这里创建你的第一个项目。", finishText = "知道了")
        )) {
            // 完成回调
        }
    }
}
```

## 4. Kotlin：全局默认值和单步覆盖

```kotlin
guide.options = GuideOptions(
    shape = GuideStep.Shape.ROUNDED_RECT,
    paddingDp = 10f,
    cornerRadiusDp = 18f,
    overlayColor = 0xCC101820.toInt(),
    nextText = "继续", previousText = "返回", skipText = "稍后跳过", finishText = "开始使用",
    showArrow = true,
    animationDurationMillis = 280L
)

val steps = listOf(
    GuideStep(searchView, "搜索", "搜索地点。"),
    GuideStep(profileView, "个人资料", "管理账号。", shape = GuideStep.Shape.CIRCLE, paddingDp = 7f)
)
searchView.post { guide.start(steps) }
```

未填写的步骤配置继承全局默认；填写的字段只覆盖该步骤。

## 5. Java 调用

Kotlin 的默认参数和 data class 默认值不会自动生成方便的 Java 重载。因此库提供 Java facade，避免 Java 调用者依赖 Kotlin Companion 或手动传齐所有参数：

```java
GuideManager guide = new GuideManager(this);
guide.setPersistKey("home_guide_v1");
guide.setOptions(new GuideOptionsBuilder()
    .setShape(GuideStep.Shape.ROUNDED_RECT)
    .setPaddingDp(10f)
    .setCornerRadiusDp(18f)
    .setOverlayColor(0xCC101820)
    .setNextText("继续")
    .setPreviousText("返回")
    .setSkipText("跳过")
    .setFinishText("完成")
    .setShowArrow(true)
    .setAnimationDurationMillis(280L)
    .build());

View search = findViewById(R.id.search);
View profile = findViewById(R.id.profile);
List<GuideStep> steps = Arrays.asList(
    GuideStepFactory.create(search, "搜索", "搜索地点"),
    GuideStepFactory.create(profile, "个人资料", "管理账号", GuideStep.Shape.CIRCLE)
);
search.post(() -> guide.start(steps, () -> Log.d("Guide", "finished")));
```

Java 监听器：

```java
guide.setListener(new GuideListener() {
    @Override public void onStepChanged(int index, GuideStep step) { }
    @Override public void onSkipped(int index) { }
    @Override public void onFinished() { }
});
```

`GuideOptionsBuilder` 和 `GuideStepFactory` 已包含在库中。单步工厂提供简便重载，以及包含全部可覆盖参数的完整重载。Java 传 `null` 表示该项继承全局选项。

完整单步覆盖工厂参数顺序为：`target, title, description, shape, paddingDp, cornerRadiusDp, allowTargetClick, overlayColor, nextText, previousText, skipText, finishText, showArrow, advanceOnTargetClick, animationDurationMillis`。不覆盖的对象参数传 `null`；数值型 padding/corner/duration 也可传 `null`。例如仅覆盖留白：

```java
GuideStep custom = GuideStepFactory.create(
    search, "搜索", "说明", null, 12f, null,
    null, null, null, null, null, null, null, null, null
);
```

## 6. GuideOptions 全局配置

| 属性 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| shape | GuideStep.Shape | ROUNDED_RECT | CIRCLE 或 ROUNDED_RECT |
| paddingDp | Float | 8f | 高亮区域向目标四周外扩值 |
| cornerRadiusDp | Float | 16f | 圆角矩形半径 |
| allowTargetClick | Boolean | false | 默认是否转发高亮区域点击 |
| overlayColor | Int | 0xCC101820 | 遮罩 ARGB 颜色 |
| nextText | CharSequence | 下一步 | 非最后步骤按钮 |
| previousText | CharSequence | 上一步 | 回退按钮 |
| skipText | CharSequence | 跳过 | 跳过按钮 |
| finishText | CharSequence | 完成 | 最后步骤按钮 |
| showArrow | Boolean | true | 显示气泡箭头 |
| advanceOnTargetClick | Boolean | false | 转发点击后前进 |
| animationDurationMillis | Long | 240L | 高亮移动时长，毫秒 |

## 7. GuideStep 单步覆盖配置

必填项为 `target`、`title`、`description`。以下配置省略时继承全局值：

| 属性 | 用途 |
| --- | --- |
| shape | 单步形状覆盖 |
| paddingDp | 单步外扩值 |
| cornerRadiusDp | 单步圆角值 |
| allowTargetClick | 单步点击策略 |
| overlayColor | 单步遮罩颜色 |
| nextText / previousText / skipText / finishText | 单步按钮文案 |
| showArrow | 单步箭头开关 |
| advanceOnTargetClick | 单步点击后前进开关 |
| animationDurationMillis | 单步动画时长 |

ARGB 颜色请显式 `.toInt()`，例如 `0xCC000000.toInt()`。形状当前支持圆形和圆角矩形。

## 8. 流程控制与回调

- `start(steps, onFinished)`：开始；若 persistKey 已完成则不展示。
- `next()`：前进，最后一步时完成。
- `previous()`：回退。
- `skip()`：触发跳过回调后关闭，不记录完成。
- `dismiss()`：立即清除，不触发跳过/完成回调。
- `reset()`：删除当前 persistKey 的完成记录。
- `isCompleted()`：查询当前 key 是否已完成。

`GuideListener` 提供 `onStepChanged(index, step)`、`onSkipped(index)` 和 `onFinished()`。完成 lambda 和 `onFinished()` 都会执行，避免重复放置同一业务逻辑。流程控制应在主线程调用。

## 9. 首次展示状态

```kotlin
guide.persistKey = "home_guide_v1"
if (!guide.isCompleted()) root.post { guide.start(steps) }
```

完成最后一步后，状态保存到名为 `SpotlightGuide` 的 SharedPreferences，key 为 `spotlight_done_` 加 persistKey。跳过和 dismiss 不记录。重新展示可调用 `reset()`；引导内容升级可改用新 key，例如 `home_guide_v2`。应在 start 前设置 persistKey。

## 10. 定位、动画与目标点击

- 气泡自动选择目标上方或下方，并限制在 Activity 内容区域内。
- 页面布局或滚动造成目标边界变化时重新定位，并移除监听。
- 每一步调用 `requestRectangleOnScreen` 请求滚动容器显示目标。
- 遮罩淡入 220ms、完成淡出 180ms；高亮切换时长由 `animationDurationMillis` 控制。
- `allowTargetClick` 调用 `performClick()` 转发，不是真正 MotionEvent 穿透；不支持拖动、长按、多点触控。
- `advanceOnTargetClick` 需同时允许目标点击。
- RecyclerView/ViewPager2 尚未创建的条目不能自动发现。调用方先滚动、等待绑定布局，再传入实际子 View。

## 11. 生命周期

每个 Activity 创建自己的 Manager，勿放入单例或跨 Activity 复用。Activity 销毁自动移除遮罩。Fragment 应在 `onDestroyView()` 调用 `dismiss()`，目标 View 要在附着并完成布局后再 `start()`。

## 12. Demo 设置页

运行 app 模块，右上角设置入口可以配置全局形状、遮罩色、外扩、圆角、箭头、目标点击、动画时长和按钮文案。保存后返回演示页，使用“单步演示”或“完整流程”体验。完整流程中个别步骤覆盖形状或外扩值，其余步骤继承全局配置。

## 13. 打包与限制

```powershell
.\gradlew.bat :spotlight:assembleRelease
```

AAR 输出在 `spotlight/build/outputs/aar/spotlight-release.aar`。直接引入 AAR 时需自行配置 AndroidX 传递依赖；当前未配置 Maven 发布。当前环境 Android SDK 路径不存在，无法完成编译和设备验证。自定义 Path、长文滚动气泡、RecyclerView 未绑定目标和完整触摸穿透未实现。
