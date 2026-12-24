package com.android.snake

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.GnssStatus
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.wifi.WifiManager
import android.net.LinkProperties
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.telephony.CellInfoLte
import android.telephony.CellInfoNr
import android.telephony.TelephonyManager
import android.util.Log
import java.io.File
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.lifecycleScope
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.LocalCouiContentColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import roro.stellar.Stellar
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

private val STAGES = listOf(
    "检查设备与授权",
    "获取临时权限",
    "加载内核模块",
    "等待 su 就绪",
    "启动管理器"
)

private data class Contributor(val name: String, val role: String)

/** 全部署名均取自仓库的 README 与 NOTICE，没有虚构条目。 */
private val CONTRIBUTORS = listOf(
    Contributor("Yunnijian", "Snake / 原 Shark 作者"),
    Contributor("AzirX1337", "CVE-2026-98260 公开实现"),
    Contributor("YuKongA", "漏洞研究与披露"),
    Contributor("RikkaApps", "Shizuku API"),
    Contributor("Muntashir Akon", "libadb-android"),
    Contributor("inforcqb", "SUSFS LKM"),
    Contributor("SukiSU Ultra", "内核管理器"),
    Contributor("ItosEO", "COUI-Kit")
)

private enum class Page { HOME, COMMANDS, EXTRAS, ABOUT, MANUAL, INFO }

/** 设备信息页默认模块顺序；传感器内容最长、参考价值最低，默认放最后。 */
private val SYSINFO_DEFAULT_ORDER = listOf(
    "设备与系统", "SoC 与 CPU", "内存", "存储", "电池", "屏幕",
    "网络", "蜂窝网络", "相机", "内核与安全", "温度", "音频", "定位", "应用", "传感器"
)

private fun sysInfoOrderIndex(title: String): Int =
    SYSINFO_DEFAULT_ORDER.indexOf(title).let { if (it >= 0) it else SYSINFO_DEFAULT_ORDER.size }

private sealed interface CmdLine {
    data class Input(val text: String) : CmdLine
    data class Output(val text: String) : CmdLine
}

class MainActivity : ComponentActivity() {

