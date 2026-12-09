package ru.magnit.kso.arax

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val MagnitRed = Color(0xFFD71920)
private val Ink = Color(0xFF202124)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        setContent { MaterialTheme { KsoApp() } }
    }
}

@Composable
private fun KsoApp() {
    var started by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(1800); loading = false }
    when {
        loading -> LoadingScreen()
        !started -> Box(Modifier.fillMaxSize().background(MagnitRed).padding(32.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(26.dp)) {
                Text("МАГНИТ", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Black)
                Text("Добро пожаловать!", color = Color.White, fontSize = 25.sp)
                Button(onClick = { started = true }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Ink),
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.width(360.dp).height(82.dp)) {
                    Text("➜  Начать покупки", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                }
                Text("КСО №001 · ДЕМОНСТРАЦИОННЫЙ РЕЖИМ", color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
            }
        }
        else -> ShoppingScreen(onExit = { started = false })
    }
}

@Composable
private fun LoadingScreen() {
    var step by remember { mutableIntStateOf(0) }
    val messages = listOf("Подготавливаем кассу…", "Проверяем каталог товаров…", "Настраиваем меню сотрудника…", "Готовим рабочее место…")
    LaunchedEffect(Unit) { while (true) { kotlinx.coroutines.delay(450); step = (step + 1) % messages.size } }
    Box(Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("МАГНИТ", color = MagnitRed, fontSize = 42.sp, fontWeight = FontWeight.Black)
            CircularProgressIndicator(color = MagnitRed)
            Text(messages[step], color = Ink, fontSize = 20.sp)
        }
    }
}

@Composable
private fun ShoppingScreen(onExit: () -> Unit) {
    var cart by remember { mutableStateOf(listOf<String>()) }
    var page by remember { mutableStateOf("Покупки") }
    Row(Modifier.fillMaxSize().background(Color(0xFFF4F4F4)).padding(18.dp), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
        Column(Modifier.weight(1.4f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("МАГНИТ  ·  КАССА САМООБСЛУЖИВАНИЯ", color = MagnitRed, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text(page, color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            if (page == "Покупки") {
                listOf("Хлеб пшеничный", "Молоко 2,5%", "Бананы", "Вода питьевая").forEach { item ->
                    OutlinedButton(onClick = { cart = cart + item }, modifier = Modifier.fillMaxWidth().height(58.dp)) {
                        Text("＋  $item", fontSize = 19.sp)
                    }
                }
            } else {
                Text("Демонстрационный раздел. Функции будут добавлены следующим этапом.", fontSize = 19.sp)
            }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { page = "Покупки" }) { Text("Каталог") }
                OutlinedButton(onClick = { page = "Карта лояльности" }) { Text("Карта лояльности") }
                OutlinedButton(onClick = { page = "Оплата · демо" }) { Text("Оплата") }
            }
        }
        Card(Modifier.weight(1f).fillMaxHeight(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("ВАША КОРЗИНА", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                if (cart.isEmpty()) Text("Добавьте товары из каталога", color = Color.Gray)
                cart.forEachIndexed { index, item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(item, Modifier.weight(1f))
                        TextButton(onClick = { cart = cart.filterIndexed { i, _ -> i != index } }) { Text("Убрать") }
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("ИТОГО: " + (cart.size * 79).toString() + ",00 ₽", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Button(onClick = { cart = emptyList() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MagnitRed)) { Text("Отменить покупку") }
                OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth()) { Text("На главный экран") }
            }
        }
    }
}
