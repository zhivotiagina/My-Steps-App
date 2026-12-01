package com.example.mystepcounter

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Background = Color(0xFF171820)
private val CardColor = Color(0xFF252733)
private val Purple = Color(0xFFC084FC)
private val Peach = Color(0xFFFBBF77)
private val Mint = Color(0xFF5EEAD4)
private val White = Color(0xFFF5F5F7)
private val Grey = Color(0xFFAAAAB5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                StepCounterApp()
            }
        }
    }
}

@Composable
private fun StepCounterApp() {
    val context = androidx.compose.ui.platform.LocalContext.current

    val prefs = remember {
        context.getSharedPreferences(
            "step_counter_data",
            Context.MODE_PRIVATE
        )
    }

    val todayKey = remember {
        SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).format(Date())
    }

    var steps by remember {
        mutableIntStateOf(prefs.getInt(todayKey, 0))
    }

    var input by remember {
        mutableStateOf("")
    }

    var selectedScreen by remember {
        mutableIntStateOf(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Text(
            text = "Мои шаги",
            color = White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                start = 20.dp,
                top = 24.dp,
                end = 20.dp,
                bottom = 4.dp
            )
        )

        Text(
            text = "Твоя активность каждый день",
            color = Grey,
            fontSize = 14.sp,
            modifier = Modifier.padding(
                start = 20.dp,
                bottom = 18.dp
            )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScreenButton(
                text = "Сегодня",
                selected = selectedScreen == 0,
                modifier = Modifier.weight(1f),
                onClick = { selectedScreen = 0 }
            )

            ScreenButton(
                text = "Сводка",
                selected = selectedScreen == 1,
                modifier = Modifier.weight(1f),
                onClick = { selectedScreen = 1 }
            )
        }

        if (selectedScreen == 0) {
            TodayScreen(
                steps = steps,
                input = input,
                onInputChange = { input = it },
                onAdd = {
                    val amount = input.toIntOrNull() ?: 0

                    if (amount > 0) {
                        steps += amount
                        prefs.edit().putInt(todayKey, steps)
                            .apply()
                        input = ""
                    }
                },
                onReset = {
                    steps = 0
                    prefs.edit()
                        .putInt(todayKey, 0)
                        .apply()
                }
            )
        } else {
            SummaryScreen(prefs = prefs)
        }
    }
}
@Composable
private fun ScreenButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Mint else CardColor,
            contentColor = if (selected) Background else White
        )
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TodayScreen(
    steps: Int,
    input: String,
    onInputChange: (String) -> Unit,
    onAdd: () -> Unit,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Твоя активность",
            color = White,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        ActivityRings(steps = steps)

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = steps.toString(),
            color = White,
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "шагов сегодня",
            color = Grey,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        GoalRow(
            title = "Основная цель",
            description = "10 000 шагов",
            color = Purple,
            progress = steps / 10000f
        )

        GoalRow(
            title = "Активность",
            description = "6 000 шагов",
            color = Peach,
            progress = steps / 6000f
        )

        GoalRow(
            title = "Начало движения",
            description = "3 000 шагов",
            color = Mint,
            progress = steps / 3000f
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardColor
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "Добавить шаги",
                    color = White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = input,
                    onValueChange = { value ->
                        onInputChange(
                            value.filter { it.isDigit() }
                        )
                    },
                    label = {
                        Text("Количество шагов")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onAdd,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Mint,
                        contentColor = Background
                    )
                ) {
                    Text(
                        text = "Добавить",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier.fillMaxWidth()
                ) {Text("Обнулить шаги за сегодня")
                }
            }
        }
    }
}
@Composable
private fun ActivityRings(steps: Int) {
    val goals = listOf(
        Triple(Purple, 10000f, 0f),
        Triple(Peach, 6000f, 26f),
        Triple(Mint, 3000f, 52f)
    )

    Canvas(
        modifier = Modifier.size(220.dp)
    ) {
        val strokeWidth = 18.dp.toPx()

        goals.forEach { goal ->
            val color = goal.first
            val target = goal.second
            val inset = goal.third.dp.toPx()

            val diameter = size.width - inset * 2
            val fraction = (steps / target).coerceIn(0f, 1f)

            drawArc(
                color = color.copy(alpha = 0.18f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(diameter, diameter),
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round
                )
            )

            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * fraction,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(diameter, diameter),
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round
                )
            )
        }
    }
}

@Composable
private fun GoalRow(
    title: String,
    description: String,
    color: Color,
    progress: Float
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            color = color,
                            shape = RoundedCornerShape(50)
                        )
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = title,
                    color = White,
                    fontSize = 14.sp
                )
            }

            Text(
                text = description,
                color = Grey,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(7.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .background(
                    color = CardColor,
                    shape = RoundedCornerShape(50)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(
                        progress.coerceIn(0f, 1f)
                    )
                    .height(7.dp)
                    .background(
                        color = color,
                        shape = RoundedCornerShape(50)
                    )
            )
        }
    }
}
@Composable
private fun SummaryScreen(
    prefs: SharedPreferences
) {
    val days = remember {
        val result = mutableListOf<Pair<String, Int>>()

        for (offset in 6 downTo 0) {
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -offset)

            val key = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            ).format(calendar.time)

            val label = if (offset == 0) {
                "Сегодня"
            } else {
                SimpleDateFormat(
                    "EEE, d MMM",
                    Locale("ru", "RU")
                ).format(calendar.time)
            }

            result.add(
                label to prefs.getInt(key, 0)
            )
        }

        result
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Статистика",
            color = White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Твои результаты за последние 7 дней",
            color = Grey,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardColor
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "День",
                        color = Grey,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Шаги",
                        color = Grey,
                        fontWeight = FontWeight.Bold
                    )
                }

                HorizontalDivider(
                    color = Grey.copy(alpha = 0.25f)
                )

                days.forEach { day ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 13.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = day.first,
                                color = White,
                                fontSize = 14.sp
                            )

                            Text(
                                text = "%,d".format(
                                    Locale.getDefault(),
                                    day.second
                                ),
                                color = Mint,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .background(
                                    color = Background,
                                    shape = RoundedCornerShape(50)
                                )
                        ) {

                            Box(

                                modifier = Modifier

                                    .fillMaxWidth(

                                        (day.second / 10000f)

                                            .coerceIn(0f, 1f)

                                    )

                                    .height(7.dp)

                                    .background(

                                        color = Purple,

                                        shape = RoundedCornerShape(50)

                                    )

                            )

                        }

                    }

                    HorizontalDivider(

                        color = Grey.copy(alpha = 0.12f)

                    )

                }

            }

        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(

            text = "Цель на день — 10 000 шагов",
            color = Grey,

            fontSize = 13.sp

        )

    }

}
//Обновление проекта: проверка Git Push