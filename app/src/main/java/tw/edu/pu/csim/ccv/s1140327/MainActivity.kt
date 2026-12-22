package tw.edu.pu.csim.ccv.s1140327

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import tw.edu.pu.csim.ccv.s1140327.ui.theme.S1140327Theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color

import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            S1140327Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExamScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ExamScreen(modifier: Modifier = Modifier) {
    // 保留第三題：紀錄目前的提示文字狀態
    var hintText by remember { mutableStateOf("上下捲動，點選動物") }

    // 新增第四題：儲存所有的筆畫路徑（每一筆是一個 List<Offset>），以及用來觸發畫面重繪的計數器
    val paths = remember { mutableStateListOf<List<Offset>>() }
    var currentPath by remember { mutableStateOf<List<Offset>>(emptyList()) }

    // 保留原本的外層 Row，讓左側與右側並排
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // --- 左側區塊：完整保留前面所有內容 ---
        Column(
            modifier = Modifier
                .weight(0.28f) // 佔螢幕寬度約 28%
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()) // 上下捲動
        ) {
            Text( "何慧馨" ) // 【原本保留】

            Spacer(modifier = Modifier.height(20.dp)) // 【原本保留】

            Text(text = "動物塗鴉 (何慧馨)")
            Spacer(modifier = Modifier.height(8.dp))

            Text(text = hintText)
            Spacer(modifier = Modifier.height(8.dp))

            // 幸福魚 (fish)
            Image(
                painter = painterResource(id = R.drawable.fish),
                contentDescription = "fish",
                modifier = Modifier
                    .size(150.dp)
                    .clickable {
                        hintText = "請畫出 幸福魚 (fish)"
                    }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 【原本保留】喜樂羊 (sheep)
            Image(
                painter = painterResource(id = R.drawable.sheep),
                contentDescription = "sheep",
                modifier = Modifier
                    .size(150.dp)
                    .clickable {
                        hintText = "請畫出 喜樂羊 (sheep)"
                    }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 平安鴿 (dove)
            Image(
                painter = painterResource(id = R.drawable.dove),
                contentDescription = "dove",
                modifier = Modifier
                    .size(150.dp)
                    .clickable {
                        hintText = "請畫出 平安鴿 (dove)"
                    }
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // --- 右側區塊：保留版面，並新增塗鴉與清除功能 ---
        Column(
            modifier = Modifier
                .weight(0.72f) // 佔螢幕寬度約 72%
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = { /* 之後寫辨識邏輯 */ }) {
                    Text(text = "辨識")
                }

                Spacer(modifier = Modifier.width(12.dp))

                // 修改：點擊「清除」時，清空所有已畫的筆畫與當前筆畫
                Button(onClick = {
                    paths.clear()
                    currentPath = emptyList()
                }) {
                    Text(text = "清除")
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(text = "請在畫布塗鴉，再按「辨識」")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 修改：加上 pointerInput 偵測拖曳手勢，並在 Canvas 中繪製所有路徑
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .border(width = 2.dp, color = Color.Blue)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPath = listOf(offset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPath = currentPath + change.position
                            },
                            onDragEnd = {
                                if (currentPath.isNotEmpty()) {
                                    paths.add(currentPath)
                                    currentPath = emptyList()
                                }
                            }
                        )
                    }
            ) {
                // 畫出已經完成的所有筆畫
                paths.forEach { points ->
                    if (points.size > 1) {
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = Color.Black,
                            style = Stroke(
                                width = 8f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }

                // 畫出正在拖曳中的這一筆
                if (currentPath.size > 1) {
                    val path = Path().apply {
                        moveTo(currentPath.first().x, currentPath.first().y)
                        for (i in 1 until currentPath.size) {
                            lineTo(currentPath[i].x, currentPath[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = Color.Black,
                        style = Stroke(
                            width = 8f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }
    }
}