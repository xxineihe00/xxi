package com.xxi.neihe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF07111F)
private val Panel = Color(0xFF101F33)
private val Cyan = Color(0xFF39C8FF)
private val Muted = Color(0xFF8BA7C2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { XXIApp() }
    }
}

@Composable
fun XXIApp() {
    var selected by remember { mutableStateOf(0) }
    var overlay by remember { mutableStateOf(true) }
    var tracking by remember { mutableStateOf(true) }
    var assist by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg, surface = Panel, primary = Cyan,
            onBackground = Color.White, onSurface = Color.White
        )
    ) {
        Column(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF0B1D32), Bg, Color(0xFF050A12)))
            ).verticalScroll(rememberScrollState()).padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(48.dp).background(Color(0xFF123B59), RoundedCornerShape(14.dp))
                        .border(1.dp, Cyan.copy(alpha = .55f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) { Text("XXI", color = Cyan, fontWeight = FontWeight.Black, fontSize = 17.sp) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("xxi内核", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("OFFLINE DEMO CONSOLE  •  v1.0.0", color = Muted, fontSize = 10.sp)
                }
                Surface(color = Color(0xFF123B32), shape = CircleShape) {
                    Text("● 离线", Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = Color(0xFF55E6B0), fontSize = 11.sp)
                }
            }

            Spacer(Modifier.height(22.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("系统状态", color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("演示环境已就绪", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text("所有效果仅在本 App 内模拟", color = Muted, fontSize = 11.sp)
                        }
                        Icon(Icons.Default.VerifiedUser, null, tint = Cyan, modifier = Modifier.size(34.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Metric("FPS", "60")
                        Metric("延迟", "12 ms")
                        Metric("模式", "LOCAL")
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("演示模块", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("切换模块查看离线可视化，不读取或修改游戏数据。", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(12.dp))

            val tabs = listOf("人物绘制", "轨迹追踪", "辅助面板")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tabs.forEachIndexed { i, name ->
                    FilterChip(
                        selected = selected == i,
                        onClick = { selected = i },
                        label = { Text(name, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF12476A),
                            selectedLabelColor = Cyan
                        )
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            when (selected) {
                0 -> DemoPanel(title = "人物绘制 · UI预览", subtitle = "虚构训练场示意，不连接和平精英") {
                    PlayerCanvas()
                }
                1 -> DemoPanel(title = "轨迹追踪 · 动画示意", subtitle = "仅绘制虚构运动轨迹，不进行瞄准或弹道控制") {
                    TrajectoryCanvas()
                }
                else -> DemoPanel(title = "本地设置", subtitle = "开关仅影响下方演示画面") {
                    SettingRow("显示示意框", "控制人物绘制演示", overlay) { overlay = it }
                    HorizontalDivider(color = Color(0xFF263B52))
                    SettingRow("显示轨迹线", "控制轨迹可视化", tracking) { tracking = it }
                    HorizontalDivider(color = Color(0xFF263B52))
                    SettingRow("辅助状态灯", "纯界面状态模拟", assist) { assist = it }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (assist) "状态：演示已开启" else "状态：演示已关闭",
                        color = if (assist) Cyan else Muted, fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1929)),
                shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, tint = Cyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("使用说明", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "xxi内核当前为独立离线演示工程。人物框、轨迹线和状态开关均为本地 UI 示例；不包含游戏注入、透视、自瞄、子弹追踪或反作弊绕过代码。",
                        color = Muted, fontSize = 11.sp, lineHeight = 17.sp
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("XXI KERNEL  •  BUILT FOR OFFLINE DEMO", color = Color(0xFF52718E),
                fontSize = 9.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
fun Metric(label: String, value: String) {
    Column(Modifier.weight(1f).background(Color(0xFF0A1726), RoundedCornerShape(12.dp)).padding(10.dp)) {
        Text(label, color = Muted, fontSize = 10.sp)
        Text(value, color = Cyan, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun DemoPanel(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun PlayerCanvas() {
    Canvas(Modifier.fillMaxWidth().height(220.dp).background(Color(0xFF081522), RoundedCornerShape(12.dp))) {
        val w = size.width; val h = size.height
        for (i in 1..5) drawLine(Color(0xFF19344C), Offset(0f, h*i/6), Offset(w, h*i/6), 1f)
        for (i in 1..7) drawLine(Color(0xFF19344C), Offset(w*i/8, 0f), Offset(w*i/8, h), 1f)
        val centers = listOf(Offset(w*.30f,h*.48f), Offset(w*.68f,h*.55f))
        centers.forEachIndexed { index, c ->
            val boxW = 62f; val boxH = 112f
            drawRect(Cyan.copy(alpha = .9f), Offset(c.x-boxW/2,c.y-boxH/2), androidx.compose.ui.geometry.Size(boxW,boxH), style=androidx.compose.ui.graphics.drawscope.Stroke(2f))
            drawCircle(Color(0xFF8CE7FF), 10f, Offset(c.x,c.y-boxH/2-15f), style=androidx.compose.ui.graphics.drawscope.Stroke(2f))
            drawLine(Cyan, Offset(c.x,c.y+boxH/2), Offset(c.x,c.y+boxH/2+20f), 2f)
        }
    }
}

@Composable
fun TrajectoryCanvas() {
    Canvas(Modifier.fillMaxWidth().height(180.dp).background(Color(0xFF081522), RoundedCornerShape(12.dp))) {
        val start = Offset(size.width*.12f, size.height*.78f)
        val end = Offset(size.width*.84f, size.height*.22f)
        val points = (0..40).map { i ->
            val t = i/40f
            Offset(start.x+(end.x-start.x)*t, start.y+(end.y-start.y)*t + 38f*kotlin.math.sin(t*Math.PI).toFloat())
        }
        points.zipWithNext().forEach { (a,b) -> drawLine(Cyan.copy(alpha=.75f),a,b,3f) }
        drawCircle(Color.White,5f,start)
        drawCircle(Cyan,7f,end)
    }
}

@Composable
fun SettingRow(title: String, detail: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical=8.dp), verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize=13.sp, fontWeight=FontWeight.SemiBold)
            Text(detail, color=Muted, fontSize=10.sp)
        }
        Switch(checked=checked,onCheckedChange=onChange)
    }
}
