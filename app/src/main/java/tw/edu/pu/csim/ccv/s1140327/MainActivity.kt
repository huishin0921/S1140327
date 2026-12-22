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
    // 新增：外層改用 Row，讓左側（你原本的內容）與右側（按鈕與畫布）並排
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
                .verticalScroll(rememberScrollState()) // 新增：讓動物圖片區可以上下捲動
        ) {
            Text( "何慧馨" ) // 【原本保留】

            Spacer(modifier = Modifier.height(20.dp)) // 【原本保留】

            // 新增：圖片要求顯示的標題與提示文字
            Text(text = "動物塗鴉 (何慧馨)")
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "上下捲動，點選動物")
            Spacer(modifier = Modifier.height(8.dp))

            Image(
                painter = painterResource(id = R.drawable.sheep),
                contentDescription = "sheep",
                modifier = Modifier.size(150.dp)
            ) // 【原本保留】

            // 之後有其他動物圖片（如 fish），可以直接在這裡往下新增 Image(...)
            Image(
                painter = painterResource(id = R.drawable.fish),
                contentDescription = "sheep",
                modifier = Modifier.size(150.dp)
            )

            Image(
                painter = painterResource(id = R.drawable.dove),
                contentDescription = "sheep",
                modifier = Modifier.size(150.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // --- 右側區塊：新增按鈕、提示文字與 Canvas ---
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