# WVD Pocket Android 源码恢复与 APK 构建审计 0.040

审计日期：2026-12-13
状态：阻塞项已确认；尚无 APK 构建或设备实测结果。

## 1. 私有仓库检查结果
仓库：mdndbdhfheueiw-eng/wiz-daphen
检查分支：main
检查对象：递归 Git tree、Actions workflow runs、当前 build workflow。

当前仓库可见文件主要是 README、GitHub Actions 工作流和 docs 文档。递归树中未发现 Android 工程目录、Gradle wrapper、Kotlin/Java 源文件、AndroidManifest.xml 或源码归档。
当前 GitHub Actions workflow runs：0。
工作流文件：.github/workflows/build-debug.yml。

## 2. 构建工作流的实际依赖
现有工作流监听仓库根目录的 `wvd-pocket-source-0.034.tar.gz` push，或手动 workflow_dispatch。
构建步骤会解压该归档，执行 `tools/validate-project.sh`，然后进入 `android-app` 执行 `:app:assembleDebug`，并验证包名/版本/签名/zipalign。
但该归档及其中引用的工程当前不在 main 分支树中，因此当前工作流无法完成源码构建。

## 3. 本地运行时审计
当前工作目录可确认存在开发资料 ZIP 和 SQLite 数据库；未发现可直接编译的 Android 工程源码、Gradle wrapper 或 APK。
SQLite `PRAGMA integrity_check` 返回 `ok`。
开发资料 ZIP 包含 0.035 战斗规则、0.036 遗物/道具刷取、0.037 自动恢复续刷、0.039 中文 OCR/FFX 挖矿规格及数据库；这些是需求/设计档案，不是 Android 源码包。

## 4. 恢复所需输入
需要将真实 Android 工程源码归档放到私有仓库根目录，文件名：
`wvd-pocket-source-0.034.tar.gz`
归档内部必须至少包含：
- `android-app/settings.gradle` 或 `settings.gradle.kts`
- `android-app/build.gradle` 或 `build.gradle.kts`
- `android-app/app/build.gradle` 或 `build.gradle.kts`
- `android-app/app/src/main/AndroidManifest.xml`
- Kotlin/Java 源码、资源、Gradle wrapper（如工程使用）
- `tools/validate-project.sh` 与相关测试

上传后先检查 Git tree 确认归档存在，再触发 workflow；不得把“已上传”或“已触发”当成构建成功。只有 workflow 真实成功、APK 存在且校验通过，才报告 APK 可下载。

## 5. 后续执行顺序
1. 恢复并审查 Android 工程源码及其许可/依赖。
2. 修复真实编译错误，运行项目验证和单元测试。
3. 生成 debug APK，验证包名、版本、签名、对齐和 SHA-256。
4. 交付 APK 后先验证安装、启动和权限流程。
5. 分别验证 Google Play 与 OurPlay 游戏前台识别、截图/OCR、触摸注入与执行后画面变化。
6. 再按优先级实现 OCR 强化、战斗规则、刷取、自动恢复、FFX 挖矿备用任务等高级功能。
7. 所有危险复活动作必须受“禁止复活化灰”最高安全禁令拦截。

## 6. 真实状态
- 源码恢复：阻塞，等待源码归档进入仓库。
- APK 构建：未执行/未成功。
- 手机安装：未验证。
- OurPlay/Google Play 游戏接入：未验证。
- 高级功能：已登记设计规格，尚未实现。
