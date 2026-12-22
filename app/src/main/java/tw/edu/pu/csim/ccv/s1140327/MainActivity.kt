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

import androidx.compose.runtime.LaunchedEffect
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.Ink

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
    // 保留第三題：紀錄目前的提示文字狀態，以及新增記錄目前目標動物的英文名稱
    var hintText by remember { mutableStateOf("上下捲動，點選動物") }
    var targetAnimal by remember { mutableStateOf("") } // "fish", "sheep", "dove"

    // 保留第四題：儲存所有的筆畫路徑與目前正在畫的這一筆
    val paths = remember { mutableStateListOf<List<Offset>>() }
    var currentPath by remember { mutableStateOf<List<Offset>>(emptyList()) }

    // 新增第五題：右側辨識結果提示文字
    var resultText by remember { mutableStateOf("請在畫布塗鴉，再按「辨識」") }
    var isModelReady by remember { mutableStateOf(false) }

    // 新增第五題：初始化 zxx-Zsym-x-autodraw 模型與辨識器
    val modelIdentifier = remember {
        DigitalInkRecognitionModelIdentifier.fromLanguageTag("zxx-Zsym-x-autodraw")
    }
    val model = remember {
        modelIdentifier?.let { DigitalInkRecognitionModel.builder(it).build() }
    }
    val recognizer = remember {
        model?.let {
            DigitalInkRecognition.getClient(
                DigitalInkRecognizerOptions.builder(it).build()
            )
        }
    }

    // 進入畫面時自動下載辨識模型
    LaunchedEffect(model) {
        if (model != null) {
            val remoteModelManager = RemoteModelManager.getInstance()
            remoteModelManager.download(model, DownloadConditions.Builder().build())
                .addOnSuccessListener {
                    isModelReady = true
                }
                .addOnFailureListener { e ->
                    resultText = "模型下載失敗: ${e.message}"
                }
        }
    }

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
                        targetAnimal = "fish"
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
                        targetAnimal = "sheep"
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
                        targetAnimal = "dove"
                    }
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // --- 右側區塊：保留版面，新增辨識邏輯與結果顯示 ---
        Column(
            modifier = Modifier
                .weight(0.72f) // 佔螢幕寬度約 72%
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 修改：點擊「辨識」按鈕，執行 ML Kit 辨識
                Button(onClick = {
                    if (paths.isEmpty()) {
                        resultText = "請先塗鴉"
                    } else if (!isModelReady || recognizer == null) {
                        resultText = "辨識模型下載中，請稍候..."
                    } else {
                        // 將畫布上的所有筆畫轉換成 ML Kit 的 Ink 物件
                        val inkBuilder = Ink.builder()
                        paths.forEach { points ->
                            val strokeBuilder = Ink.Stroke.builder()
                            points.forEachIndexed { index, offset ->
                                strokeBuilder.addPoint(
                                    Ink.Point.create(offset.x, offset.y, index.toLong())
                                )
                            }
                            inkBuilder.addStroke(strokeBuilder.build())
                        }
                        val ink = inkBuilder.build()

                        // 呼叫辨識器進行辨識
                        recognizer.recognize(ink)
                            .addOnSuccessListener { result ->
                                if (result.candidates.isNotEmpty()) {
                                    val predicted = result.candidates[0].text
                                    if (targetAnimal.isNotEmpty() && predicted.equals(targetAnimal, ignoreCase = true)) {
                                        resultText = "辨識結果: $predicted ，答對了！"
                                    } else {
                                        resultText = "辨識結果: $predicted ，與題目不符！"
                                    }
                                } else {
                                    resultText = "無法辨識"
                                }
                            }
                            .addOnFailureListener { e ->
                                resultText = "辨識失敗: ${e.message}"
                            }
                    }
                }) {
                    Text(text = "辨識")
                }

                Spacer(modifier = Modifier.width(12.dp))

                // 保留並擴充：點擊「清除」時清空筆畫與重設提示文字
                Button(onClick = {
                    paths.clear()
                    currentPath = emptyList()
                    resultText = "請在畫布塗鴉，再按「辨識」"
                }) {
                    Text(text = "清除")
                }

                Spacer(modifier = Modifier.width(16.dp))

                // 修改：動態顯示辨識結果或提示訊息
                Text(text = resultText)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 保留第四題：畫布塗鴉功能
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