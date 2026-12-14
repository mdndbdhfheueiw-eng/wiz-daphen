# WVD Pocket 0.065 — MediaProjection 单次授权保护

Android 14+ 要求每个屏幕采集会话重新取得用户同意，且同一个 MediaProjection token 不能重复创建 VirtualDisplay。本版加入单服务实例单次 token guard：
- 拒绝非 RESULT_OK 的结果码。
- 拒绝空 token。
- 拒绝活动会话并发启动。
- 接受一次后标记 token 已消费，拒绝同一服务实例内的重复启动。
- 失败时停止服务，不尝试复用 token。
- 屏幕采集仍只用于本地 OCR，不向游戏发送点击/按键。

真实 Android 14 设备的授权弹窗、OurPlay/Google Play 截屏兼容性仍需实机验证。
