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
    // 新增：紀錄目前的提示文字狀態，預設為原本的文字
    var hintText by remember { mutableStateOf("上下捲動，點選動物") }

    // 保留原本的外層 Row，讓左側與右側並排
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // --- 左側區塊：完整保留你原本的 Column ---
        Column(
            modifier = Modifier
                .weight(0.28f) // 佔螢幕寬度約 28%
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()) // 上下捲動
        ) {
            Text( "何慧馨" ) // 【原本保留】

            Spacer(modifier = Modifier.height(20.dp)) // 【原本保留】

            // 標題文字
            Text(text = "動物塗鴉 (何慧馨 )")
            Spacer(modifier = Modifier.height(8.dp))

            // 修改：改為顯示狀態變數 hintText，點選圖片後會跟著變換
            Text(text = hintText)
            Spacer(modifier = Modifier.height(8.dp))

            // 新增：幸福魚 (fish)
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

            // 【原本保留】喜樂羊 (sheep)，並加上 clickable 觸控事件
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

            // 新增：平安鴿 (dove)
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

        // --- 右側區塊：完全保留上一題的按鈕、提示文字與 Canvas ---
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

                Button(onClick = { /* 之後寫清除邏輯 */ }) {
                    Text(text = "清除")
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(text = "請在畫布塗鴉，再按「辨識」")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .border(width = 2.dp, color = Color.Blue)
            ) {
                // 之後繪圖的程式碼寫在這裡
            }
        }
    }
}