    /* ===== 运行状态 ===== */
    private val logs = mutableStateListOf<String>()
    private val cmdLines = mutableStateListOf<CmdLine>()
    private val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.US)

    private var page by mutableStateOf(Page.HOME)
    private var busy by mutableStateOf(false)
    private var authorized by mutableStateOf(false)
    private var binderReady by mutableStateOf(false)
    private var lastReconnectAt = 0L
    private var exploit by mutableStateOf(ExploitKind.UNSUPPORTED)
    private var manager by mutableStateOf(ManagerKind.KERNELSU)
    private var kernelVersion by mutableStateOf("未知")
    private var deviceModel by mutableStateOf("未知")
    private var managerPickerOpen by mutableStateOf(false)

    /* ===== 进度 ===== */
    private var stageIndex by mutableStateOf(0)
    private var elapsedMs by mutableStateOf(0L)
    private var totalMs by mutableStateOf<Long?>(null)
    private var finishedOk by mutableStateOf<Boolean?>(null)
    private var ticker: Job? = null

    /* ===== 扩展 ===== */
    private var antiRootGuard by mutableStateOf(true)
    private var softRebootAfter by mutableStateOf(false)
    private var unloadGuard by mutableStateOf(true)
    private var susfsSupport by mutableStateOf(false)
    private var vfsSupport by mutableStateOf(false)
    private var universalLoaded by mutableStateOf(false)
    private var hotManager by mutableStateOf(ManagerKind.KERNELSU)
    private var hotSwitchBusy by mutableStateOf(false)
    private var hotSwitchError by mutableStateOf<String?>(null)

    /* ===== 命令页 ===== */
    private var cmdInput by mutableStateOf("")
    private var cmdRunning by mutableStateOf(false)

    /* ===== 常用命令 ===== */
    private var savedCmds by mutableStateOf<List<SavedCmd>>(emptyList())
    private var cmdSheetOpen by mutableStateOf(false)
    /** 正在编辑的条目；非空即弹出编辑对话框。 */
    private var cmdEditing by mutableStateOf<SavedCmd?>(null)
    private var cmdEditingNew by mutableStateOf(false)
    /** 需要二次确认才能执行的条目。 */
    private var cmdPending by mutableStateOf<SavedCmd?>(null)

    /* ===== 对话框 ===== */
    private var showDroid by mutableStateOf(false)
    private var droidLoading by mutableStateOf(false)
    private var droidRelease by mutableStateOf<DroidspacesRelease?>(null)
    private var droidDownloading by mutableStateOf(false)
    private var droidProgress by mutableStateOf(0f)
    private var droidError by mutableStateOf<String?>(null)
    private var droidSavedPath by mutableStateOf<String?>(null)

    /* ===== 授权后端监听 ===== */
    private val permissionListener = Shizuku.OnRequestPermissionResultListener { code, result ->
        if (code == REQ_SHIZUKU) onPermissionResult(result == PackageManager.PERMISSION_GRANTED)
    }
    private val stellarPermissionListener = Stellar.OnRequestPermissionResultListener { code, allowed, _ ->
        if (code == REQ_SHIZUKU) onPermissionResult(allowed)
    }
    private val binderListener = Shizuku.OnBinderReceivedListener {
        binderReady = PrivService.pick() != null
        refreshAuth()
    }
    private val stellarBinderListener = Stellar.OnBinderReceivedListener {
        binderReady = PrivService.pick() != null
        refreshAuth()
    }

    private fun onPermissionResult(ok: Boolean) {
        authorized = ok
        addLog(if (ok) "${PrivService.pick()?.label ?: "Backend"} authorized" else "permission denied")
    }

    /* ===== 生命周期 ===== */

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        window.isNavigationBarContrastEnforced = false
        super.onCreate(savedInstanceState)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        Shizuku.addBinderReceivedListenerSticky(binderListener)
        Stellar.addRequestPermissionResultListener(stellarPermissionListener)
        Stellar.addBinderReceivedListenerSticky(stellarBinderListener)

        binderReady = PrivService.pick() != null
        refreshAuth()
        // 已配对过的设备可静默重连无线调试，无需再次输入配对码。
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching { AdbAuth.connect(applicationContext) }
            withContext(Dispatchers.Main) {
                binderReady = PrivService.pick() != null
                refreshAuth()
            }
        }

        val prefs = getSharedPreferences("pyb110", MODE_PRIVATE)
        antiRootGuard = prefs.getBoolean("antiroot_guard", true)
        softRebootAfter = prefs.getBoolean("soft_reboot_after", false)
        unloadGuard = prefs.getBoolean("unload_guard", true)
        susfsSupport = prefs.getBoolean("susfs_support", false)
        vfsSupport = prefs.getBoolean("vfs_support", false)
        manager = runCatching { ManagerKind.valueOf(prefs.getString("manager", "") ?: "") }
            .getOrDefault(ManagerKind.KERNELSU)
        savedCmds = CmdStore.load(this)
        kernelVersion = runCatching { android.system.Os.uname().release }.getOrDefault("未知")
        // Exact build first; same-series OTA builds fall through to the native
        // self-calibration path (tracefs call-site vote + newest profile data
        // symbols). Keep the UI in sync with what the native runner accepts.
        exploit = PROFILE_BY_RELEASE[kernelVersion]
            ?: if (kernelVersion.startsWith("6.6.118-android15")) ExploitKind.CVE66118
            else ExploitKind.UNSUPPORTED
        if (manager == ManagerKind.DYNAMIC && !supportsUniversal()) manager = ManagerKind.KERNELSU
        hotManager = if (manager == ManagerKind.DYNAMIC) ManagerKind.KERNELSU else manager
        deviceModel = resolveDeviceName()

        setContent {
            CouiTheme(darkTheme = androidx.compose.foundation.isSystemInDarkTheme()) {
                Root()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        binderReady = PrivService.pick() != null
        refreshAuth()
        // 配对常在通知栏完成，App 未必收到回调；回到前台时若已就绪就主动收起
        // 配对输入通知，避免它一直挂在通知栏。
        if (binderReady && authorized) {
            runCatching { AdbAuth.dismissPairingNotification(applicationContext) }
        }
        // 从设置里打开无线调试再切回来时，这里能自动把连接接上，
        // 不需要用户再点一次按钮。20 秒冷却，避免频繁扫 mDNS。
        if (!AdbAuth.isReady()) {
            val now = System.currentTimeMillis()
            if (now - lastReconnectAt > 20_000L) {
                lastReconnectAt = now
                lifecycleScope.launch(Dispatchers.IO) {
                    // 刚开机或刚打开无线调试时，系统的 mDNS 广告可能要几秒才出来，
                    // 所以给两次机会；仍然失败就等用户下次切回前台再说。
                    val outcome = AdbAuth.connectWithRetry(applicationContext, 2, 5_000L)
                    withContext(Dispatchers.Main) {
                        refreshAuth()
                        if (outcome == AdbAuth.ConnectOutcome.CONNECTED) {
                            addLog("内置授权已自动重连")
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        ticker?.cancel()
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        Shizuku.removeBinderReceivedListener(binderListener)
        Stellar.removeRequestPermissionResultListener(stellarPermissionListener)
        Stellar.removeBinderReceivedListener(stellarBinderListener)
        super.onDestroy()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != REQ_ADB_PERM) return
        if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
            startBuiltinAuth()
        } else {
            addLog("本地网络/通知权限被拒绝，无法发现无线调试服务")
        }
    }

    /* ============================ UI ============================ */

    @Composable
    private fun Root() {
        val dark = CouiTheme.isDark
        val scheme = CouiTheme.colorScheme
        val background = if (dark) Color(0xFF101114) else scheme.background
        val ink = if (dark) Color(0xFFF2F3F5) else scheme.onSurface
        val dim = if (dark) Color(0xFF8B9098) else scheme.onSurfaceVariant
        val accent = if (dark) Color(0xFF7FB4FF) else scheme.accent
        val line = if (dark) Color(0xFF23262B) else ink.copy(alpha = 0.08f)
        val surface = if (dark) Color(0xFF1B1D22) else Color(0xFFF2F3F6)
        // 控制台比底色只亮一档：亮色原本就是这样，暗色原来抬得太高成了灰块，
        // 这里把差值压到和亮色相当（#101114 → #121318，与亮色同为 +2~4 级）。
        val panel = if (dark) Color(0xFF121318) else Color(0xFFF2F3F6)

        val palette = Palette(background, surface, panel, ink, dim, accent, line, dark)

        BackHandler(enabled = page != Page.HOME || cmdSheetOpen) {
            when {
                cmdSheetOpen -> cmdSheetOpen = false
                else -> page = Page.HOME
            }
        }
        // 离开命令页时把抽屉收起，避免下次进来浮在上面。
        LaunchedEffect(page) {
            if (page != Page.COMMANDS) cmdSheetOpen = false
        }

        Box(Modifier.fillMaxSize().background(palette.background)) {
            // 页面切换：轻微横向位移 + 淡入，退出的页面只淡出，避免来回抢视线。
            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    val dir = if (targetState == Page.HOME) -1 else 1
                    (fadeIn(tween(220)) + slideInHorizontally(
                        animationSpec = tween(280, easing = FastOutSlowInEasing)
                    ) { it / 24 * dir }) togetherWith fadeOut(tween(140))
                },
                label = "page"
            ) { current ->
                if (current == Page.HOME) {
                    HomePage(palette)
                } else {
                    Column(Modifier.fillMaxSize()) {
                        SubPageHeader(palette, current)
                        when (current) {
                            Page.COMMANDS -> CommandPage(palette)
                            Page.EXTRAS -> ExtrasPage(palette)
                            Page.ABOUT -> AboutPage(palette)
                            Page.MANUAL -> ManualPage(palette)
                            Page.INFO -> SystemInfoPage(palette)
                            Page.HOME -> Unit
                        }
                    }
                }
            }

            // 抽屉和页面内容同一个 Box，保证遮罩一定盖在内容之上。
            CmdSheetHost(palette)
        }

        cmdEditing?.let { target ->
            CmdEditorDialog(palette, target, cmdEditingNew)
        }
        cmdPending?.let { target ->
            CmdConfirmDialog(palette, target)
        }

        if (managerPickerOpen) ManagerPickerDialog(palette) { managerPickerOpen = false }
        if (showDroid) DroidspacesDialog(palette)
    }

    @Composable
    private fun SubPageHeader(palette: Palette, current: Page) {
        val title = when (current) {
            Page.COMMANDS -> "命令"
            Page.EXTRAS -> "扩展"
            Page.ABOUT -> "关于"
            Page.MANUAL -> "使用手册"
            Page.INFO -> "设备信息"
            Page.HOME -> ""
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Txt(title, 22, palette.ink, FontWeight.Bold, modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable { page = Page.HOME },
                contentAlignment = Alignment.Center
            ) {
                Glyph(Icons.Filled.Close, null, Modifier.size(19.dp), palette.dim)
            }
        }
    }

    /* -------- 首页 -------- */

    @Composable
    private fun HomePage(palette: Palette) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp)
        ) {
            Spacer(Modifier.height(14.dp))
            HeaderRow(palette)
            Spacer(Modifier.height(16.dp))
            DeviceBlock(palette)
            Spacer(Modifier.height(14.dp))
            ProgressBlock(palette)
            Spacer(Modifier.height(12.dp))
            OutputBlock(palette, Modifier.weight(1f))
            ActionRow(palette)
        }
    }

    @Composable
    private fun HeaderRow(palette: Palette) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Txt("Snake", 30, palette.ink, FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Txt(
                        if (exploit == ExploitKind.UNSUPPORTED) "当前内核不受支持 · $kernelVersion"
                        else exploit.fullLabel,
                        11.5f,
                        palette.dim,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                    // 授权状态：能连上内置授权即视为已授权。
                    // 越狱状态不再显示——没有授权时普通 App 读不到 /proc/modules
                    //（SELinux 拒绝），su 又被 KSU 对未授权进程隐藏，只有一个
                    //「装了管理器」的弱信号，任何结论都是猜的，不如不给。
                    val authOk = binderReady && authorized
                    StatusDot(
                        if (authOk) "已授权" else "未授权",
                        if (authOk) Color(0xFF36D167) else Color(0xFFE5484D),
                        palette
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            // 关于按钮不再铺圆底：任何底色在深浅两套里都会显出一圈边，
            // 只留 ⓘ 图标本身，点按区域仍有 34dp。
            // 图标中心与 "Snake" 的字面中心齐平（像素实测：标题字面 237~318px，
            // 图标 243~312px，中心都是 277.5px）。
            Box(
                modifier = Modifier
                    .align(Alignment.Top)
                    .offset(y = (-1.5).dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable { page = Page.ABOUT },
                contentAlignment = Alignment.Center
            ) {
                Glyph(
                    Icons.Outlined.Info,
                    "关于",
                    Modifier.size(21.dp),
                    palette.ink.copy(alpha = 0.66f)
                )
            }
        }
    }

    /** 行内状态：一个小圆点 + 短标签，跟着副标题排，不单独占一行。 */
    @Composable
    private fun StatusDot(label: String, dot: Color, palette: Palette) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(5.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(4.dp))
            Txt(label, 10.5f, palette.dim, maxLines = 1)
        }
    }

    @Composable
    private fun DeviceBlock(palette: Palette) {
        Column {
            InfoRow("设备", deviceModel, palette)
            InfoRow("内核", shortKernel(kernelVersion), palette)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { managerPickerOpen = true }
                    .padding(vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Txt("管理器", 13, palette.dim, modifier = Modifier.width(64.dp))
                Txt(manager.fullLabel, 13, palette.ink, FontWeight.Medium, modifier = Modifier.weight(1f))
                Txt("切换", 12, palette.accent)
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line))
        }
    }

    @Composable
    private fun ManagerPickerDialog(palette: Palette, onDismiss: () -> Unit) {
        SnakeDialog(palette, "选择 ROOT 管理器", onDismiss) {
            managerChoices().forEach { kind ->
                val selected = kind == manager
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            selectManager(kind)
                            onDismiss()
                        }
                        .padding(horizontal = 10.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Txt(
                        kind.fullLabel,
                        14,
                        if (selected) palette.accent else palette.ink,
                        if (selected) FontWeight.Medium else FontWeight.Normal,
                        modifier = Modifier.weight(1f)
                    )
                    if (selected) Txt("当前", 11.5f, palette.accent)
                }
            }
        }
    }

    @Composable
    private fun InfoRow(label: String, value: String, palette: Palette) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Txt(label, 13, palette.dim, modifier = Modifier.width(64.dp))
                Txt(
                    value,
                    13,
                    palette.ink,
                    FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line))
        }
    }

    @Composable
    private fun ProgressBlock(palette: Palette) {
        val progress = when {
            totalMs != null -> 1f
            busy -> (stageIndex + 1f) / (STAGES.size + 1f)
            else -> 0f
        }
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Txt(
                    when {
                        totalMs != null && finishedOk == true -> "已完成"
                        totalMs != null -> "未完成"
                        busy -> STAGES[stageIndex.coerceIn(0, STAGES.lastIndex)]
                        binderReady && authorized -> "待命"
                        else -> "未授权"
                    },
                    15,
                    palette.ink,
                    FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Txt(formatDuration(totalMs ?: elapsedMs), 12, palette.dim, mono = true)
            }
            Spacer(Modifier.height(9.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(palette.line)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress.coerceIn(0.001f, 1f))
                        .fillMaxHeight()
                        .background(if (finishedOk == false) Color(0xFFE5484D) else palette.accent)
                )
            }
            Spacer(Modifier.height(10.dp))
            StageList(palette)
        }
    }

    @Composable
    private fun StageList(palette: Palette) {
        val current = if (totalMs != null) STAGES.size else stageIndex
        // 只露三行，窗口跟随当前环节下移，形成滚动感。
        val windowStart = (current - 1).coerceIn(0, (STAGES.size - 3).coerceAtLeast(0))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            STAGES.drop(windowStart).take(3).forEach { label ->
                val index = STAGES.indexOf(label)
                val state = when {
                    totalMs != null -> 2
                    index < current -> 2
                    index == current && busy -> 1
                    else -> 0
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(if (state == 1) 7.dp else 5.dp)
                            .clip(CircleShape)
                            .background(
                                when (state) {
                                    1 -> palette.accent
                                    2 -> palette.dim.copy(alpha = 0.55f)
                                    else -> palette.line
                                }
                            )
                    )
                    Spacer(Modifier.width(9.dp))
                    Txt(
                        label,
                        12,
                        when (state) {
                            1 -> palette.accent
                            2 -> palette.dim
                            else -> palette.dim.copy(alpha = 0.5f)
                        },
                        if (state == 1) FontWeight.Medium else FontWeight.Normal
                    )
                }
            }
        }
    }

    @Composable
    private fun OutputBlock(palette: Palette, modifier: Modifier = Modifier) {
        val state = rememberLazyListState()
        val snapshot = logs.toList()
        LaunchedEffect(snapshot.size) {
            if (snapshot.isNotEmpty()) state.scrollToItem(snapshot.size - 1)
        }
        Box(
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(palette.panel)
        ) {
            if (snapshot.isEmpty()) {
                Box(
                    Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Txt(
                        if (binderReady && authorized) "已就绪，点右下角开始越狱。"
                        else "尚未授权。点右下角「一键授权」；已配对过的设备只需打开「无线调试」，回到本页会自动重连。",
                        11.5f,
                        palette.dim,
                        mono = true,
                        align = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    state = state,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(snapshot) { line ->
                        Txt(line, 10.5f, palette.dim, mono = true)
                    }
                }
            }
        }
    }

    @Composable
    private fun ActionRow(palette: Palette) {
        val ready = binderReady && authorized
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 12.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GhostAction("扩展", Icons.Filled.Extension, palette) { page = Page.EXTRAS }
            GhostAction("命令", Icons.Filled.Terminal, palette) { page = Page.COMMANDS }
            val mainInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .weight(1.2f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (busy) palette.accent.copy(alpha = 0.45f) else palette.accent)
                    .pressScale(mainInteraction)
                    .clickable(
                        interactionSource = mainInteraction,
                        indication = LocalIndication.current,
                        enabled = !busy
                    ) { onAuthAction() },
                contentAlignment = Alignment.Center
            ) {
                Txt(
                    when {
                        busy -> "运行中"
                        !ready -> "一键授权"
                        else -> "一键越狱"
                    },
                    14,
                    Color.White,
                    FontWeight.Bold
                )
            }
        }
    }

    @Composable
    private fun GhostAction(
        label: String,
        icon: ImageVector,
        palette: Palette,
        onClick: () -> Unit
    ) {
        val interaction = remember { MutableInteractionSource() }
        Row(
            modifier = Modifier
                .height(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.ink.copy(alpha = 0.05f))
                .pressScale(interaction)
                .clickable(interactionSource = interaction, indication = LocalIndication.current) { onClick() }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Glyph(icon, null, Modifier.size(17.dp), palette.ink.copy(alpha = 0.8f))
            Spacer(Modifier.width(5.dp))
            Txt(label, 13, palette.ink, FontWeight.Medium)
        }
    }

    /* -------- 命令页 -------- */

    @Composable
    private fun CommandPage(palette: Palette) {
        val state = rememberLazyListState()
        val snapshot = cmdLines.toList()
        LaunchedEffect(snapshot.size) {
            if (snapshot.isNotEmpty()) state.scrollToItem(snapshot.size - 1)
        }
        val ready = binderReady && authorized
        val focusRequester = remember { FocusRequester() }
        val keyboard = LocalSoftwareKeyboardController.current
        // 输入条固定在顶部：键盘弹起时只有输出区收缩，输入框位置不动，
        // 不会再出现「一打字上面就全被顶没」的情况。
        Column(Modifier.fillMaxSize().imePadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 16.dp, top = 2.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (ready) Color(0xFF36D167) else palette.dim)
                )
                Spacer(Modifier.width(6.dp))
                Txt(
                    if (ready) "root" else "shell",
                    11,
                    if (ready) Color(0xFF36D167) else palette.dim,
                    mono = true
                )
                Spacer(Modifier.weight(1f))
                if (snapshot.isNotEmpty()) {
                    Txt("清空", 12, palette.dim, modifier = Modifier.clickable { cmdLines.clear() })
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(palette.surface)
                    .padding(start = 14.dp, end = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = cmdInput,
                    onValueChange = { cmdInput = it },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .focusRequester(focusRequester)
                        // 外接键盘 / 遥控器的物理回车也要能执行，不能只依赖软键盘的「发送」。
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown &&
                                (event.key == Key.Enter || event.key == Key.NumPadEnter)
                            ) {
                                runCommand()
                                true
                            } else {
                                false
                            }
                        },
                    singleLine = true,
                    enabled = !cmdRunning,
                    cursorBrush = SolidColor(palette.accent),
                    textStyle = TextStyle(
                        color = palette.ink,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { runCommand() }),
                    decorationBox = { inner ->
                        // # 号放进装饰层：整块输入区（含 # 号）都归 TextField 管，
                        // 点在哪里都能聚焦并自动弹出键盘。
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Txt("#", 15, palette.accent, FontWeight.Bold, mono = true)
                            Spacer(Modifier.width(9.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (cmdInput.isEmpty()) {
                                    Txt("输入命令", 13, palette.dim.copy(alpha = 0.7f), mono = true)
                                }
                                inner()
                            }
                        }
                    }
                )
                // 存为常用：只在输入框有内容时出现，点开就是编辑对话框（新建）。
                AnimatedVisibility(
                    visible = cmdInput.isNotBlank() && !cmdRunning,
                    enter = fadeIn(tween(140)),
                    exit = fadeOut(tween(120))
                ) {
                    Box(
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(palette.accent.copy(alpha = 0.13f))
                            .clickable {
                                val text = cmdInput.trim()
                                cmdEditingNew = true
                                cmdEditing = SavedCmd(
                                    id = 0L,
                                    nick = CmdStore.defaultNick(text),
                                    cmd = text,
                                    confirm = CmdStore.looksRisky(text)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Glyph(Icons.Outlined.BookmarkBorder, "存为常用", Modifier.size(17.dp), palette.accent)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.accent.copy(alpha = if (cmdRunning) 0.4f else 1f))
                        .clickable(enabled = !cmdRunning) { runCommand() },
                    contentAlignment = Alignment.Center
                ) {
                    Txt(if (cmdRunning) "…" else "\u2197", 16, Color.White, FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.panel)
            ) {
                if (snapshot.isEmpty()) {
                    Box(
                        Modifier.fillMaxSize().padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Txt("snake:/ #", 11.5f, palette.accent, mono = true)
                            Spacer(Modifier.height(6.dp))
                            Txt(
                                "输入命令后回车执行，需要 root 的指令会通过内置授权执行。",
                                11,
                                palette.dim,
                                mono = true,
                                align = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = state,
                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(snapshot) { line ->
                            when (line) {
                                is CmdLine.Input -> Txt(
                                    "snake:/ # ${line.text}",
                                    10.5f,
                                    palette.accent,
                                    mono = true
                                )
                                is CmdLine.Output -> Txt(line.text, 10.5f, palette.dim, mono = true)
                            }
                        }
                    }
                }
            }
            // 底栏只留一个入口：点开从底部升起常用命令抽屉。
            val entryInteraction = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.ink.copy(alpha = 0.055f))
                        .pressScale(entryInteraction)
                        .clickable(interactionSource = entryInteraction, indication = LocalIndication.current) {
                            keyboard?.hide()
                            cmdSheetOpen = true
                        }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Glyph(Icons.Outlined.BookmarkBorder, null, Modifier.size(16.dp), palette.accent)
                    Spacer(Modifier.width(8.dp))
                    Txt("常用命令", 13, palette.ink, FontWeight.Medium)
                    Spacer(Modifier.weight(1f))
                    if (savedCmds.isNotEmpty()) {
                        Txt("${savedCmds.size}", 11.5f, palette.dim, mono = true)
                        Spacer(Modifier.width(4.dp))
                    }
                    Glyph(Icons.Filled.KeyboardArrowUp, null, Modifier.size(17.dp), palette.dim)
                }
            }
        }
    }

    /* -------- 常用命令抽屉 -------- */

    /**
     * 抽屉：点底栏入口从下方升起，点遮罩收起。
     * 用 Animatable 而不是 AnimatedVisibility，是因为遮罩只需要淡、抽屉只需要滑，
     * 两者动画曲线不同，塞进同一个 AnimatedVisibility 里会互相迁就。
     */
    @Composable
    private fun CmdSheetHost(palette: Palette) {
        val anim = remember { Animatable(0f) }
        LaunchedEffect(cmdSheetOpen) {
            if (cmdSheetOpen) {
                anim.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
            } else {
                anim.animateTo(0f, tween(200, easing = FastOutLinearInEasing))
            }
        }
        val progress = anim.value
        // 收起且动画结束时彻底不参与布局，否则会一直拦着下面的点击。
        if (!cmdSheetOpen && progress == 0f) return

        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.46f * progress))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { cmdSheetOpen = false }
            )
            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationY = (1f - progress) * size.height
                        alpha = progress
                    }
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(if (palette.dark) Color(0xFF17191E) else Color.White)
                    .navigationBarsPadding()
                    .padding(top = 8.dp, bottom = 12.dp)
            ) {
                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 10.dp)
                        .width(34.dp)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(palette.ink.copy(alpha = 0.16f))
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Txt("常用命令", 15, palette.ink, FontWeight.Bold, modifier = Modifier.weight(1f))
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                cmdEditingNew = true
                                cmdEditing = SavedCmd(0L, "", "", false)
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Txt("＋ 新建", 12.5f, palette.accent, FontWeight.Medium)
                    }
                }
                Spacer(Modifier.height(2.dp))
                if (savedCmds.isEmpty()) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 26.dp)) {
                        Txt("还没有常用命令。", 13, palette.ink, FontWeight.Medium)
                        Spacer(Modifier.height(6.dp))
                        Txt("在输入框里输命令，点右侧书签就能存下来。", 11.5f, palette.dim)
                    }
                } else {
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 392.dp)) {
                        items(savedCmds, key = { it.id }) { item ->
                            CmdSheetRow(palette, item)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Txt(
                        "点一行直接执行 · 右侧 ⋯ 可改名、置顶或删除",
                        10.5f,
                        palette.dim,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }

    @Composable
    private fun CmdSheetRow(palette: Palette, item: SavedCmd) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { runSavedCmd(item) }
                .padding(start = 20.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Txt(item.nick, 14, palette.ink, maxLines = 1)
                Spacer(Modifier.height(3.dp))
                Txt(item.cmd, 11, palette.dim, mono = true, maxLines = 1)
            }
            Box(
                Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.accent.copy(alpha = 0.13f))
                    .clickable { runSavedCmd(item) },
                contentAlignment = Alignment.Center
            ) {
                Glyph(Icons.Filled.PlayArrow, "执行", Modifier.size(15.dp), palette.accent)
            }
            Box(
                Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable {
                        cmdEditingNew = false
                        cmdEditing = item
                    },
                contentAlignment = Alignment.Center
            ) {
                Glyph(Icons.Filled.MoreVert, "更多", Modifier.size(17.dp), palette.dim)
            }
        }
    }

    @Composable
    private fun CmdEditorDialog(palette: Palette, target: SavedCmd, isNew: Boolean) {
        var nick by remember(target.id, isNew) { mutableStateOf(target.nick) }
        var cmd by remember(target.id, isNew) { mutableStateOf(target.cmd) }
        var guarded by remember(target.id, isNew) { mutableStateOf(target.confirm) }

        SnakeDialog(palette, if (isNew) "存为常用命令" else "编辑常用命令", { cmdEditing = null }) {
            Txt("昵称", 11.5f, palette.dim)
            Spacer(Modifier.height(6.dp))
            CmdField(nick, "例如：清微信缓存", palette, mono = false) { nick = it }
            Spacer(Modifier.height(14.dp))
            Txt("命令", 11.5f, palette.dim)
            Spacer(Modifier.height(6.dp))
            CmdField(cmd, "例如：pm clear com.tencent.mm", palette, mono = true) { text ->
                cmd = text
                // 新建时跟着命令走：危险命令自动勾上确认，不用用户自己想起这件事。
                if (isNew && CmdStore.looksRisky(text)) guarded = true
            }
            Spacer(Modifier.height(8.dp))
            SwitchRow("执行前确认", guarded, palette) { guarded = it }
            if (!isNew) {
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Txt(
                        "置顶",
                        12.5f,
                        palette.dim,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                pinCommand(target.id)
                                cmdEditing = null
                            }
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                    )
                    Txt(
                        "删除",
                        12.5f,
                        Color(0xFFE5484D),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                deleteCommand(target.id)
                                cmdEditing = null
                            }
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DialogButton("取消", false, palette, Modifier.weight(1f)) { cmdEditing = null }
                DialogButton("保存", true, palette, Modifier.weight(1f)) {
                    val clean = cmd.trim()
                    if (clean.isNotEmpty()) {
                        upsertCommand(target.copy(nick = nick, cmd = clean, confirm = guarded), isNew)
                        cmdEditing = null
                    }
                }
            }
        }
    }

    @Composable
    private fun CmdConfirmDialog(palette: Palette, target: SavedCmd) {
        SnakeDialog(palette, "确认执行", { cmdPending = null }) {
            Txt("这条命令被标记为执行前需要确认：", 11.5f, palette.dim)
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.ink.copy(alpha = 0.05f))
                    .padding(12.dp)
            ) {
                Txt(target.cmd, 11.5f, palette.ink, mono = true)
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DialogButton("取消", false, palette, Modifier.weight(1f)) { cmdPending = null }
                DialogButton("执行", true, palette, Modifier.weight(1f)) {
                    val text = target.cmd
                    cmdPending = null
                    runCommand(text)
                }
            }
        }
    }

    @Composable
    private fun CmdField(
        value: String,
        placeholder: String,
        palette: Palette,
        mono: Boolean,
        onChange: (String) -> Unit
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(palette.ink.copy(alpha = 0.06f))
                .padding(horizontal = 13.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = value,
                onValueChange = onChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                cursorBrush = SolidColor(palette.accent),
                textStyle = TextStyle(
                    color = palette.ink,
                    fontSize = if (mono) 13.5.sp else 14.sp,
                    fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default
                ),
                decorationBox = { inner ->
                    Box {
                        if (value.isEmpty()) {
                            Txt(placeholder, 12.5f, palette.dim.copy(alpha = 0.7f), mono = mono)
                        }
                        inner()
                    }
                }
            )
        }
    }

    /* -------- 扩展页 -------- */

    @Composable
    private fun ExtrasPage(palette: Palette) {
        LaunchedEffect(Unit) {
            if (!supportsUniversal()) {
                universalLoaded = false
                return@LaunchedEffect
            }
            val (rc, text) = withContext(Dispatchers.IO) {
                runRootCommand("cat /proc/kernelsu_manager", 20)
            }
            universalLoaded = rc == 0 && text.isNotEmpty()
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { page = Page.INFO }
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Txt("设备信息", 14, palette.ink, FontWeight.Medium)
                    Spacer(Modifier.height(3.dp))
                    Txt("系统 / CPU / 内存 / 存储 / 电池 / 网络 / 传感器", 11.5f, palette.dim)
                }
                Txt("查看", 12, palette.accent)
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line))
            Spacer(Modifier.height(6.dp))
            if (exploit != ExploitKind.UNSUPPORTED) {
                if (!isVivoV2505a()) {
                    SwitchRow("越狱后禁用安全弹窗", antiRootGuard, palette) { updateAntiRootGuard(it) }
                }
                SwitchRow("越狱后软重启", softRebootAfter, palette) { updateSoftRebootAfter(it) }
                if (!isVivoV2505a()) {
                    SwitchRow("越狱后卸载内核安全防护", unloadGuard, palette) { updateUnloadGuard(it) }
                }
            }
            if (supportsSusfs()) {
                SwitchRow("SUSFS 支持", susfsSupport, palette) { updateSusfsSupport(it) }
            }
            if (exploit == ExploitKind.CVE61821) {
                SwitchRow("VFS 支持", vfsSupport, palette) { updateVfsSupport(it) }
            }
            if (supportsUniversal() && universalLoaded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !hotSwitchBusy) {
                            val list = hotManagerChoices()
                            val next = list[(list.indexOf(hotManager) + 1) % list.size]
                            hotManager = next
                            switchHotManager(next)
                        }
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Txt("管理器热切换", 14, palette.ink)
                        if (hotSwitchBusy) {
                            Spacer(Modifier.height(2.dp))
                            Txt("正在切换…", 11.5f, palette.dim)
                        }
                    }
                    Txt(hotManager.fullLabel, 13, palette.accent, FontWeight.Medium)
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line))
            }
            hotSwitchError?.let {
                Spacer(Modifier.height(8.dp))
                Txt(it, 11.5f, Color(0xFFE5484D), mono = true)
            }
            if (exploit == ExploitKind.CVE61821) {
                Spacer(Modifier.height(24.dp))
                Txt("DROIDSPACES", 10.5f, palette.dim, FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Txt(
                    "下载最新的 droidspaces_lkm 模块到 Download/Snake，之后到内核管理器里刷入。",
                    12,
                    palette.dim
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.ink.copy(alpha = 0.05f))
                        .clickable { openDroidspacesDialog() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Glyph(Icons.Filled.Download, null, Modifier.size(16.dp), palette.accent)
                    Spacer(Modifier.width(7.dp))
                    Txt("下载模块", 13, palette.ink, FontWeight.Medium)
                }
            }
            Spacer(Modifier.height(24.dp))
            Txt("以上开关在下次越狱时生效。", 11.5f, palette.dim)
            Spacer(Modifier.height(20.dp))
        }
    }

    @Composable
    private fun SwitchRow(
        label: String,
        checked: Boolean,
        palette: Palette,
        onChange: (Boolean) -> Unit
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onChange(!checked) }
                    .padding(vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Txt(label, 14, palette.ink, modifier = Modifier.weight(1f))
                SnakeSwitch(checked, palette) { onChange(it) }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line))
        }
    }

    @Composable
    private fun SnakeSwitch(checked: Boolean, palette: Palette, onChange: (Boolean) -> Unit) {
        val offset by animateDpAsState(if (checked) 18.dp else 0.dp, label = "knob")
        Box(
            modifier = Modifier
                .size(44.dp, 26.dp)
                .clip(CircleShape)
                .background(if (checked) palette.accent else palette.ink.copy(alpha = 0.14f))
                .clickable { onChange(!checked) }
                .padding(3.dp)
        ) {
            Box(
                Modifier
                    .offset(x = offset)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }

    /* -------- 设备信息页 --------
     * 数据项覆盖范围参考 Athena (Apache-2.0) 与 SysInfo (MIT) 的公开功能，
     * 读取实现为本项目独立编写的只读采集，不复制其源码。 */

    private data class SysInfoItem(val label: String, val value: String)
    private data class SysInfoSection(val title: String, val items: List<SysInfoItem>)

    @Composable
    private fun SystemInfoPage(palette: Palette) {
        val context = LocalContext.current
        var sections by remember { mutableStateOf<List<SysInfoSection>>(emptyList()) }
        var loading by remember { mutableStateOf(true) }
        var tick by remember { mutableStateOf(0) }
        val prefs = remember { context.getSharedPreferences("pyb110", Context.MODE_PRIVATE) }
        var order by remember {
            mutableStateOf(
                prefs.getString("sysinfo_order", "").orEmpty()
                    .split("\n").filter { it.isNotBlank() }
            )
        }
        var hidden by remember {
            mutableStateOf(
                prefs.getString("sysinfo_hidden", "").orEmpty()
                    .split("\n").filter { it.isNotBlank() }.toSet()
            )
        }
        var orderOpen by remember { mutableStateOf(false) }
        val allOrdered = remember(sections, order) {
            sections.sortedWith(
                compareBy(
                    { s ->
                        val i = order.indexOf(s.title)
                        if (i >= 0) i else 1000 + sysInfoOrderIndex(s.title)
                    },
                    { it.title }
                )
            )
        }
        val ordered = remember(allOrdered, hidden) {
            allOrdered.filter { it.title !in hidden }
        }
        val permLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { tick++ }
        LaunchedEffect(Unit) {
            val needed = arrayOf(
                Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
            val missing = needed.filter {
                context.checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
            }
            if (missing.isNotEmpty()) permLauncher.launch(missing.toTypedArray())
        }
        LaunchedEffect(tick) {
            loading = true
            sections = withContext(Dispatchers.IO) { collectSystemInfo(context) }
            loading = false
        }
        fun valueOf(title: String, label: String): String? =
            sections.firstOrNull { it.title == title }?.items?.firstOrNull { it.label == label }?.value

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Txt("只读采集 · 不修改系统设置", 11.5f, palette.dim, modifier = Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.ink.copy(alpha = 0.06f))
                            .clickable { orderOpen = true }
                            .padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Glyph(Icons.Filled.Sort, null, Modifier.size(13.dp), palette.ink.copy(alpha = 0.8f))
                        Spacer(Modifier.width(4.dp))
                        Txt("排序", 11.5f, palette.ink.copy(alpha = 0.85f), FontWeight.Medium)
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.accent.copy(alpha = 0.12f))
                            .clickable { tick++ }
                            .padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Glyph(Icons.Filled.Refresh, null, Modifier.size(13.dp), palette.accent)
                        Spacer(Modifier.width(4.dp))
                        Txt("刷新", 11.5f, palette.accent, FontWeight.Medium)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            if (loading && sections.isEmpty()) {
                Txt("正在读取设备信息…", 13, palette.dim)
            }
            if (sections.isNotEmpty()) {
                val model = valueOf("设备与系统", "型号") ?: "未知设备"
                val os = valueOf("设备与系统", "系统") ?: "Android"
                val soc = valueOf("SoC 与 CPU", "SoC")
                val cores = valueOf("SoC 与 CPU", "核心数")
                val ram = valueOf("内存", "总内存")
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(palette.surface, palette.panel)))
                        .padding(18.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Txt(model, 21, palette.ink, FontWeight.Bold)
                                Spacer(Modifier.height(3.dp))
                                Txt(os, 12, palette.dim)
                            }
                            Box(
                                Modifier.size(46.dp).clip(RoundedCornerShape(14.dp))
                                    .background(palette.accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Glyph(Icons.Filled.PhoneAndroid, null, Modifier.size(25.dp), palette.accent)
                            }
                        }
                        if (soc != null || cores != null || ram != null) {
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                soc?.let { InfoPill(it, palette) }
                                cores?.let { InfoPill(it, palette) }
                                ram?.let { InfoPill(it, palette) }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                ordered.forEach { section ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(28.dp).clip(RoundedCornerShape(9.dp))
                                .background(palette.accent.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Glyph(sysInfoIcon(section.title), null, Modifier.size(16.dp), palette.accent)
                        }
                        Spacer(Modifier.width(9.dp))
                        Txt(section.title, 12.5f, palette.ink, FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.panel)
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Column {
                            section.items.forEachIndexed { idx, item ->
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Txt(item.label, 11.5f, palette.dim, modifier = Modifier.width(92.dp))
                                    Txt(item.value, 12, palette.ink, modifier = Modifier.weight(1f))
                                }
                                if (idx != section.items.lastIndex) {
                                    Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line.copy(alpha = 0.45f)))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        if (orderOpen) {
            SysInfoOrderDialog(
                palette = palette,
                titles = allOrdered.map { it.title },
                hidden = hidden,
                onDismiss = { orderOpen = false },
                onSave = { newOrder, newHidden ->
                    order = newOrder
                    hidden = newHidden
                    prefs.edit()
                        .putString("sysinfo_order", newOrder.joinToString("\n"))
                        .putString("sysinfo_hidden", newHidden.joinToString("\n"))
                        .apply()
                }
            )
        }
    }

    @Composable
    private fun SysInfoOrderDialog(
        palette: Palette,
        titles: List<String>,
        hidden: Set<String>,
        onDismiss: () -> Unit,
        onSave: (List<String>, Set<String>) -> Unit
    ) {
        var list by remember(titles) { mutableStateOf(titles) }
        var hiddenSet by remember(hidden) { mutableStateOf(hidden) }
        var dragIndex by remember { mutableStateOf(-1) }
        var dragOffset by remember { mutableStateOf(0f) }
        var dragPointerY by remember { mutableStateOf(0f) }
        var viewportPx by remember { mutableStateOf(0) }
        val rowHeight = 46.dp
        val density = LocalDensity.current
        val rowPx = with(density) { rowHeight.toPx() }
        val scrollState = rememberScrollState()

        fun swapDrag(step: Int) {
            val idx = dragIndex
            val j = idx + step
            if (idx < 0 || j !in list.indices) return
            list = list.toMutableList().also {
                val t = it[idx]; it[idx] = it[j]; it[j] = t
            }
            dragIndex = j
            dragOffset -= step * rowPx
        }

        fun applyDragOffset() {
            while (dragOffset > rowPx * 0.55f && dragIndex < list.lastIndex) swapDrag(1)
            while (dragOffset < -rowPx * 0.55f && dragIndex > 0) swapDrag(-1)
        }

        // 拖动靠近上下边缘时自动滚动列表
        LaunchedEffect(dragIndex) {
            if (dragIndex < 0) return@LaunchedEffect
            val edge = with(density) { 48.dp.toPx() }
            val maxStep = with(density) { 9.dp.toPx() }
            while (true) {
                withFrameNanos { }
                val h = viewportPx
                if (h <= 0) continue
                val y = dragPointerY - scrollState.value
                val delta = when {
                    y < edge -> -maxStep * ((edge - y) / edge).coerceIn(0f, 1f)
                    y > h - edge -> maxStep * ((y - (h - edge)) / edge).coerceIn(0f, 1f)
                    else -> 0f
                }
                if (delta != 0f) {
                    val consumed = scrollState.scrollBy(delta)
                    if (consumed != 0f) {
                        // 内容随滚动移动后，手指在内容坐标系里的位置同步变化
                        dragOffset += consumed
                        dragPointerY += consumed
                        applyDragOffset()
                    }
                }
            }
        }

        SnakeDialog(palette, "模块顺序", onDismiss) {
            Column {
                Txt("长按任意一行拖动排序，右侧眼睛可隐藏模块，保存后长期生效。", 11.5f, palette.dim)
                Spacer(Modifier.height(8.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .onSizeChanged { viewportPx = it.height }
                        .verticalScroll(scrollState, enabled = dragIndex < 0)
                        .pointerInput(Unit) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { pos ->
                                    if (list.isNotEmpty()) {
                                        // pointerInput 位于滚动内容内，pos.y 已是内容坐标
                                        val idx = (pos.y / rowPx).toInt().coerceIn(0, list.lastIndex)
                                        dragIndex = idx
                                        dragOffset = 0f
                                        dragPointerY = pos.y
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragPointerY = change.position.y
                                    if (dragIndex >= 0) {
                                        dragOffset += dragAmount.y
                                        applyDragOffset()
                                    }
                                },
                                onDragEnd = { dragIndex = -1; dragOffset = 0f },
                                onDragCancel = { dragIndex = -1; dragOffset = 0f }
                            )
                        }
                ) {
                    list.forEachIndexed { i, title ->
                        val dragging = i == dragIndex
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(rowHeight)
                                .zIndex(if (dragging) 1f else 0f)
                                .graphicsLayer {
                                    translationY = if (dragging) dragOffset else 0f
                                    scaleX = if (dragging) 1.02f else 1f
                                    scaleY = if (dragging) 1.02f else 1f
                                    shadowElevation = if (dragging) 8.dp.toPx() else 0f
                                    shape = RoundedCornerShape(12.dp)
                                    alpha = if (dragging) 0.96f else 1f
                                }
                        ) {
                            Row(
                                Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (dragging) palette.accent.copy(alpha = 0.14f) else Color.Transparent,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier.width(26.dp).fillMaxHeight(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Glyph(
                                        Icons.Filled.DragHandle, null, Modifier.size(18.dp),
                                        if (dragging) palette.accent else palette.dim.copy(alpha = 0.55f)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                val isHidden = title in hiddenSet
                                Txt(
                                    title, 12.5f,
                                    when {
                                        dragging -> palette.accent
                                        isHidden -> palette.dim.copy(alpha = 0.5f)
                                        else -> palette.ink
                                    },
                                    if (dragging) FontWeight.Medium else FontWeight.Normal,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    Modifier
                                        .width(40.dp)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            hiddenSet = if (isHidden) hiddenSet - title else hiddenSet + title
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Glyph(
                                        if (isHidden) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        null,
                                        Modifier.size(18.dp),
                                        if (isHidden) palette.dim.copy(alpha = 0.45f) else palette.accent
                                    )
                                }
                            }
                            if (!dragging && i != list.lastIndex) {
                                Box(
                                    Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp)
                                        .height(1.dp)
                                        .background(palette.line.copy(alpha = 0.4f))
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Txt(
                        "恢复默认", 12, palette.dim, FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                list = SYSINFO_DEFAULT_ORDER.filter { it in titles } +
                                    titles.filter { it !in SYSINFO_DEFAULT_ORDER }
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.accent)
                            .clickable { onSave(list, hiddenSet); onDismiss() }
                            .padding(horizontal = 18.dp, vertical = 8.dp)
                    ) {
                        Txt("保存", 12, Color.White, FontWeight.Medium)
                    }
                }
            }
        }
    }

    @Composable
    private fun InfoPill(text: String, palette: Palette) {
        Box(
            Modifier.clip(RoundedCornerShape(50)).background(palette.ink.copy(alpha = 0.06f))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Txt(text, 10.5f, palette.ink.copy(alpha = 0.85f), FontWeight.Medium, maxLines = 1)
        }
    }

    private fun sysInfoIcon(title: String): ImageVector = when {
        title.contains("设备") -> Icons.Filled.PhoneAndroid
        title.contains("CPU") -> Icons.Filled.DeveloperBoard
        title.contains("内存") -> Icons.Filled.Memory
        title.contains("存储") -> Icons.Filled.Storage
        title.contains("电池") -> Icons.Filled.BatteryFull
        title.contains("屏幕") -> Icons.Filled.Smartphone
        title.contains("蜂窝") -> Icons.Filled.CellTower
        title.contains("网络") -> Icons.Filled.Wifi
        title.contains("传感器") -> Icons.Filled.Sensors
        title.contains("相机") -> Icons.Filled.PhotoCamera
        title.contains("内核") -> Icons.Filled.Security
        title.contains("温度") -> Icons.Filled.Thermostat
        title.contains("音频") -> Icons.Filled.VolumeUp
        title.contains("定位") -> Icons.Filled.LocationOn
        title.contains("应用") -> Icons.Filled.Apps
        else -> Icons.Outlined.Info
    }

    private fun sensorTypeName(type: Int): String = when (type) {
        android.hardware.Sensor.TYPE_ACCELEROMETER -> "加速度计"
        android.hardware.Sensor.TYPE_MAGNETIC_FIELD -> "磁力计"
        android.hardware.Sensor.TYPE_ORIENTATION -> "方向"
        android.hardware.Sensor.TYPE_GYROSCOPE -> "陀螺仪"
        android.hardware.Sensor.TYPE_LIGHT -> "光线感应"
        android.hardware.Sensor.TYPE_PRESSURE -> "气压计"
        android.hardware.Sensor.TYPE_TEMPERATURE -> "温度（旧）"
        android.hardware.Sensor.TYPE_PROXIMITY -> "距离感应"
        android.hardware.Sensor.TYPE_GRAVITY -> "重力"
        android.hardware.Sensor.TYPE_LINEAR_ACCELERATION -> "线性加速度"
        android.hardware.Sensor.TYPE_ROTATION_VECTOR -> "旋转矢量"
        android.hardware.Sensor.TYPE_RELATIVE_HUMIDITY -> "相对湿度"
        android.hardware.Sensor.TYPE_AMBIENT_TEMPERATURE -> "环境温度"
        android.hardware.Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED -> "未校准磁力计"
        android.hardware.Sensor.TYPE_GAME_ROTATION_VECTOR -> "游戏旋转矢量"
        android.hardware.Sensor.TYPE_GYROSCOPE_UNCALIBRATED -> "未校准陀螺仪"
        android.hardware.Sensor.TYPE_SIGNIFICANT_MOTION -> "显著运动"
        android.hardware.Sensor.TYPE_STEP_DETECTOR -> "计步检测"
        android.hardware.Sensor.TYPE_STEP_COUNTER -> "计步器"
        android.hardware.Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> "地磁旋转矢量"
        android.hardware.Sensor.TYPE_HEART_RATE -> "心率"
        android.hardware.Sensor.TYPE_POSE_6DOF -> "6DoF 姿态"
        android.hardware.Sensor.TYPE_STATIONARY_DETECT -> "静止检测"
        android.hardware.Sensor.TYPE_MOTION_DETECT -> "运动检测"
        android.hardware.Sensor.TYPE_HEART_BEAT -> "心跳"
        android.hardware.Sensor.TYPE_LOW_LATENCY_OFFBODY_DETECT -> "低延迟离体检测"
        android.hardware.Sensor.TYPE_ACCELEROMETER_UNCALIBRATED -> "未校准加速度计"
        android.hardware.Sensor.TYPE_ACCELEROMETER_LIMITED_AXES -> "受限轴加速度计"
        android.hardware.Sensor.TYPE_ACCELEROMETER_LIMITED_AXES_UNCALIBRATED -> "受限轴未校准加速度计"
        android.hardware.Sensor.TYPE_GYROSCOPE_LIMITED_AXES -> "受限轴陀螺仪"
        android.hardware.Sensor.TYPE_GYROSCOPE_LIMITED_AXES_UNCALIBRATED -> "受限轴未校准陀螺仪"
        android.hardware.Sensor.TYPE_HINGE_ANGLE -> "铰链角度"
        android.hardware.Sensor.TYPE_HEAD_TRACKER -> "头部追踪"
        android.hardware.Sensor.TYPE_HEADING -> "航向"
        else -> "厂商自定义（$type）"
    }

    private data class GnssSnapshot(
        val total: Int,
        val used: Int,
        val byType: List<Triple<Int, Int, Int>>
    )

    /** 注册一次 GNSS 状态回调并主动触发一次定位，等设备上报一帧后汇总各星座卫星数。 */
    private fun waitGnssStatus(context: Context, lm: LocationManager): GnssSnapshot? {
        val latch = CountDownLatch(1)
        var snapshot: GnssSnapshot? = null
        val callback = object : GnssStatus.Callback() {
            override fun onSatelliteStatusChanged(status: GnssStatus) {
                if (latch.count == 0L) return
                val total = status.satelliteCount
                var used = 0
                val counts = LinkedHashMap<Int, IntArray>()
                for (i in 0 until total) {
                    val type = runCatching { status.getConstellationType(i) }.getOrDefault(GnssStatus.CONSTELLATION_UNKNOWN)
                    val inFix = runCatching { status.usedInFix(i) }.getOrDefault(false)
                    val arr = counts.getOrPut(type) { intArrayOf(0, 0) }
                    arr[0] += 1
                    if (inFix) {
                        arr[1] += 1
                        used += 1
                    }
                }
                snapshot = GnssSnapshot(
                    total = total,
                    used = used,
                    byType = counts.map { (type, arr) -> Triple(type, arr[0], arr[1]) }
                )
                latch.countDown()
            }
        }
        val registered = runCatching {
            lm.registerGnssStatusCallback(context.mainExecutor, callback)
        }.getOrDefault(false)
        if (!registered) return null
        // 部分机型只有存在定位请求时才启动 GNSS 引擎并上报卫星状态
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
        }
        val requested = runCatching {
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0L, 0f, listener, Looper.getMainLooper())
            true
        }.getOrDefault(false)
        try {
            latch.await(4500, TimeUnit.MILLISECONDS)
        } catch (_: InterruptedException) {
        } finally {
            runCatching { lm.unregisterGnssStatusCallback(callback) }
            if (requested) runCatching { lm.removeUpdates(listener) }
        }
        return snapshot
    }

    private fun collectSystemInfo(context: Context): List<SysInfoSection> {
        fun readText(path: String): String? = runCatching {
            val f = File(path)
            if (f.isFile && f.canRead()) f.readText().trim().takeIf { it.isNotEmpty() } else null
        }.getOrNull()
        fun readLong(path: String): Long? = readText(path)?.toLongOrNull()
        fun humanBytes(v: Long): String {
            if (v <= 0) return "0 B"
            val gb = v / 1024.0 / 1024.0 / 1024.0
            return if (gb >= 1.0) String.format(Locale.US, "%.1f GB", gb)
            else String.format(Locale.US, "%.0f MB", v / 1024.0 / 1024.0)
        }
        fun humanUptime(ms: Long): String {
            val sec = ms / 1000
            val d = sec / 86400
            val h = (sec % 86400) / 3600
            val m = (sec % 3600) / 60
            return if (d > 0) "${d}天 ${h}小时 ${m}分" else "${h}小时 ${m}分"
        }
        fun humanFreq(khz: Long): String =
            if (khz >= 1_000_000) String.format(Locale.US, "%.2f GHz", khz / 1_000_000.0)
            else String.format(Locale.US, "%.0f MHz", khz / 1000.0)

        val props = runCatching {
            val p = ProcessBuilder("/system/bin/getprop").redirectErrorStream(true).start()
            val out = p.inputStream.bufferedReader().readText()
            p.waitFor()
            Regex("^\\[(.+?)]\\s*:\\s*\\[(.*)]$", RegexOption.MULTILINE)
                .findAll(out)
                .associate { it.groupValues[1] to it.groupValues[2] }
        }.getOrDefault(emptyMap())

        val sections = mutableListOf<SysInfoSection>()

        // 设备与系统
        val dev = mutableListOf<SysInfoItem>()
        dev += SysInfoItem("型号", "${Build.MANUFACTURER} ${Build.MODEL}".trim())
        dev += SysInfoItem("代号", "${Build.DEVICE} / ${Build.BOARD}")
        dev += SysInfoItem("系统", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        if (Build.VERSION.SECURITY_PATCH.isNotBlank())
            dev += SysInfoItem("安全补丁", Build.VERSION.SECURITY_PATCH)
        dev += SysInfoItem("构建", "${Build.ID} · ${Build.DISPLAY}")
        dev += SysInfoItem("ABI", Build.SUPPORTED_ABIS.joinToString(", "))
        dev += SysInfoItem("指纹", Build.FINGERPRINT)
        dev += SysInfoItem("运行时间", humanUptime(SystemClock.elapsedRealtime()))
        sections += SysInfoSection("设备与系统", dev)

        // SoC / CPU
        val cpu = mutableListOf<SysInfoItem>()
        cpu += SysInfoItem("SoC", props["ro.soc.model"] ?: props["ro.board.platform"] ?: "未知")
        cpu += SysInfoItem("硬件", props["ro.hardware"] ?: Build.HARDWARE)
        cpu += SysInfoItem("核心数", "${Runtime.getRuntime().availableProcessors()} 核")
        cpu += SysInfoItem("架构", Build.SUPPORTED_ABIS.firstOrNull() ?: "未知")
        val minFreq = readLong("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_min_freq") ?: 0L
        val maxFreq = readLong("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq") ?: 0L
        if (maxFreq > 0) cpu += SysInfoItem("频率范围", "${humanFreq(minFreq)} – ${humanFreq(maxFreq)}")
        readText("/sys/devices/system/cpu/cpu0/cpufreq/scaling_governor")?.let {
            cpu += SysInfoItem("调度器", it)
        }
        cpu += SysInfoItem("GPU", props["ro.hardware.egl"] ?: props["ro.hardware.vulkan"] ?: "未知")
        props["ro.soc.manufacturer"]?.takeIf { it.isNotBlank() }?.let { cpu += SysInfoItem("SoC 厂商", it) }
        props["ro.hardware.vulkan"]?.takeIf { it.isNotBlank() }?.let { cpu += SysInfoItem("Vulkan", it) }
        props["ro.opengles.version"]?.toIntOrNull()?.let { v ->
            cpu += SysInfoItem("OpenGL ES", "${v shr 16}.${v and 0xffff}")
        }
        val clusterFreqs = (0 until Runtime.getRuntime().availableProcessors()).mapNotNull { i ->
            readLong("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq")
        }
        if (clusterFreqs.isNotEmpty()) {
            val grouped = clusterFreqs.groupingBy { it }.eachCount().entries.sortedBy { it.key }
            cpu += SysInfoItem("核心配置", grouped.joinToString(" + ") { "${it.value}×${humanFreq(it.key)}" })
        }
        sections += SysInfoSection("SoC 与 CPU", cpu)

        // 内存
        val mem = mutableListOf<SysInfoItem>()
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val mi = ActivityManager.MemoryInfo()
        if (am != null) {
            runCatching { am.getMemoryInfo(mi) }
            if (mi.totalMem > 0) {
                mem += SysInfoItem("总内存", humanBytes(mi.totalMem))
                mem += SysInfoItem("已用", humanBytes(mi.totalMem - mi.availMem))
                mem += SysInfoItem("可用", humanBytes(mi.availMem))
                mem += SysInfoItem("低内存阈值", humanBytes(mi.threshold))
            }
            mem += SysInfoItem("当前低内存", if (mi.lowMemory) "是" else "否")
            mem += SysInfoItem("应用堆上限", "${am.memoryClass} MB")
            if (am.largeMemoryClass != am.memoryClass) {
                mem += SysInfoItem("大内存堆上限", "${am.largeMemoryClass} MB")
            }
        }
        readText("/proc/meminfo")?.let { text ->
            val map = text.lineSequence().mapNotNull { line ->
                val p = line.split(":", limit = 2)
                if (p.size == 2) p[0].trim() to p[1].trim() else null
            }.toMap()
            map["SwapTotal"]?.split(" ")?.firstOrNull()?.toLongOrNull()?.let { sw ->
                val free = map["SwapFree"]?.split(" ")?.firstOrNull()?.toLongOrNull() ?: 0L
                if (sw > 0) mem += SysInfoItem("交换分区", "${humanBytes((sw - free) * 1024)} / ${humanBytes(sw * 1024)}")
            }
        }
        if (mem.isNotEmpty()) sections += SysInfoSection("内存", mem)

        // 存储
        val sto = mutableListOf<SysInfoItem>()
        runCatching {
            val st = StatFs(Environment.getDataDirectory().absolutePath)
            val total = st.totalBytes
            val avail = st.availableBytes
            val used = (total - avail).coerceAtLeast(0)
            sto += SysInfoItem("数据分区", "${humanBytes(used)} / ${humanBytes(total)}")
            sto += SysInfoItem("可用", humanBytes(avail))
            if (total > 0) sto += SysInfoItem("使用率", "${used * 100 / total}%")
        }
        if (sto.isNotEmpty()) sections += SysInfoSection("存储", sto)

        // 电池
        var batteryTempC: Double? = null
        val bat = mutableListOf<SysInfoItem>()
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val bi = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = bi?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)?.takeIf { it >= 0 }
            ?: bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it in 0..100 }
        val scale = bi?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        if (level != null && scale > 0) bat += SysInfoItem("电量", "${level * 100 / scale}%")
        val status = when (bi?.getIntExtra(BatteryManager.EXTRA_STATUS, -1)) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "充电中"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "放电中"
            BatteryManager.BATTERY_STATUS_FULL -> "已充满"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "未充电"
            else -> null
        }
        if (status != null) bat += SysInfoItem("状态", status)
        val temp = bi?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
        if (temp != null && temp != Int.MIN_VALUE) {
            batteryTempC = temp / 10.0
            bat += SysInfoItem("温度", String.format(Locale.US, "%.1f °C", temp / 10.0))
        }
        val volt = bi?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
        if (volt != null && volt > 0) bat += SysInfoItem("电压", String.format(Locale.US, "%.2f V", volt / 1000.0))
        val health = when (bi?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "良好"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "过热"
            BatteryManager.BATTERY_HEALTH_DEAD -> "耗尽"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "过压"
            BatteryManager.BATTERY_HEALTH_COLD -> "过冷"
            else -> null
        }
        if (health != null) bat += SysInfoItem("健康", health)
        bi?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.takeIf { it.isNotBlank() }?.let {
            bat += SysInfoItem("材质", it)
        }
        runCatching {
            val cur = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
            if (cur != null && cur != Int.MIN_VALUE && cur != 0) {
                bat += SysInfoItem("电流", String.format(Locale.US, "%+.0f mA", cur / 1000.0))
            }
        }
        val plugged = bi?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val plugLabel = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "电源适配器"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "无线充电"
            else -> null
        }
        if (plugLabel != null) bat += SysInfoItem("供电方式", plugLabel)
        readLong("/sys/class/power_supply/battery/charge_full")?.takeIf { it > 0 }?.let {
            bat += SysInfoItem("实际容量", "${it / 1000} mAh")
        }
        readLong("/sys/class/power_supply/battery/charge_full_design")?.takeIf { it > 0 }?.let {
            bat += SysInfoItem("设计容量", "${it / 1000} mAh")
        }
        readLong("/sys/class/power_supply/battery/cycle_count")?.let {
            bat += SysInfoItem("循环次数", "$it 次")
        }
        if (bat.isNotEmpty()) sections += SysInfoSection("电池", bat)

        // 屏幕
        val disp = mutableListOf<SysInfoItem>()
        val dm = context.resources.displayMetrics
        disp += SysInfoItem("分辨率", "${dm.widthPixels} × ${dm.heightPixels}")
        disp += SysInfoItem("密度", "${dm.densityDpi} dpi")
        runCatching { context.display?.refreshRate }.getOrNull()?.takeIf { it > 0f }?.let {
            disp += SysInfoItem("刷新率", String.format(Locale.US, "%.0f Hz", it))
        }
        val xdpi = dm.xdpi.toDouble()
        val ydpi = dm.ydpi.toDouble()
        if (xdpi > 0 && ydpi > 0) {
            val inch = Math.hypot(dm.widthPixels / xdpi, dm.heightPixels / ydpi)
            disp += SysInfoItem("屏幕尺寸", String.format(Locale.US, "%.2f 英寸", inch))
        }
        val rates = runCatching {
            context.display?.supportedModes?.map { it.refreshRate }?.distinct()?.sorted()
        }.getOrNull()
        if (!rates.isNullOrEmpty()) {
            disp += SysInfoItem("支持刷新率", rates.joinToString(" / ") { String.format(Locale.US, "%.0f", it) } + " Hz")
        }
        val hdr = runCatching {
            context.display?.hdrCapabilities?.supportedHdrTypes?.map { t ->
                when (t) {
                    1 -> "Dolby Vision"
                    2 -> "HDR10"
                    3 -> "HLG"
                    4 -> "HDR10+"
                    else -> "Type $t"
                }
            }
        }.getOrNull()
        if (!hdr.isNullOrEmpty()) disp += SysInfoItem("HDR", hdr.joinToString(" / "))
        sections += SysInfoSection("屏幕", disp)

        // 网络
        val net = mutableListOf<SysInfoItem>()
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val active = runCatching { cm?.activeNetwork }.getOrNull()
        val caps = active?.let { runCatching { cm?.getNetworkCapabilities(it) }.getOrNull() }
        val type = when {
            caps == null -> "未连接"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "蜂窝网络"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "以太网"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
            else -> "其他"
        }
        net += SysInfoItem("连接", type)
        active?.let { runCatching { cm?.getLinkProperties(it) }.getOrNull() }?.let { lp: LinkProperties ->
            lp.linkAddresses.firstOrNull()?.address?.hostAddress?.let { net += SysInfoItem("本机地址", it) }
            lp.dnsServers.takeIf { it.isNotEmpty() }?.let { net += SysInfoItem("DNS", it.joinToString(", ") { d -> d.hostAddress ?: "" }) }
            lp.interfaceName?.takeIf { it.isNotBlank() }?.let { net += SysInfoItem("接口", it) }
            if (lp.mtu > 0) net += SysInfoItem("MTU", lp.mtu.toString())
        }
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        runCatching { tm?.networkOperatorName }.getOrNull()?.takeIf { it.isNotBlank() }?.let { net += SysInfoItem("运营商", it) }
            ?: runCatching { tm?.simOperatorName }.getOrNull()?.takeIf { it.isNotBlank() }?.let { net += SysInfoItem("运营商", it) }
        runCatching { tm?.dataNetworkType }.getOrNull()?.takeIf { it != 0 }?.let { nt ->
            val name = when (nt) {
                13 -> "LTE"
                19 -> "LTE-CA"
                20 -> "NR 5G"
                18 -> "IWLAN"
                else -> "类型 $nt"
            }
            net += SysInfoItem("移动数据", name)
        }
        runCatching { tm?.signalStrength?.level }.getOrNull()?.takeIf { it in 0..4 }?.let {
            net += SysInfoItem("信号强度", "$it / 4")
        }
        runCatching {
            val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val wi = wifi?.connectionInfo
            if (wi != null && wi.networkId != -1) {
                val ssid = wi.ssid?.trim('"')?.takeIf { it.isNotBlank() && it != "<unknown ssid>" }
                if (ssid != null) net += SysInfoItem("Wi-Fi 名称", ssid)
                if (wi.frequency > 0) {
                    val band = when {
                        wi.frequency in 2400..2500 -> "2.4 GHz"
                        wi.frequency in 4900..5900 -> "5 GHz"
                        wi.frequency >= 5925 -> "6 GHz"
                        else -> "${wi.frequency} MHz"
                    }
                    net += SysInfoItem("Wi-Fi 频段", band)
                    val ch = when {
                        wi.frequency in 2412..2484 -> (wi.frequency - 2407) / 5
                        wi.frequency in 5170..5885 -> (wi.frequency - 5000) / 5
                        wi.frequency >= 5955 -> (wi.frequency - 5950) / 5
                        else -> 0
                    }
                    if (ch > 0) net += SysInfoItem("Wi-Fi 信道", "$ch（${wi.frequency} MHz）")
                }
                val gen = when (wi.wifiStandard) {
                    8 -> "Wi-Fi 7（802.11be）"
                    6 -> if (wi.frequency >= 5925) "Wi-Fi 6E（802.11ax）" else "Wi-Fi 6（802.11ax）"
                    5 -> "Wi-Fi 5（802.11ac）"
                    4 -> "Wi-Fi 4（802.11n）"
                    7 -> "WiGig（802.11ad）"
                    1 -> "802.11a/b/g（旧标准）"
                    else -> null
                }
                if (gen != null) net += SysInfoItem("Wi-Fi 代际", gen)
                if (wi.linkSpeed > 0) net += SysInfoItem("Wi-Fi 速率", "${wi.linkSpeed} Mbps")
                if (wi.rssi != 0) net += SysInfoItem("Wi-Fi 信号", "${wi.rssi} dBm")
            }
        }
        sections += SysInfoSection("网络", net)

        // 蜂窝频段：先走公开 Telephony API（仅需运行时权限），失败再回退 root dumpsys
        val cell = mutableListOf<SysInfoItem>()
        var cellDone = false
        val tele = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val cellInfos = runCatching { tele?.allCellInfo }.getOrNull().orEmpty()
        if (cellInfos.isNotEmpty()) {
            val serving = cellInfos.filter { it.isRegistered }.ifEmpty { cellInfos }
            val nr = serving.filterIsInstance<CellInfoNr>().firstOrNull()
            val lte = serving.filterIsInstance<CellInfoLte>().firstOrNull()
            val nrCid = nr?.cellIdentity as? android.telephony.CellIdentityNr
            val lteCid = lte?.cellIdentity as? android.telephony.CellIdentityLte
            if (nrCid != null) {
                val bands: List<Int> = runCatching<List<Int>?> { nrCid.bands?.toList() }.getOrNull().orEmpty()
                val arfcn: Int? = runCatching<Int> { nrCid.nrarfcn }.getOrNull()
                cell += SysInfoItem("制式", "NR（5G）")
                if (bands.isNotEmpty()) cell += SysInfoItem("当前频段", bands.joinToString(" / ") { "n$it" })
                if (arfcn != null && arfcn > 0 && arfcn != Int.MAX_VALUE)
                    cell += SysInfoItem("信道 ARFCN", arfcn.toString())
                cell += SysInfoItem("带宽", "未提供（Android 未公开 NR 带宽）")
                cell += SysInfoItem("来源", "Telephony API")
                cellDone = true
            } else if (lteCid != null) {
                val bands: List<Int> = runCatching<List<Int>?> { lteCid.bands?.toList() }.getOrNull().orEmpty()
                val earfcn: Int? = runCatching<Int> { lteCid.earfcn }.getOrNull()
                cell += SysInfoItem("制式", "LTE（4G）")
                if (bands.isNotEmpty()) cell += SysInfoItem("当前频段", bands.joinToString(" / ") { "B$it" })
                if (earfcn != null && earfcn > 0 && earfcn != Int.MAX_VALUE)
                    cell += SysInfoItem("信道 ARFCN", earfcn.toString())
                val bw = runCatching<Int> { lteCid.bandwidth }.getOrNull()
                if (bw != null && bw > 0) cell += SysInfoItem("带宽", "${bw / 1000} MHz")
                cell += SysInfoItem("来源", "Telephony API")
                cellDone = true
            }
        }
        if (!cellDone) {
            val (teleRc, teleOut) = runRootCommand("dumpsys telephony.registry", 6)
            if (teleRc == 0 && teleOut.isNotBlank()) {
                val tech = Regex("getRilDataRadioTechnology=\\d+\\(([A-Z_]+)\\)")
                    .find(teleOut)?.groupValues?.getOrNull(1)
                val bands = Regex("mBands = \\[([0-9, ]+)]")
                    .find(teleOut)?.groupValues?.getOrNull(1)
                    ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
                val channel = Regex("mChannelNumber=(\\d+)").find(teleOut)?.groupValues?.getOrNull(1)
                if (!tech.isNullOrBlank()) {
                    val label = when (tech) {
                        "NR_SA" -> "NR SA（5G 独立组网）"
                        "NR_NSA" -> "NR NSA（5G 非独立组网）"
                        "LTE" -> "LTE（4G）"
                        else -> tech
                    }
                    cell += SysInfoItem("制式", label)
                }
                if (bands.isNotEmpty()) {
                    val prefix = if (tech?.startsWith("NR") == true) "n" else "B"
                    cell += SysInfoItem("当前频段", bands.joinToString(" / ") { prefix + it })
                }
                if (!channel.isNullOrBlank() && channel != "2147483647") {
                    cell += SysInfoItem("信道 ARFCN", channel)
                }
                val bws = Regex("mCellBandwidths=\\[([0-9, ]+)]")
                    .find(teleOut)?.groupValues?.getOrNull(1)
                    ?.split(",")?.mapNotNull { it.trim().toIntOrNull() }?.filter { it > 0 }.orEmpty()
                if (bws.isNotEmpty()) {
                    cell += SysInfoItem("带宽", bws.joinToString(" / ") { "${it / 1000} MHz" })
                }
                if (cell.isNotEmpty()) cell += SysInfoItem("来源", "Root dumpsys")
            }
        }
        if (cell.isEmpty()) cell += SysInfoItem("当前频段", "未授权、未开启定位或未 Root，暂不可读")
        sections += SysInfoSection("蜂窝网络", cell)

        // 传感器
        val sen = mutableListOf<SysInfoItem>()
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensorList = sm?.getSensorList(android.hardware.Sensor.TYPE_ALL).orEmpty()
        sen += SysInfoItem("总计", "${sensorList.size} 个传感器")
        sensorList.sortedBy { it.type }.forEach { sensor ->
            val vendor = sensor.vendor?.takeIf { it.isNotBlank() }?.let { " · $it" } ?: ""
            sen += SysInfoItem(sensorTypeName(sensor.type), sensor.name + vendor)
        }
        sections += SysInfoSection("传感器", sen)

        // 相机
        val cam = mutableListOf<SysInfoItem>()
        val camMgr = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        val camIds = runCatching { camMgr?.cameraIdList?.toList() }.getOrNull().orEmpty()
        cam += SysInfoItem("数量", "${camIds.size} 个")
        val camCounters = mutableMapOf<String, Int>()
        camIds.forEach { id ->
            val chars = runCatching { camMgr?.getCameraCharacteristics(id) }.getOrNull()
            val facing = chars?.get(CameraCharacteristics.LENS_FACING)
            val facingName = when (facing) {
                CameraCharacteristics.LENS_FACING_FRONT -> "前置"
                CameraCharacteristics.LENS_FACING_BACK -> "后置"
                else -> "外接"
            }
            val n = (camCounters[facingName] ?: 0) + 1
            camCounters[facingName] = n
            val jpegSize: android.util.Size? = runCatching {
                chars?.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
                    ?.getOutputSizes(android.graphics.ImageFormat.JPEG)
                    ?.maxByOrNull { it.width.toLong() * it.height.toLong() }
            }.getOrNull()
            val resSize: android.util.Size? = jpegSize
                ?: runCatching { chars?.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE) as? android.util.Size }.getOrNull()
                ?: runCatching { chars?.get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE) as? android.util.Size }.getOrNull()
            val cw = resSize?.getWidth() ?: 0
            val ch = resSize?.getHeight() ?: 0
            val mp = if (cw > 0 && ch > 0) {
                String.format(Locale.US, "%.0f MP · %d×%d", cw.toDouble() * ch / 1_000_000.0, cw, ch)
            } else "分辨率不可用"
            cam += SysInfoItem("$facingName $n", "$mp（ID $id）")
        }
        sections += SysInfoSection("相机", cam)

        // 内核与安全
        val kern = mutableListOf<SysInfoItem>()
        kern += SysInfoItem("内核", System.getProperty("os.version") ?: "未知")
        readText("/proc/version")?.lineSequence()?.firstOrNull()?.takeIf { it.isNotBlank() }?.let {
            kern += SysInfoItem("版本串", it)
        }
        val selinux = readText("/sys/fs/selinux/enforce")?.let { if (it.trim() == "1") "Enforcing" else "Permissive" }
            ?: runCatching {
                val p = ProcessBuilder("/system/bin/getenforce").redirectErrorStream(true).start()
                p.inputStream.bufferedReader().readText().trim()
            }.getOrNull()?.takeIf { it == "Enforcing" || it == "Permissive" }
        kern += SysInfoItem("SELinux", selinux ?: "不可用（权限受限）")
        props["ro.boot.verifiedbootstate"]?.takeIf { it.isNotBlank() }?.let { vb ->
            val label = when (vb) {
                "green" -> "green（已验证）"
                "orange" -> "orange（已解锁）"
                "yellow" -> "yellow（自定义密钥）"
                else -> vb
            }
            kern += SysInfoItem("启动验证", label)
        }
        props["ro.boot.flash.locked"]?.let {
            kern += SysInfoItem("Bootloader", if (it == "1") "已锁定" else "已解锁")
        }
        props["ro.crypto.state"]?.takeIf { it.isNotBlank() }?.let { kern += SysInfoItem("加密状态", it) }
        props["ro.build.type"]?.takeIf { it.isNotBlank() }?.let { kern += SysInfoItem("构建类型", it) }
        props["ro.debuggable"]?.let { kern += SysInfoItem("可调试", if (it == "1") "是" else "否") }
        sections += SysInfoSection("内核与安全", kern)

        // 温度
        val therm = mutableListOf<SysInfoItem>()
        val zones = runCatching {
            File("/sys/class/thermal").listFiles { f -> f.name.startsWith("thermal_zone") }
                ?.sortedBy { it.name }?.take(64).orEmpty()
        }.getOrDefault(emptyList())
        var rawTemps: List<Pair<String, Long>> = zones.mapNotNull { z ->
            val t = readText(File(z, "type").path)
            val v = readLong(File(z, "temp").path)
            if (t != null && v != null) t to v else null
        }
        if (rawTemps.isEmpty()) {
            // 未 root 时热区通常不可读；已越狱则用一次 root 只读采集补齐。
            val script = "for z in /sys/class/thermal/thermal_zone*; do t=\$(cat \$z/type 2>/dev/null); " +
                "v=\$(cat \$z/temp 2>/dev/null); [ -n \"\$t\" ] && [ -n \"\$v\" ] && echo \"\$t \$v\"; done"
            val (rc, out) = runRootCommand(script, 3)
            if (rc == 0 && out.isNotBlank()) {
                rawTemps = out.lineSequence().mapNotNull { line ->
                    val p = line.trim().split(" ", limit = 2)
                    val v = p.getOrNull(1)?.toLongOrNull()
                    if (p.size == 2 && v != null) p[0] to v else null
                }.toList()
            }
        }
        val clean = rawTemps.filter { (t, v) ->
            v in 1000..200000 && !t.contains("-lvl") && !t.contains("ibat") && !t.contains("bcl")
        }
        var cpuMax: Long? = null
        var gpuMax: Long? = null
        var boardMax: Long? = null
        val extra = mutableListOf<Pair<String, Long>>()
        clean.forEach { (t, v) ->
            val lt = t.lowercase()
            when {
                lt.startsWith("cpu") || lt.contains("cpuss") -> cpuMax = maxOf(cpuMax ?: v, v)
                lt.contains("gpu") || lt.contains("kgsl") -> gpuMax = maxOf(gpuMax ?: v, v)
                lt.contains("aoss") || lt.contains("board") || lt.contains("soc") -> boardMax = maxOf(boardMax ?: v, v)
                lt.contains("batt") -> Unit
                else -> extra += t to v
            }
        }
        fun deg(v: Long): String = String.format(Locale.US, "%.1f°C", v / 1000.0)
        cpuMax?.let { therm += SysInfoItem("CPU 最高", deg(it)) }
        gpuMax?.let { therm += SysInfoItem("GPU", deg(it)) }
        batteryTempC?.let { therm += SysInfoItem("电池", String.format(Locale.US, "%.1f°C", it)) }
        boardMax?.let { therm += SysInfoItem("主板/系统", deg(it)) }
        if (extra.isNotEmpty()) {
            therm += SysInfoItem(
                "其它热区",
                extra.sortedByDescending { it.second }.take(3).joinToString(" · ") { "${it.first} ${deg(it.second)}" }
            )
        }
        if (therm.isEmpty()) therm += SysInfoItem("热区", "不可用（需要 Root）")
        sections += SysInfoSection("温度", therm)

        // 音频
        val audio = mutableListOf<SysInfoItem>()
        val amgr = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        if (amgr != null) {
            amgr.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)?.takeIf { it.isNotBlank() }?.let {
                audio += SysInfoItem("输出采样率", "$it Hz")
            }
            amgr.getProperty(AudioManager.PROPERTY_OUTPUT_FRAMES_PER_BUFFER)?.takeIf { it.isNotBlank() }?.let {
                audio += SysInfoItem("缓冲帧数", it)
            }
            audio += SysInfoItem(
                "媒体音量",
                "${amgr.getStreamVolume(AudioManager.STREAM_MUSIC)} / ${amgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC)}"
            )
            val outs = runCatching { amgr.getDevices(AudioManager.GET_DEVICES_OUTPUTS) }.getOrNull().orEmpty()
            if (outs.isNotEmpty()) {
                audio += SysInfoItem(
                    "输出设备",
                    outs.map { it.productName?.toString()?.takeIf { n -> n.isNotBlank() } ?: "未知" }
                        .distinct().take(6).joinToString("、")
                )
            }
        }
        if (audio.isNotEmpty()) sections += SysInfoSection("音频", audio)

        // 定位
        val loc = mutableListOf<SysInfoItem>()
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (lm != null) {
            loc += SysInfoItem(
                "定位服务",
                runCatching { if (lm.isLocationEnabled) "已开启" else "已关闭" }.getOrNull() ?: "未知"
            )
            val providers = runCatching { lm.getProviders(true) }.getOrNull().orEmpty()
            if (providers.isNotEmpty()) loc += SysInfoItem("可用提供者", providers.joinToString("、"))
            val granted = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
            val locationOn = runCatching { lm.isLocationEnabled }.getOrDefault(false)
            val snap = if (granted && locationOn) {
                runCatching { waitGnssStatus(context, lm) }.getOrNull()
            } else null
            if (snap != null && snap.total > 0) {
                loc += SysInfoItem(
                    "可视卫星",
                    "${snap.total} 颗" + if (snap.used > 0) " · 参与定位 ${snap.used} 颗" else ""
                )
                val order = listOf(
                    GnssStatus.CONSTELLATION_BEIDOU to "北斗（中国）",
                    GnssStatus.CONSTELLATION_GPS to "GPS（美国）",
                    GnssStatus.CONSTELLATION_GLONASS to "GLONASS（俄罗斯）",
                    GnssStatus.CONSTELLATION_GALILEO to "Galileo（欧盟）",
                    GnssStatus.CONSTELLATION_QZSS to "QZSS（日本）",
                    GnssStatus.CONSTELLATION_IRNSS to "NavIC（印度）",
                    GnssStatus.CONSTELLATION_SBAS to "SBAS（增强）",
                    GnssStatus.CONSTELLATION_UNKNOWN to "未知类型"
                )
                val byName = snap.byType.associateBy { it.first }
                order.forEach { (type, label) ->
                    val c = byName[type] ?: return@forEach
                    if (c.second > 0) {
                        loc += SysInfoItem(
                            label,
                            "${c.second} 颗" + if (c.third > 0) " · 定位 ${c.third}" else ""
                        )
                    }
                }
            } else if (!granted) {
                loc += SysInfoItem("卫星", "需要定位权限")
            } else if (!locationOn) {
                loc += SysInfoItem("卫星", "定位服务已关闭")
            } else {
                loc += SysInfoItem("卫星", "暂无 GNSS 卫星状态")
            }
        }
        sections += SysInfoSection("定位", loc)

        // 本应用
        val app = mutableListOf<SysInfoItem>()
        runCatching {
            val pi = context.packageManager.getPackageInfo(context.packageName, 0)
            app += SysInfoItem("版本", "${pi.versionName} (${pi.versionCode})")
            app += SysInfoItem("包名", context.packageName)
            app += SysInfoItem("UID", android.os.Process.myUid().toString())
            val sig = context.packageManager.getPackageInfo(
                context.packageName, PackageManager.GET_SIGNING_CERTIFICATES
            ).signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
            if (sig != null) {
                val md = MessageDigest.getInstance("SHA-256").digest(sig)
                app += SysInfoItem("签名 SHA-256", md.joinToString("") { "%02x".format(it) })
            }
        }
        if (app.isNotEmpty()) sections += SysInfoSection("应用", app)

        return sections
    }

    /* -------- 关于页 -------- */

    @Composable
    private fun AboutPage(palette: Palette) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(if (palette.dark) Color.Black else Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    // 专用图：主体已按 86% 预渲染好，这里直接铺满方框即可，
                    // 不再依赖运行时缩放（之前被 56dp 约束压扁过）。
                    Image(
                        painter = painterResource(R.drawable.about_icon),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Txt("Snake", 20, palette.ink, FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    Txt(
                        "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · 内置授权",
                        11.5f,
                        palette.dim
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Txt(
                "在设备上直接完成无线调试配对与内核提权，不需要额外安装 Shizuku。",
                12.5f,
                palette.dim
            )
            Spacer(Modifier.height(24.dp))
            Txt("致谢", 10.5f, palette.dim, FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            CONTRIBUTORS.forEach { contributor ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Txt(
                        contributor.name,
                        13.5f,
                        palette.ink,
                        FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Txt(contributor.role, 11.5f, palette.dim)
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line))
            }
            Spacer(Modifier.height(16.dp))
            Txt(
                "感谢以上项目与作者公开的实现与文档。本项目的授权链路、界面组件与内核模块都建立在这些工作之上。",
                12,
                palette.dim
            )
            Spacer(Modifier.height(22.dp))
            LinkRow("使用手册", palette) { page = Page.MANUAL }
            Spacer(Modifier.height(24.dp))
            Txt("GPL-3.0 · 仅供学习研究", 11, palette.dim)
            Spacer(Modifier.height(24.dp))
        }
    }

    @Composable
    private fun LinkRow(label: String, palette: Palette, onClick: () -> Unit) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick() }
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Txt(label, 14, palette.ink, modifier = Modifier.weight(1f))
                Txt("›", 16, palette.dim)
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line))
        }
    }

    /* -------- 手册页 -------- */

    @Composable
    private fun ManualPage(palette: Palette) {
        val context = LocalContext.current
        val blocks = remember {
            val text = runCatching {
                context.assets.open("manual.md").bufferedReader().use { it.readText() }
            }.getOrElse { "# 使用手册\n\n手册内容读取失败。" }
            parseManualMarkdown(text)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            itemsIndexed(blocks) { _, block -> MdBlockView(block, palette) }
        }
    }

    @Composable
    private fun MdBlockView(block: MdBlock, palette: Palette) {
        when (block) {
            is MdBlock.Heading -> Txt(
                block.text,
                when (block.level) {
                    1 -> 20f
                    2 -> 16f
                    else -> 14f
                },
                palette.ink,
                FontWeight.Bold,
                modifier = Modifier.padding(top = if (block.level == 1) 6.dp else 12.dp)
            )
            is MdBlock.Paragraph -> MdRich(block.text, 13, palette.dim, palette)
            is MdBlock.ListItem -> Row {
                Txt(block.marker, 13, palette.dim, modifier = Modifier.width(18.dp))
                MdRich(block.text, 13, palette.dim, palette, Modifier.weight(1f))
            }
            is MdBlock.Callout -> Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.accent.copy(alpha = 0.08f))
                    .padding(10.dp)
            ) { MdRich(block.text, 12, palette.dim, palette) }
            is MdBlock.Code -> Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.surface)
                    .padding(10.dp)
            ) { Txt(block.text, 11, palette.dim, mono = true) }
            is MdBlock.Table -> Column {
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    block.headers.forEach { header ->
                        Txt(header, 11.5f, palette.ink, FontWeight.Bold, modifier = Modifier.weight(1f))
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line))
                block.rows.forEach { row ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                        row.forEach { cell ->
                            Txt(cell, 11.5f, palette.dim, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    /* -------- 对话框 -------- */

    /** 手册正文需要 inline markdown（**加粗**、`代码`），BasicText 支持 AnnotatedString。 */
    @Composable
    private fun MdRich(
        text: String,
        size: Number,
        color: Color,
        palette: Palette,
        modifier: Modifier = Modifier
    ) {
        val px = size.toFloat()
        val annotated = remember(text) {
            markdownInline(text, palette.ink.copy(alpha = 0.10f))
        }
        BasicText(
            text = annotated,
            modifier = modifier,
            style = TextStyle(
                color = color,
                fontSize = px.sp,
                lineHeight = (px * 1.55f).sp
            )
        )
    }

    @Composable
    private fun SnakeDialog(
        palette: Palette,
        title: String,
        onDismiss: () -> Unit,
        content: @Composable () -> Unit
    ) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            // 对话框进场：轻微放大 + 淡入，避免「啪」地铺满屏幕。
            var shown by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) { shown = true }
            val scale by animateFloatAsState(
                targetValue = if (shown) 1f else 0.94f,
                animationSpec = tween(200, easing = FastOutSlowInEasing),
                label = "dlgScale"
            )
            val alpha by animateFloatAsState(
                targetValue = if (shown) 1f else 0f,
                animationSpec = tween(150),
                label = "dlgAlpha"
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.surface)
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Txt(title, 16, palette.ink, FontWeight.Bold, modifier = Modifier.weight(1f))
                        Box(
                            Modifier.size(30.dp).clip(CircleShape).clickable { onDismiss() },
                            contentAlignment = Alignment.Center
                        ) { Glyph(Icons.Filled.Close, null, Modifier.size(16.dp), palette.dim) }
                    }
                    Spacer(Modifier.height(12.dp))
                    content()
                }
            }
        }
    }

    @Composable
    private fun DroidspacesDialog(palette: Palette) {
        SnakeDialog(palette, "Droidspaces 模块", { showDroid = false }) {
            val release = droidRelease
            when {
                droidLoading -> Txt("正在获取最新版本…", 12, palette.dim)
                droidError != null -> Txt(droidError ?: "", 12, Color(0xFFE5484D))
                release == null -> Txt("暂无可用版本。", 12, palette.dim)
                else -> Column {
                    Txt("版本 ${release.version}", 13, palette.ink, FontWeight.Medium)
                    Spacer(Modifier.height(4.dp))
                    Txt(
                        formatSize(release.assetSize) + " · " + release.assetName,
                        11.5f,
                        palette.dim,
                        mono = true
                    )
                    if (release.changelog.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Txt(
                            release.changelog,
                            11.5f,
                            palette.dim,
                            modifier = Modifier.heightIn(max = 120.dp).verticalScroll(rememberScrollState())
                        )
                    }
                }
            }
            if (droidDownloading) {
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(palette.line)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(droidProgress.coerceIn(0.001f, 1f))
                            .fillMaxHeight()
                            .background(palette.accent)
                    )
                }
            }
            droidSavedPath?.let {
                Spacer(Modifier.height(10.dp))
                Txt("已保存：$it", 11, Color(0xFF36D167), mono = true)
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DialogButton("关闭", false, palette, Modifier.weight(1f)) { showDroid = false }
                DialogButton(
                    if (droidDownloading) "下载中" else "下载",
                    true,
                    palette,
                    Modifier.weight(1f)
                ) { if (!droidDownloading) downloadDroidspacesModule() }
            }
        }
    }

    @Composable
    private fun DialogButton(
        label: String,
        primary: Boolean,
        palette: Palette,
        modifier: Modifier = Modifier,
        onClick: () -> Unit
    ) {
        Box(
            modifier = modifier
                .height(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (primary) palette.accent else palette.ink.copy(alpha = 0.07f))
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Txt(label, 13.5f, if (primary) Color.White else palette.ink, FontWeight.Medium)
        }
    }

    /* ============================ 基础组件 ============================ */

    private data class Palette(
        val background: Color,
        val surface: Color,
        /** 控制台这类大块区域：深色与背景同色，浅色用白卡片，靠一圈细线界定范围。 */
        val panel: Color,
        val ink: Color,
        val dim: Color,
        val accent: Color,
        val line: Color,
        val dark: Boolean
    )

    /**
     * 按下时轻微回弹。配合 ripple 用，手指按下的瞬间有个「压实」的反馈，
     * 比只有水波纹更跟手。
     */
    @Composable
    private fun Modifier.pressScale(
        interaction: MutableInteractionSource,
        pressedScale: Float = 0.96f
    ): Modifier {
        val pressed by interaction.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (pressed) pressedScale else 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "press"
        )
        return this.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    }

    @Composable
    private fun Txt(
        text: String,
        size: Number,
        color: Color,
        weight: FontWeight = FontWeight.Normal,
        modifier: Modifier = Modifier,
        mono: Boolean = false,
        align: TextAlign = TextAlign.Start,
        maxLines: Int = Int.MAX_VALUE
    ) {
        val px = size.toFloat()
        BasicText(
            text = text,
            modifier = modifier,
            style = TextStyle(
                color = color,
                fontSize = px.sp,
                fontWeight = weight,
                fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
                textAlign = align,
                lineHeight = (px * 1.45f).sp
            ),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }

    @Composable
    private fun Glyph(icon: ImageVector, label: String?, modifier: Modifier, tint: Color) {
        val color = tint.takeIf { it != Color.Unspecified }
            ?: LocalCouiContentColor.current.takeIf { it != Color.Unspecified }
            ?: CouiTheme.colorScheme.onSurface
        Image(
            imageVector = icon,
            contentDescription = label,
            modifier = modifier,
            colorFilter = ColorFilter.tint(color)
        )
    }

    /* ============================ 业务 ============================ */

    private fun onAuthAction() {
        if (busy) return
        when {
            !binderReady -> startBuiltinAuth()
            !authorized -> PrivService.request(REQ_SHIZUKU)
            else -> runFlow()
        }
    }

    private fun addLog(line: String) {
        Log.i("SNAKE", line)
        val stamped = "${timeFmt.format(Date())}  $line"
        runOnUiThread {
            logs.add(stamped)
            if (logs.size > 1200) logs.removeRange(0, logs.size - 1200)
        }
    }

    private fun refreshAuth() {
        binderReady = PrivService.pick() != null
        authorized = PrivService.granted()
    }

    private fun startBuiltinAuth() {
        if (!AdbAuth.hasPermissions(applicationContext)) {
            addLog("申请本地网络与通知权限…")
            requestPermissions(AdbAuth.requiredPermissions(), REQ_ADB_PERM)
            return
        }
        busy = true
        addLog("正在连接内置授权（无线调试）…")
        lifecycleScope.launch(Dispatchers.IO) {
            val outcome = AdbAuth.startPairingFlow(applicationContext)
            withContext(Dispatchers.Main) {
                busy = false
                outcome.fold(
                    onSuccess = { state ->
                        when (state) {
                            AdbAuth.StartState.CONNECTED -> {
                                refreshAuth()
                                addLog("内置授权已连接（无线调试）")
                            }
                            AdbAuth.StartState.PAIRING -> {
                                AdbAuth.lastError()?.let { addLog("连接未就绪：$it") }
                                addLog("请打开「无线调试 → 使用配对码配对设备」，保持弹窗开启，在通知栏输入六位配对码；完成后回到本页")
                            }
                            AdbAuth.StartState.UNAVAILABLE -> {
                                AdbAuth.lastError()?.let { Log.i("SNAKE", "auth unavailable: $it") }
                                addLog("未发现无线调试端口：请确认「无线调试」已打开")
                                addLog("已配对过的设备不用再输配对码，回到本页会自动重连")
                            }
                            AdbAuth.StartState.NEED_PERMISSIONS -> {
                                addLog("申请本地网络与通知权限…")
                                requestPermissions(AdbAuth.requiredPermissions(), REQ_ADB_PERM)
                            }
                        }
                    },
                    onFailure = { t -> addLog("内置授权失败：${t.message ?: t.javaClass.simpleName}") }
                )
            }
        }
    }

    /** 以 shell 身份读内核模块表，判断 KernelSU 模块是否已加载。 */
    private fun readDeviceState(): Boolean {
        val p = PrivService.newProcess(
            arrayOf(
                "sh", "-c",
                "if grep -q '^kernelsu .* Live ' /proc/modules; then echo YES; elif timeout 3 su -c id 2>/dev/null | grep -q uid=0; then echo YES; else echo NO; fi"
            ),
            shizukuEnv(), "/"
        )
        val lines = p.getInputStream().bufferedReader().readLines()
        p.waitFor()
        // ADB shell 会话可能夹带回显或空行，不能假设状态在固定行号。
        return lines.any { it.trim().equals("YES", ignoreCase = true) }
    }

    private fun updateAntiRootGuard(value: Boolean) {
        antiRootGuard = value
        getSharedPreferences("pyb110", MODE_PRIVATE).edit().putBoolean("antiroot_guard", value).apply()
    }

    private fun updateSoftRebootAfter(value: Boolean) {
        softRebootAfter = value
        getSharedPreferences("pyb110", MODE_PRIVATE).edit().putBoolean("soft_reboot_after", value).apply()
    }

    private fun updateUnloadGuard(value: Boolean) {
        unloadGuard = value
        getSharedPreferences("pyb110", MODE_PRIVATE).edit().putBoolean("unload_guard", value).apply()
    }

    private fun updateSusfsSupport(value: Boolean) {
        susfsSupport = value
        getSharedPreferences("pyb110", MODE_PRIVATE).edit().putBoolean("susfs_support", value).apply()
    }

    private fun updateVfsSupport(value: Boolean) {
        vfsSupport = value
        getSharedPreferences("pyb110", MODE_PRIVATE).edit().putBoolean("vfs_support", value).apply()
    }

    private fun selectManager(kind: ManagerKind) {
        manager = kind
        if (kind == ManagerKind.DYNAMIC) hotManager = ManagerKind.KERNELSU
        getSharedPreferences("pyb110", MODE_PRIVATE).edit()
            .putString("manager", kind.name)
            .apply()
        addLog("ROOT 管理器：${kind.fullLabel}")
    }

    private fun runRootCommand(script: String, timeoutSeconds: Long = 8): Pair<Int, String> {
        var directFailure: Pair<Int, String>? = null
        runCatching {
            val p = ProcessBuilder("/system/bin/su", "-c", script).redirectErrorStream(true).start()
            if (p.waitFor(timeoutSeconds, TimeUnit.SECONDS)) {
                val out = p.inputStream.bufferedReader().readText().trim()
                val result = p.exitValue() to out
                if (result.first == 0) return result
                directFailure = result
            } else {
                p.destroyForcibly()
                directFailure = -2 to "su timeout"
            }
        }
        val fallback = runCatching {
            val p = PrivService.newProcess(arrayOf("su", "-c", script), shizukuEnv(), "/")
            val out = p.getInputStream().bufferedReader().readText().trim()
            p.waitFor() to out
        }.getOrElse { -1 to (it.message ?: "root command failed") }
        return if (fallback.first == 0) fallback else (directFailure ?: fallback)
    }

    private fun switchHotManager(kind: ManagerKind) {
        if (hotSwitchBusy || kind == ManagerKind.DYNAMIC) return
        hotSwitchBusy = true
        hotSwitchError = null
        lifecycleScope.launch(Dispatchers.IO) {
            val pkg = kind.pkg
            val appInfo = runCatching {
                packageManager.getPackageInfo(pkg, 0).applicationInfo
            }.getOrNull()
            if (appInfo == null) {
                withContext(Dispatchers.Main) {
                    hotSwitchBusy = false
                    hotSwitchError = "${kind.fullLabel} 未安装"
                }
                return@launch
            }
            val script =
                "printf '%s %u %s' '$pkg' ${appInfo.uid} '${appInfo.sourceDir}' > /proc/kernelsu_manager"
            val (rc, out) = runRootCommand(script, 20)
            if (rc == 0) runRootCommand("am force-stop '$pkg'", 10)
            withContext(Dispatchers.Main) {
                hotSwitchBusy = false
                if (rc == 0) {
                    hotSwitchError = null
                    addLog("已切换到 ${kind.fullLabel}")
                    packageManager.getLaunchIntentForPackage(pkg)?.let {
                        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                        runCatching { startActivity(it) }
                    }
                } else {
                    hotSwitchError = "切换失败：rc=$rc ${out.take(100)}"
                }
            }
        }
    }

    /* -------- 常用命令的增删改 -------- */

    private fun runSavedCmd(item: SavedCmd) {
        cmdSheetOpen = false
        if (item.confirm) {
            cmdPending = item
        } else {
            runCommand(item.cmd)
        }
    }

    private fun upsertCommand(item: SavedCmd, isNew: Boolean) {
        val clean = item.cmd.trim()
        if (clean.isEmpty()) return
        // id 同时是 LazyColumn 的 key，同一毫秒连存两条会撞，这里往后挪到空位。
        val id = if (isNew || item.id == 0L) {
            generateSequence(System.currentTimeMillis()) { it + 1 }
                .first { candidate -> savedCmds.none { it.id == candidate } }
        } else {
            item.id
        }
        val normalized = item.copy(
            id = id,
            nick = item.nick.trim().ifBlank { CmdStore.defaultNick(clean) },
            cmd = clean
        )
        val list = savedCmds.toMutableList()
        val index = list.indexOfFirst { it.id == id }
        if (index >= 0) list[index] = normalized else list.add(0, normalized)
        savedCmds = list
        CmdStore.save(this, list)
    }

    private fun deleteCommand(id: Long) {
        val list = savedCmds.filterNot { it.id == id }
        savedCmds = list
        CmdStore.save(this, list)
    }

    private fun pinCommand(id: Long) {
        val item = savedCmds.firstOrNull { it.id == id } ?: return
        val list = listOf(item) + savedCmds.filterNot { it.id == id }
        savedCmds = list
        CmdStore.save(this, list)
    }

    private fun runCommand(text: String? = null) {
        val cmd = (text ?: cmdInput).trim()
        if (cmd.isEmpty() || cmdRunning) return
        // 从常用命令直接跑时不动输入框，避免把用户正在敲的内容冲掉。
        if (text == null) cmdInput = ""
        cmdLines.add(CmdLine.Input(cmd))
        cmdRunning = true
        lifecycleScope.launch(Dispatchers.IO) {
            val result = runCatching {
                val p = PrivService.newProcess(arrayOf("sh", "-c", cmd), shizukuEnv(), "/")
                val out = p.getInputStream().bufferedReader().readText()
                val err = p.getErrorStream().bufferedReader().readText()
                val rc = p.waitFor()
                Triple(rc, out, err)
            }.getOrElse {
                runCatching {
                    val p = ProcessBuilder("/system/bin/sh", "-c", cmd)
                        .redirectErrorStream(true)
                        .start()
                    val out = p.inputStream.bufferedReader().readText()
                    Triple(p.waitFor(), out, "")
                }.getOrElse { Triple(-1, "", it.message ?: "执行失败") }
            }
            val text = (result.second + result.third).trimEnd()
            withContext(Dispatchers.Main) {
                if (text.isEmpty()) {
                    cmdLines.add(CmdLine.Output("(无输出，exit=${result.first})"))
                } else {
                    text.lineSequence().take(400).forEach { cmdLines.add(CmdLine.Output(it)) }
                }
                cmdRunning = false
            }
        }
    }

    private fun startTicker() {
        ticker?.cancel()
        val started = System.currentTimeMillis()
        elapsedMs = 0
        totalMs = null
        finishedOk = null
        ticker = lifecycleScope.launch {
            while (true) {
                elapsedMs = System.currentTimeMillis() - started
                delay(120)
            }
        }
    }

    private fun stopTicker(ok: Boolean, started: Long) {
        ticker?.cancel()
        totalMs = System.currentTimeMillis() - started
        finishedOk = ok
    }

    private fun advanceStage(index: Int) {
        if (index > stageIndex) runOnUiThread { stageIndex = index }
    }

    private fun detectStage(line: String) {
        val lower = line.lowercase()
        when {
            // 临时权限只认载荷自己打印的凭据就绪；「PLANT_RECOVERED」是事后核实
            // 发现 cred 其实已落地（竞态误报）时的补判。
            lower.contains("plant_cred_ok") || lower.contains("plant_recovered") ||
                lower.contains("cred writes landed") || lower.contains("plant_ok") ->
                advanceStage(1)
            lower.contains("module_loaded") || lower.contains("already_loaded") -> advanceStage(2)
            lower.contains("su_id_rc") || lower.contains("wait for su") -> advanceStage(3)
            // 不能用 contains("success")：内核日志里满是 "backup sepolicy success"
            // 之类，会提前把阶段推到收尾。
            line.trim() == "DONE" || lower.contains("manager_start") -> advanceStage(4)
        }
    }

    private fun runFlow() {
        if (busy) return
        busy = true
        stageIndex = 0
        val softReboot = softRebootAfter
        val started = System.currentTimeMillis()
        startTicker()
        lifecycleScope.launch(Dispatchers.IO) {
            var success = false
            var exit = -1
            try {
                if (exploit == ExploitKind.UNSUPPORTED) {
                    addLog("当前机型/内核不受支持：$kernelVersion")
                    return@launch
                }
                if (PrivService.pick() == null) {
                    addLog("未连接内置授权：请先点右侧按钮完成无线调试配对")
                    return@launch
                }
                val ksudPreflight = PrivService.newProcess(
                    arrayOf(
                        "sh", "-c",
                        "[ -n \"$(pm path '${manager.pkg}' 2>/dev/null)\" ] || [ -x /data/adb/ksu/bin/ksud ] || [ -x /data/adb/ksud ]"
                    ),
                    shizukuEnv(), "/"
                ).waitFor()
                if (ksudPreflight != 0) {
                    addLog("未安装管理器 ${manager.pkg}，请先安装对应管理器 APK")
                    return@launch
                }
                advanceStage(1)
                val nativeDir = applicationInfo.nativeLibraryDir
                addLog("Starting ${exploit.fullLabel}")
                val cmd = when (exploit) {
                    ExploitKind.CVE61821 -> arrayOf("$nativeDir/libk61821.so", "run")
                    ExploitKind.CVE61269 -> arrayOf("$nativeDir/libk61269.so", "run")
                    ExploitKind.CVE61238 -> arrayOf("$nativeDir/libk61238.so", "run")
                    ExploitKind.CVE61258 -> arrayOf("$nativeDir/libk61258.so", "run")
                    ExploitKind.CVE61223 -> arrayOf("$nativeDir/libk61223.so", "run")
                    ExploitKind.CVE66118 -> arrayOf("$nativeDir/libk66118.so", "run")
                    ExploitKind.CVE66127 -> arrayOf("$nativeDir/libk66127.so", "run")
                    ExploitKind.UNSUPPORTED -> null
                } ?: return@launch
                val (rc, transcript) = runStreaming(cmd, nativeDir)
                exit = rc
                addLog("exploit exit=$rc")
                val active = readDeviceState()
                // runner 打印的 DONE 是越狱成功最直接的证据；ADB shell 回显
                // 可能让状态检测误判，任一成立即视为已加载。
                val runnerOk = transcript.lineSequence().any { it.trim() == "DONE" }
                val loaded = active || runnerOk
                success = (rc == 0 || runnerOk) && loaded
                addLog(if (loaded) "KernelSU module loaded" else "KernelSU module not loaded")
                if (loaded) advanceStage(4)
                if (rc == 0 && loaded && !softReboot) withContext(Dispatchers.Main) { launchManager() }
                if (softReboot && rc == 0 && loaded) {
                    // Must go through ksud soft-reboot, not `setprop ctl.restart zygote`:
                    // ksud emulates a full reboot (stop -> post-fs-data remount -> start ->
                    // services -> boot-completed), which is what Zygisk / LSPosed and other
                    // modules need to mount and inject again after late-loading KSU.
                    addLog("越狱完成，正在执行 ksud soft-reboot（完整重载模块）")
                    runCatching {
                        val script = "for p in /data/adb/ksud /data/adb/ksu/bin/ksud; do " +
                            "[ -x \"\$p\" ] && exec \"\$p\" soft-reboot; done; " +
                            "exec ksud soft-reboot"
                        val sbrc = PrivService.newProcess(
                            arrayOf("su", "-c", script),
                            shizukuEnv(), "/"
                        ).waitFor()
                        if (sbrc != 0) addLog("ksud soft-reboot 返回 $sbrc")
                    }.onFailure { addLog("软重启失败：${it.message}") }
                }
            } catch (t: Throwable) {
                addLog("ERROR: $t")
            } finally {
                withContext(Dispatchers.Main) {
                    busy = false
                    stopTicker(success, started)
                }
            }
        }
    }

    private fun runStreaming(cmd: Array<String>, dir: String): Pair<Int, String> {
        val susfsKo = if (exploit == ExploitKind.CVE61821) {
            "${applicationInfo.nativeLibraryDir}/libsusfs_guard_lkm.so"
        } else {
            "${applicationInfo.nativeLibraryDir}/libsusfs_guard_lkm_612.so"
        }
        val susfsActive = susfsSupport && supportsSusfs()
        val universal = manager == ManagerKind.DYNAMIC && supportsUniversal()
        val initialManager = if (manager == ManagerKind.DYNAMIC) ManagerKind.KERNELSU else manager
        val env = shizukuEnv() + "PYB110_DIR=$dir" + "PYB110_MANAGER=${initialManager.manager}" +
            "PYB110_LATE_LOAD=1" +
            "PYB110_UNLOAD_GUARD=${if (unloadGuard) "1" else "0"}" +
            "PYB110_GATE=${if (isGateKernel()) "1" else "0"}" +
            "PYB110_DISABLE_ANTIROOT=${if (antiRootGuard) "1" else "0"}" +
            "PYB110_SUSFS=${if (susfsActive) "1" else "0"}" +
            "PYB110_VFS=${if (vfsSupport) "1" else "0"}" +
            "PYB110_UNIVERSAL=${if (universal) "1" else "0"}" +
            "PYB110_UNIVERSAL_KSUD=${applicationInfo.nativeLibraryDir}/libksud_universal.so" +
            "PYB110_FILES_DIR=${filesDir.absolutePath}" +
            "PYB110_SUSFS_KO=$susfsKo" +
            "PYB110_VFS_KO=${applicationInfo.nativeLibraryDir}/libhybridmount.so"
        val p = PrivService.newProcess(cmd, env, dir)
        val out = p.getInputStream()
        val err = p.getErrorStream()
        val transcript = StringBuilder()
        fun record(line: String) {
            addLog(line)
            detectStage(line)
            synchronized(transcript) { transcript.append(line).append('\n') }
        }
        val t1 = Thread {
            runCatching { out.bufferedReader().forEachLine { record(it) } }
        }.apply { isDaemon = true; start() }
        val t2 = Thread {
            runCatching { err.bufferedReader().forEachLine { record(it) } }
        }.apply { isDaemon = true; start() }
        val rc = p.waitFor()
        runCatching { out.close() }
        runCatching { err.close() }
        t1.join(2000)
        t2.join(2000)
        return rc to synchronized(transcript) { transcript.toString() }
    }

    private fun launchManager() {
        val intent = packageManager.getLaunchIntentForPackage(manager.pkg)
        if (intent == null) {
            addLog("找不到管理器入口：${manager.pkg}")
            return
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        runCatching { startActivity(intent) }
            .onFailure { addLog("打开管理器失败：$it") }
    }

    private fun openDroidspacesDialog() {
        if (droidDownloading) return
        showDroid = true
        droidRelease = null
        droidSavedPath = null
        droidError = null
        droidLoading = true
        lifecycleScope.launch {
            runCatching { DroidspacesModule.latest() }
                .onSuccess { droidRelease = it }
                .onFailure { droidError = it.message ?: "获取最新版本失败" }
            droidLoading = false
        }
    }

    private fun downloadDroidspacesModule() {
        val release = droidRelease ?: return
        if (droidDownloading) return
        droidDownloading = true
        droidProgress = 0f
        droidError = null
        lifecycleScope.launch {
            runCatching {
                DroidspacesModule.download(applicationContext, release) { progress ->
                    droidProgress = progress
                }
            }.onSuccess { droidSavedPath = it }
                .onFailure { droidError = it.message ?: "下载失败" }
            droidDownloading = false
        }
    }

    private fun formatSize(bytes: Long): String = when {
        bytes <= 0 -> "未知大小"
        bytes >= 1024 * 1024 -> "%.2f MB".format(bytes / 1024.0 / 1024.0)
        else -> "%.0f KB".format(bytes / 1024.0)
    }

    private fun formatDuration(ms: Long): String {
        val totalSeconds = ms / 1000
        return "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)
    }

    /**
     * 完整 uname 形如 `6.6.118-android15-8-g9bc34d5b0c79-abogki537459655-4k`，
     * 中间那串 commit hash 对本机识别没有意义，一行也放不下。
     * 这里只保留内核版本、Android 版本与构建号，长度降到原来的一半左右。
     */
    private fun shortKernel(raw: String): String {
        val version = Regex("""^(\d+\.\d+\.\d+)""").find(raw)?.groupValues?.get(1)
        val android = Regex("""android(\d+)""").find(raw)?.groupValues?.get(1)
        val build = Regex("""ab[a-z]*\d+""").findAll(raw).lastOrNull()?.value
        val parts = listOfNotNull(version, android?.let { "android$it" }, build)
        return if (parts.size >= 2) parts.joinToString(" · ") else raw
    }

    private fun resolveDeviceName(): String {
        val marketName = when (Build.MANUFACTURER.orEmpty().lowercase()) {
            "xiaomi" -> getSystemProperty("ro.product.marketname")
            "oppo", "oneplus", "realme", "oplus" -> getSystemProperty("ro.vendor.oplus.market.name")
            "vivo" -> getSystemProperty("ro.vivo.market.name")
            "honor", "huawei" -> getSystemProperty("ro.config.marketing_name")
            "zte", "nubia" -> getSystemProperty("ro.vendor.product.ztename")
            else -> ""
        }.trim().takeIf {
            it.isNotEmpty() &&
                !it.equals(Build.UNKNOWN, ignoreCase = true) &&
                !it.equals("null", ignoreCase = true)
        }
        if (marketName != null) return marketName
        return buildString {
            append(Build.MANUFACTURER)
            if (!Build.BRAND.equals(Build.MANUFACTURER, ignoreCase = true)) {
                append(" ").append(Build.BRAND)
            }
            append(" ").append(Build.MODEL)
        }
    }

    private fun getSystemProperty(key: String): String = try {
        val props = Class.forName("android.os.SystemProperties")
        props.getMethod("get", String::class.java).invoke(null, key) as? String ?: ""
    } catch (t: Throwable) {
        ""
    }

    private fun shizukuEnv(): Array<String> = arrayOf(
        "PATH=/system/bin:/system/xbin:/data/adb/ksu/bin",
        "HOME=/"
    )

    private fun isVivoV2505a(): Boolean =
        (exploit == ExploitKind.CVE61223 || exploit == ExploitKind.CVE61258) &&
            kernelVersion.contains("abogki")

    private fun supportsUniversal(): Boolean =
        exploit == ExploitKind.CVE61821 ||
            exploit == ExploitKind.CVE61269 ||
            exploit == ExploitKind.CVE61238 ||
            exploit == ExploitKind.CVE61258 ||
            exploit == ExploitKind.CVE61223

    /** OriginOS 7 的内核通过 hooks_defend 门加载 KSU LKM，不能按常规路径处理。 */
    private fun isGateKernel(): Boolean =
        exploit == ExploitKind.CVE66127 ||
            (exploit == ExploitKind.CVE61258 &&
                (kernelVersion.contains("gdd6fd5c98918") ||
                    kernelVersion.contains("g690108013dcc")))

    private fun supportsSusfs(): Boolean =
        !isGateKernel() && exploit != ExploitKind.CVE66118 &&
            exploit != ExploitKind.CVE66127 &&
            exploit != ExploitKind.UNSUPPORTED

    private fun managerChoices(): List<ManagerKind> =
        if (supportsUniversal()) ManagerKind.entries
        else ManagerKind.entries.filter { it != ManagerKind.DYNAMIC }

    private fun hotManagerChoices(): List<ManagerKind> =
        ManagerKind.entries.filter { it != ManagerKind.DYNAMIC }

    private enum class ExploitKind(val fullLabel: String) {
        CVE61821("CVE-2026-98260-6.18"),
        CVE61269("CVE-2026-98260-6.12.69"),
        CVE61238("CVE-2026-98260-6.12.38"),
        CVE61258("CVE-2026-98260-6.12.58"),
        CVE61223("CVE-2026-98260-vivo-6.12.23"),
        CVE66118("CVE-2026-98260-6.6.118"),
        CVE66127("CVE-2026-98260-vivo-6.6.127"),
        UNSUPPORTED("当前机型不支持")
    }

    private enum class ManagerKind(val fullLabel: String, val pkg: String, val manager: String) {
        KERNELSU("KernelSU", "me.weishu.kernelsu", "kernelsu"),
        FINASU("FinaSU", "me.yuki.fina", "finasu"),
        NEXT("KernelSU Next", "com.rifsxd.ksunext", "next"),
        BAKASU("BakaSU", "com.resukisu.resukisu", "bakasu"),
        SUKISU("SukiSU Ultra", "com.sukisu.ultra", "sukisu"),
        DYNAMIC("Dynamic Switching", "me.weishu.kernelsu", "kernelsu")
    }

    companion object {
        private const val REQ_SHIZUKU = 1001
        private const val REQ_ADB_PERM = 1002
        private val PROFILE_BY_RELEASE: Map<String, ExploitKind> = mapOf(
            "6.18.21-android17-5-gf957accaf563-ab15926176-4k" to ExploitKind.CVE61821,
            "6.18.21-android17-5-g7fcbffcad3e1-ab16353812-4k" to ExploitKind.CVE61821,
            "6.12.69-android16-6-g242e1a07f878-ab15865446-4k" to ExploitKind.CVE61269,
            "6.12.69-android16-6-g5fd39602326e-ab16372235-4k" to ExploitKind.CVE61269,
            "6.12.38-android16-5-g844001fb8721-ab14552068-4k" to ExploitKind.CVE61238,
            "6.12.58-android16-6-g7704a1ae279b-ab15213644-4k" to ExploitKind.CVE61258,
            "6.12.58-android16-6-g0a092cc0037a-abogki521987229-4k" to ExploitKind.CVE61258,
            "6.12.58-android16-6-gdd6fd5c98918-abogki543627742-4k" to ExploitKind.CVE61258,
            "6.12.23-android16-5-g41f4cb1fa7c7-abogki465038634-4k" to ExploitKind.CVE61223,
            "6.6.118-android15-8-g9bc34d5b0c79-abogki537459655-4k" to ExploitKind.CVE66118,
            "6.6.118-android15-8-gc4127a25dcf3-ab15863337-4k" to ExploitKind.CVE66118,
            "6.6.118-android15-8-gb1422e39c313-abogki552867473-4k" to ExploitKind.CVE66118,
            "6.6.118-android15-8-ge10635625ae9-abogki577807702-4k" to ExploitKind.CVE66118,
            "6.6.127-android15-8-gd489d4ad2a70-abogki567717946-4k" to ExploitKind.CVE66127,
            "6.12.58-android16-6-g690108013dcc-abogki576129896-4k" to ExploitKind.CVE61258,
            "6.18.21-android17-5-g284297031c53-abogki555938958-4k" to ExploitKind.CVE61821,
            "6.12.69-android16-6-g586bfab1b9c5-abogki536749445-4k" to ExploitKind.CVE61269,
        )
    }
}
