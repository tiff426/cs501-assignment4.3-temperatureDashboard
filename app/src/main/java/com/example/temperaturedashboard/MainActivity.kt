package com.example.temperaturedashboard

import android.os.Bundle
import java.util.Calendar
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import com.example.temperaturedashboard.ui.theme.TemperatureDashboardTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import kotlin.random.Random

data class Reading(val timestamp : String, val value : Number)

class MainActivity : ComponentActivity() {
    private val viewModel: MyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
//            TemperatureDashboardTheme {
//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    Greeting(
//                        name = "Android",
//                        modifier = Modifier.padding(innerPadding)
//                    )
//                }
//            }
            Dashboard(viewModel=viewModel)
        }
    }
}

//@Composable
//fun Greeting(name: String, modifier: Modifier = Modifier) {
//    Text(
//        text = "Hello $name!",
//        modifier = modifier
//    )
//}
//
//@Preview(showBackground = true)
//@Composable
//fun GreetingPreview() {
//    TemperatureDashboardTheme {
//        Greeting("Android")
//    }
//}

class MyViewModel : ViewModel() {
    val samples = MutableStateFlow<List<Reading>>(emptyList())
    val readSamples = samples
    var generate by mutableStateOf(true)
    // function to generate new samples
    fun addSample(sample: Reading) {
//        val sample = Random.nextDouble(65.00, 86.00) // inclusive, exclusive
//        val reading = Reading(, sample)
        samples.update {
            currentValue -> (currentValue + sample ).takeLast(20)
        }
    }

    fun generateReading() {
        val calendar = Calendar.getInstance()
        val hours = calendar.get(Calendar.HOUR_OF_DAY)
        val minutes = calendar.get(Calendar.MINUTE)
        val seconds = calendar.get(Calendar.SECOND)

        // Format as HH:mm:ss
        val timestamp = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        val sample = Random.nextDouble(65.00, 86.00) // inclusive, exclusive
        val reading = Reading(timestamp, sample)
        addSample(reading) // automatically add the reading to the list
    }

}

@Composable
fun Dashboard(viewModel: MyViewModel = MyViewModel()) {
//    var generate by rememberSaveable { mutableStateOf(true) }
    val readings by viewModel.samples.collectAsState()
    LaunchedEffect(viewModel.generate) {
        while (viewModel.generate) {
            delay(2000) // coroutine
            viewModel.generateReading()
        }
    }

    //
    val avg: Double = if (readings.isEmpty()) 0.0
    else readings.map { it.value.toDouble() }.average()
    val min: Double = readings.minOfOrNull { it.value.toDouble() } ?: 0.0
    val max: Double = readings.maxOfOrNull { it.value.toDouble() } ?: 0.0

    // for chart
    val zipList: List<Pair<Double, Double>> = readings.map { it.value.toDouble() }.zipWithNext()

    Column(
        modifier = Modifier.padding(top = 24.dp)
    ) {
        Column() {
            Text("Average: $avg")
            Text("Minimum: $min")
            Text("Maximum: $max")
        }
        Button(onClick={viewModel.generate = !viewModel.generate}) {
            Text(if(viewModel.generate){"pause generation"}else{"generate"})
        }
        // chart??
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp) // <- fixed height so it doesn’t take the full screen
                .background(Color.LightGray),
            onDraw = {
                val count = readings.size
                if (count < 2) return@Canvas

                val widthStep = size.width / (count - 1)
                val heightScale = if (max == min) 1.0 else size.height / (max - min)

                for (i in 0 until count - 1) {
                    val x1 = i * widthStep
                    val y1 = size.height - ((readings[i].value.toDouble() - min) * heightScale).toFloat()
                    val x2 = (i + 1) * widthStep
                    val y2 = size.height - ((readings[i + 1].value.toDouble() - min) * heightScale).toFloat()

                    drawLine(
                        color = Color.Red,
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = 3f
                    )
                }
            })
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(readings) { sample ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color.Cyan
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = sample.value.toString(),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(text = sample.timestamp)
                }
            }
        }
    }
}