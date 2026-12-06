# FollowMe · Spotlight

Spotlight 是一个面向 Android View 的新手引导库，支持高亮指定控件、在目标上方或下方显示提示气泡和串联多个引导步骤。支持 Kotlin 和 Java，最低 Android 版本为 API 24。

## Gradle 接入

在项目的 `settings.gradle.kts` 中，将 JitPack 加到已有的 `dependencyResolutionManagement.repositories` 中。

```kotlin
maven { url = uri("https://jitpack.io") }
```

在应用模块的 `build.gradle.kts` 中，将以下依赖加到 `dependencies` 中。

```kotlin
implementation("com.github.Coooooooooool:FollowMe:v1.1.0")
```

版本构建结果可在 [JitPack 项目页](https://jitpack.io/#Coooooooooool/FollowMe/v1.1.0) 查看。

## 快速开始

在 `AppCompatActivity` 中调用以下方法。将布局中的目标控件传给 `showGuide`，例如 `showGuide(findViewById(R.id.actionButton))`。

```kotlin
import android.view.View
import com.eric.followme.spotlight.BubblePosition
import com.eric.followme.spotlight.GuideManager
import com.eric.followme.spotlight.GuideStep

private val guide by lazy { GuideManager(this) }

private fun showGuide(target: View) {
    target.post {
        guide.start(
            listOf(GuideStep(target, "创建项目", "点击这里创建你的第一个项目。", bubblePosition = BubblePosition.ABOVE))
        ) {}
    }
}
```

多步骤、Java 调用、样式配置和完成状态保存见 [完整使用文档](spotlight/README.md)。可以在 Android Studio 中运行 [示例应用](app/) 体验引导效果。
