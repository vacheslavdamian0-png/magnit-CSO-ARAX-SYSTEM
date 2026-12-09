package ru.magnit.kso.arax

import android.os.Bundle
import android.view.View
import android.content.pm.ActivityInfo
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

private val MagnitRed = Color(0xFFE30613)
private val DeepRed = Color(0xFFB9000B)
private val Ink = Color(0xFF202124)
private val Muted = Color(0xFF74777D)
private val Canvas = Color(0xFFF4F5F7)
private val Line = Color(0xFFE7E8EB)
private val Green = Color(0xFF198754)

private data class Product(val id: Int, val name: String, val category: String, val price: Int, val glyph: String, val age: Boolean = false)
private data class BasketLine(val product: Product, val count: Int = 1)

private val productPools = linkedMapOf(
    "Хлеб и выпечка" to listOf("Батон нарезной  батон 400 г","Хлеб пшеничный  500 г","Хлеб ржаной  650 г","Хлебцы хрустящие  100 г","Круассан с шоколадом  90 г","Булочка сдобная  80 г","Слойка с яблоком  100 г","Лаваш тонкий   两 шт.","Сушки ванильные  300 г","Багет французский  250 г"),
    "Молочные продукты" to listOf("Молоко 2,5%  900 мл","Молоко 3,2%  900 мл","Кефир 2,5%  900 мл","Ряженка  450 мл","Сметана 15%  300 г","Творог 5%  180 г","Йогурт клубничный   can.","Масло сливочное  180 г","Сыр Российский  200 г","Сыр плавленый  90 г"),
    "Овощи и фрукты" to listOf("Бананы весовые","Яблоки сезонные","Огурцы короткоплодные","Томаты красные","Картофель мытый","Мандарины","Лимоны","Морковь мытая","Виноград кишмиш","Перец сладкий"),
    "Сладости" to listOf("Шоколад молочный  90 г","Шоколад тёмный  80 г","Вафли сливочные  200 г","Печенье сахарное  300 г","Конфеты карамель  250 г","Батончик ореховый  50 г","Мармелад фруктовый  150 г","Зефир ванильный  250 г","Печенье с шоколадом  150 г","Пастила яблочная  100 г"),
    "Напитки" to listOf("Вода негазированная  1,5 л","Вода газированная  1,5 л","Лимонад цитрусовый  1 л","Кола  1 л","Сок яблочный  1 л","Морс клюквенный  1 л","Чай холодный  0,5 л","Энергетик демо 18+  0,45 л"),
    "Бакалея" to listOf("Макароны спиральки  450 г","Рис длиннозёрный  900 г","Гречка  800 г","Мука пшеничная  2 кг","Сахар-песок  1 кг","Соль пищевая  1 кг","Масло подсолнечное  1 л","Горошек консервированный  400 г","Кукуруза сладкая  340 г","Овсяные хлопья  500 г"),
    "Мясо и колбасы" to listOf("Колбаса Докторская  400 г","Сосиски молочные  350 г","Сардельки  500 г","Ветчина  300 г","Фарш домашний  400 г","Куриное филе  700 г","Бекон нарезка  150 г","Колбаса сырокопчёная  200 г"),
    "Заморозка" to listOf("Пельмени классические  800 г","Вареники с картофелем  450 г","Блины с творогом  360 г","Овощная смесь  400 г","Мороженое пломбир   стакан."),
    "Кофе и чай" to listOf("Чай чёрный  25 пак.","Чай зелёный  25 пак.","Кофе растворимый  95 г","Кофе молотый  250 г","Какао  150 г","Кофе 3 в 1  10 пак."),
    "Гигиена и дом" to listOf("Зубная паста  100 мл","Шампунь  400 мл","Мыло туалетное  90 г","Салфетки бумажные  100 шт.","Средство для посуды  500 мл","Губки кухонные  5 шт.","Батарейки AA  2 шт.","Пакет-майка","Жевательная резинка  14 г","Сменные кассеты для бритья")
)
private val categoryGlyphs = mapOf("Хлеб и выпечка" to "🥐","Молочные продукты" to "🥛","Овощи и фрукты" to "🍎","Сладости" to "🍫","Напитки" to "🥤","Бакалея" to "🥫","Мясо и колбасы" to "🥩","Заморозка" to "🧊","Кофе и чай" to "☕","Гигиена и дом" to "🧼")
private val catalog = buildList {
    var id = 1
    productPools.forEach { (category, names) ->
        repeat(if (category == "Овощи и фрукты") 20 else 18) { i ->
            val base = names[i % names.size]
            val price = when(category) {
                "Овощи и фрукты" -> listOf(69,89,99,119,139,159)[i % 6]
                "Молочные продукты" -> listOf(59,69,79,99,119,149,169)[i % 7]
                "Сладости" -> listOf(39,59,69,89,99,119,149)[i % 7]
                else -> listOf(39,49,59,79,89,99,129,149,179,229)[(id + i) % 10]
            }
            add(Product(id++, if (i < names.size) base else base + " · " + (i + 1), category, price, categoryGlyphs[category] ?: "🛍", base.contains("18+")))
        }
    }
}

class MainActivity : ComponentActivity() {
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = MagnitRed, background = Canvas, surface = Color.White)) { CheckoutApp() } }
    }
}

@Composable
private fun CheckoutApp() {
    var screen by remember { mutableStateOf("welcome") }
    var cart by remember { mutableStateOf(listOf<BasketLine>()) }
    var category by remember { mutableStateOf(productPools.keys.first()) }
    var query by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Product?>(null) }
    var priceProduct by remember { mutableStateOf<Product?>(null) }
    var priceText by remember { mutableStateOf("") }
    var priceOverrides by remember { mutableStateOf(mapOf<Int, Int>()) }
    var loyalty by remember { mutableStateOf("") }
    var cardsIssued by remember { mutableIntStateOf(0) }
    var receiptNumber by remember { mutableIntStateOf(1001) }
    var receiptSum by remember { mutableIntStateOf(0) }
    var maintenance by remember { mutableStateOf(false) }
    var staffTab by remember { mutableStateOf("Главная") }
    val total = cart.sumOf { (priceOverrides[it.product.id] ?: it.product.price) * it.count }

    Box(Modifier.fillMaxSize().background(Canvas)) {
        when {
            maintenance -> MaintenanceScreen(onExit = { maintenance = false; screen = "staff" })
            screen == "welcome" -> WelcomeScreen(onStart = { screen = "shop" }, onStaff = { screen = "login" })
            screen == "login" -> LoginScreen(code = code, onCode = { code = it }, onBack = { screen = "welcome" }, onLogin = {
                if (code == "619101") { role = "Продавец-консультант"; screen = "staff"; code = "" }
                else message = "Код сотрудника не распознан. Проверьте ввод."
            })
            screen == "staff" -> StaffScreen(role, staffTab, { staffTab = it }, cardsIssued, onBack = { screen = "welcome" },
                onIssue = { cardsIssued++; message = "Карта лояльности выпущена. Номер: " + buildString { repeat(16) { append(Random.nextInt(10)) } } },
                onReconcile = { screen = "reconcile" }, onPrice = { screen = "price" }, onMaintenance = { maintenance = true },
                onEnd = { screen = "welcome" })
            screen == "price" -> PriceScreen(catalog, priceOverrides, priceProduct, priceText,
                onSelect = { priceProduct = it; priceText = (priceOverrides[it.id] ?: it.price).toString() },
                onPrice = { priceText = it }, onSave = {
                    val p = priceProduct
                    val v = priceText.toIntOrNull()
                    if (p != null && v != null && v > 0) { priceOverrides = priceOverrides + (p.id to v); message = "Новая цена сохранена до конца смены."; priceProduct = null }
                    else message = "Введите корректную цену."
                }, onBack = { screen = "staff" })
            screen == "reconcile" -> ReconcileScreen(onBack = { screen = "staff" }, onFinish = { screen = "welcome" })
            screen == "payment" -> PaymentScreen(total, onPay = { receiptSum = total; receiptNumber++; screen = "receipt" }, onBack = { screen = "shop" })
            screen == "receipt" -> ReceiptScreen(cart, receiptSum, receiptNumber, onDone = { cart = emptyList(); loyalty = ""; screen = "welcome" })
            else -> ShopScreen(cart, category, query, loyalty, priceOverrides,
                onCategory = { category = it }, onQuery = { query = it }, onLoyalty = { loyalty = it.filter(Char::isDigit).take(16) },
                onAdd = { selected = it }, onStaff = { screen = "login" }, onPay = { if (cart.isNotEmpty()) screen = "payment" },
                onClear = { screen = "welcome" }, onPlus = { p -> cart = cart.map { if (it.product.id == p.id) it.copy(count = it.count + 1) else it } },
                onMinus = { p -> cart = cart.mapNotNull { if (it.product.id != p.id) it else if (it.count > 1) it.copy(count = it.count - 1) else null } },
                onRemove = { p -> cart = cart.filterNot { it.product.id == p.id } })
        }
        if (selected != null) {
            val p = selected!!
            Box(Modifier.fillMaxSize().background(Color(0x99000000)).clickable { selected = null }, contentAlignment = Alignment.Center) {
                Card(Modifier.width(430.dp).clickable(enabled = false) {}, shape = RoundedCornerShape(28.dp), elevation = CardDefaults.cardElevation(16.dp)) {
                    Column(Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("ДОБАВЛЕНИЕ ТОВАРА", color = MagnitRed, fontWeight = FontWeight.Black, fontSize = 14.sp)
                        Text(p.glyph, fontSize = 48.sp)
                        Text(p.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text((priceOverrides[p.id] ?: p.price).toString() + " ₽", fontSize = 28.sp, color = MagnitRed, fontWeight = FontWeight.Black)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { selected = null }, modifier = Modifier.weight(1f)) { Text("НЕТ") }
                            Button(onClick = { cart = if (cart.any { it.product.id == p.id }) cart.map { if (it.product.id == p.id) it.copy(count = it.count + 1) else it } else cart + BasketLine(p); selected = null }, modifier = Modifier.weight(1f)) { Text("ДОБАВИТЬ") }
                        }
                    }
                }
            }
        }
        if (message.isNotBlank()) {
            Box(Modifier.fillMaxSize().background(Color(0x99000000)).clickable { message = "" }, contentAlignment = Alignment.Center) {
                Card(Modifier.width(460.dp), shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.padding(26.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        Text("СООБЩЕНИЕ СИСТЕМЫ", color = MagnitRed, fontWeight = FontWeight.Black)
                        Text(message, fontSize = 19.sp)
                        Button(onClick = { message = "" }, modifier = Modifier.fillMaxWidth()) { Text("ПОНЯТНО") }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandHeader(title: String, subtitle: String = "КАССА САМООБСЛУЖИВАНИЯ · ДЕМО") {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(MagnitRed), contentAlignment = Alignment.Center) {
                Text("М", color = Color.White, fontWeight = FontWeight.Black, fontSize = 30.sp)
            }
            Column {
                Text(title, fontSize = 23.sp, fontWeight = FontWeight.Black, color = Ink)
                Text(subtitle, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Muted, letterSpacing = 1.sp)
            }
        }
        Text("ДЕМО-СИСТЕМА", color = MagnitRed, fontSize = 12.sp, fontWeight = FontWeight.Black,
            modifier = Modifier.clip(RoundedCornerShape(30.dp)).background(Color(0xFFFFE7E9)).padding(horizontal = 16.dp, vertical = 9.dp))
    }
}

@Composable
private fun WelcomeScreen(onStart: () -> Unit, onStaff: () -> Unit) {
    Row(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(DeepRed, MagnitRed, Color(0xFFFF3441))))) {
        Column(Modifier.weight(1.15f).fillMaxHeight().padding(start = 54.dp, top = 36.dp, bottom = 36.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("М", color = Color.White, fontSize = 70.sp, fontWeight = FontWeight.Black)
                Text("МАГНИТ", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                Text("КАССА САМООБСЛУЖИВАНИЯ", color = Color.White.copy(alpha = .85f), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Покупки без очереди", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Black)
                Text("Отсканируйте товары и оплачивайте покупки самостоятельно.", color = Color.White.copy(alpha = .9f), fontSize = 18.sp)
            }
            Text("ДЕМОНСТРАЦИОННЫЙ ПРОТОТИП · КСО №001", color = Color.White.copy(alpha = .75f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(.85f).fillMaxHeight().padding(38.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Card(Modifier.fillMaxWidth().height(270.dp), shape = RoundedCornerShape(30.dp), colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = .13f))) {
                Box(Modifier.fillMaxSize().padding(22.dp), contentAlignment = Alignment.Center) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                        listOf("🥖","🥛","🍎","🥤","🍫").forEachIndexed { i, glyph ->
                            Box(Modifier.width(65.dp).height((105 + i % 3 * 28).dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = .94f)), contentAlignment = Alignment.Center) {
                                Text(glyph, fontSize = 34.sp)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Button(onClick = onStart, modifier = Modifier.fillMaxWidth().height(78.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = DeepRed)) {
                Text("НАЧАТЬ ПОКУПКИ   →", fontSize = 23.sp, fontWeight = FontWeight.Black)
            }
            TextButton(onClick = onStaff, modifier = Modifier.padding(top = 12.dp)) { Text("ВХОД ДЛЯ СОТРУДНИКА", color = Color.White, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun LoginScreen(code: String, onCode: (String) -> Unit, onBack: () -> Unit, onLogin: () -> Unit) {
    Row(Modifier.fillMaxSize().background(Canvas), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Card(Modifier.width(650.dp), shape = RoundedCornerShape(28.dp), elevation = CardDefaults.cardElevation(8.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f).background(MagnitRed).fillMaxHeight().padding(28.dp), verticalArrangement = Arrangement.Center) {
                    Text("М", color = Color.White, fontSize = 60.sp, fontWeight = FontWeight.Black)
                    Text("СЛУЖЕБНЫЙ ДОСТУП", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Text("Войдите, чтобы открыть инструменты кассы.", color = Color.White.copy(alpha = .85f))
                }
                Column(Modifier.weight(1.2f).padding(28.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Авторизация", fontSize = 26.sp, fontWeight = FontWeight.Black)
                    OutlinedTextField(value = code, onValueChange = { onCode(it.filter(Char::isDigit).take(8)) }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Код сотрудника") }, singleLine = true, visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(14.dp))
                    Button(onClick = onLogin, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(14.dp)) { Text("ВОЙТИ") }
                    TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Вернуться на главную", color = Muted) }
                }
            }
        }
    }
}

@Composable
private fun StaffScreen(role: String, tab: String, onTab: (String) -> Unit, cards: Int, onBack: () -> Unit, onIssue: () -> Unit,
                        onReconcile: () -> Unit, onPrice: () -> Unit, onMaintenance: () -> Unit, onEnd: () -> Unit) {
    Row(Modifier.fillMaxSize().background(Canvas)) {
        Column(Modifier.width(250.dp).fillMaxHeight().background(Color(0xFF202124)).padding(22.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(MagnitRed), contentAlignment = Alignment.Center) { Text("М", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black) }
                    Spacer(Modifier.width(10.dp)); Text("МАГНИТ", color = Color.White, fontWeight = FontWeight.Black, fontSize = 19.sp)
                }
                Text("РАБОЧЕЕ МЕСТО", color = Color(0xFFB9BBC0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                listOf("Главная","Операции","Настройки").forEach { item ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if (tab == item) MagnitRed else Color.Transparent).clickable { onTab(item) }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (item == "Главная") "⌂" else if (item == "Операции") "▤" else "⚙", color = Color.White, fontSize = 20.sp)
                        Spacer(Modifier.width(12.dp)); Text(item, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Column {
                Text(role, color = Color.White, fontWeight = FontWeight.Bold)
                Text("КСО №001 · ДЕМО", color = Color(0xFFB9BBC0), fontSize = 11.sp)
                TextButton(onClick = onBack) { Text("← На экран кассы", color = Color.White) }
            }
        }
        Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 34.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column { Text("Меню сотрудника", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Ink); Text("Управление кассой и рабочей сменой", color = Muted) }
                Text(SimpleDateFormat("dd.MM.yyyy  HH:mm", Locale("ru")).format(Date()), color = Muted, fontWeight = FontWeight.SemiBold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                StatTile("СОСТОЯНИЕ КАССЫ", "Работает", "●", Green, Modifier.weight(1f))
                StatTile("ВЫДАНО КАРТ", cards.toString(), "▣", MagnitRed, Modifier.weight(1f))
                StatTile("СОТРУДНИК", role, "●", Color(0xFF3769B1), Modifier.weight(1f))
            }
            Text(if (tab == "Настройки") "Настройки и обслуживание" else if (tab == "Операции") "Операции кассы" else "Быстрые действия", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
            val actions = if (tab == "Настройки") listOf(Triple("Техническое обслуживание","Перевести кассу в режим обслуживания","⚙"), Triple("Завершить смену","Закрыть текущую демонстрационную смену","↗")) else if (tab == "Операции") listOf(Triple("Сверка итогов","Покупки, возвраты и выручка","▤"), Triple("Изменение цены","Временно изменить цену товара","₽"), Triple("Выдать карту лояльности","Создать внутреннюю демо-карту","▣")) else listOf(Triple("Сверка итогов","Посмотреть итоги и завершить смену","▤"), Triple("Изменение цены","Изменить цену выбранного товара","₽"), Triple("Выдать карту лояльности","Выпустить 16-значную карту","▣"), Triple("Техническое обслуживание","Заблокировать кассу для покупок","⚙"))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                actions.forEach { (title, desc, glyph) ->
                    StaffAction(title, desc, glyph, Modifier.weight(1f).height(174.dp), onClick = {
                        when(title) { "Сверка итогов" -> onReconcile(); "Изменение цены" -> onPrice(); "Выдать карту лояльности" -> onIssue(); "Техническое обслуживание" -> onMaintenance(); "Завершить смену" -> onEnd() }
                    })
                }
            }
            Spacer(Modifier.weight(1f))
            Text("Все изменения в этом прототипе демонстрационные и не передаются в реальные системы магазина.", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun StatTile(title: String, value: String, glyph: String, color: Color, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(color.copy(alpha = .1f)), contentAlignment = Alignment.Center) { Text(glyph, color = color, fontSize = 22.sp, fontWeight = FontWeight.Black) }
            Spacer(Modifier.width(12.dp))
            Column { Text(title, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold); Text(value, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
    }
}

@Composable
private fun StaffAction(title: String, desc: String, glyph: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier.clickable(onClick = onClick), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFFFFE8EA)), contentAlignment = Alignment.Center) { Text(glyph, color = MagnitRed, fontSize = 26.sp, fontWeight = FontWeight.Black) }
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, fontWeight = FontWeight.Black, fontSize = 16.sp, color = Ink)
                Text(desc, color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun PriceScreen(products: List<Product>, overrides: Map<Int, Int>, selected: Product?, price: String, onSelect: (Product) -> Unit, onPrice: (String) -> Unit, onSave: () -> Unit, onBack: () -> Unit) {
    Row(Modifier.fillMaxSize().background(Canvas).padding(24.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(Modifier.weight(1.2f).fillMaxHeight()) {
            Text("ИЗМЕНЕНИЕ ЦЕНЫ", fontSize = 26.sp, color = Ink, fontWeight = FontWeight.Black)
            Text("Выберите товар из демонстрационного каталога", color = Muted)
            Spacer(Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(products.take(80)) { p ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if (selected?.id == p.id) Color(0xFFFFE8EA) else Color.White).clickable { onSelect(p) }.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(p.glyph + "  " + p.name, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text((overrides[p.id] ?: p.price).toString() + " ₽", color = MagnitRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Card(Modifier.weight(.8f).fillMaxHeight(), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Новая стоимость", fontSize = 23.sp, fontWeight = FontWeight.Black)
                if (selected == null) Text("Сначала выберите товар в списке.", color = Muted)
                else {
                    Text(selected.name, fontWeight = FontWeight.Bold)
                    Text("Базовая цена: " + selected.price + " ₽", color = Muted)
                    OutlinedTextField(price, onPrice, modifier = Modifier.fillMaxWidth(), label = { Text("Новая цена, ₽") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    Button(onClick = onSave, modifier = Modifier.fillMaxWidth().height(54.dp)) { Text("СОХРАНИТЬ ДО КОНЦА СМЕНЫ") }
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("НАЗАД") }
            }
        }
    }
}

@Composable
private fun ReconcileScreen(onBack: () -> Unit, onFinish: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Canvas).padding(32.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        BrandHeader("Сверка итогов", "ЗАКРЫТИЕ ДЕМОНСТРАЦИОННОЙ СМЕНЫ")
        Text("Сверка завершена", color = Green, fontSize = 25.sp, fontWeight = FontWeight.Black)
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            listOf("Покупок" to "0","Возвратов" to "0","Выручка" to "0,00 ₽","Средний чек" to "0,00 ₽").forEach { (a,b) ->
                Card(Modifier.weight(1f).height(120.dp), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.Center) { Text(a, color = Muted); Text(b, fontSize = 25.sp, fontWeight = FontWeight.Black) } }
            }
        }
        Spacer(Modifier.weight(1f))
        Text("Желаете завершить смену?", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onFinish, modifier = Modifier.weight(1f).height(58.dp)) { Text("ДА, ЗАВЕРШИТЬ СМЕНУ") }
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f).height(58.dp)) { Text("НЕТ, ВЕРНУТЬСЯ") }
        }
    }
}

@Composable
private fun MaintenanceScreen(onExit: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0xFF171717)), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("⚠", color = Color(0xFFFFD000), fontSize = 86.sp)
            Text("КАССА ВРЕМЕННО НЕДОСТУПНА", color = Color(0xFFFFD000), fontSize = 28.sp, fontWeight = FontWeight.Black)
            Text("Ожидается приход мастера.", color = Color.White, fontSize = 18.sp)
            Button(onClick = onExit, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD000), contentColor = Ink)) { Text("ВЕРНУТЬСЯ В МЕНЮ СОТРУДНИКА") }
        }
    }
}

@Composable
private fun ShopScreen(cart: List<BasketLine>, category: String, query: String, loyalty: String, overrides: Map<Int, Int>,
                       onCategory: (String) -> Unit, onQuery: (String) -> Unit, onLoyalty: (String) -> Unit, onAdd: (Product) -> Unit,
                       onStaff: () -> Unit, onPay: () -> Unit, onClear: () -> Unit, onPlus: (Product) -> Unit, onMinus: (Product) -> Unit, onRemove: (Product) -> Unit) {
    Row(Modifier.fillMaxSize().background(Canvas).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.weight(1.55f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BrandHeader("Добро пожаловать за покупками")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(productPools.keys.toList()) { c ->
                    val active = category == c
                    Surface(onClick = { onCategory(c) }, shape = RoundedCornerShape(12.dp), color = if (active) MagnitRed else Color.White, border = if (active) null else androidx.compose.foundation.BorderStroke(1.dp, Line)) {
                        Row(Modifier.padding(horizontal = 13.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text((categoryGlyphs[c] ?: "🛍") + "  " + c, color = if (active) Color.White else Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            OutlinedTextField(query, onQuery, modifier = Modifier.fillMaxWidth().height(54.dp), singleLine = true, shape = RoundedCornerShape(14.dp), label = { Text("Найти товар по названию") })
            val shown = catalog.filter { (query.isNotBlank() || it.category == category) && (query.isBlank() || it.name.contains(query, true) || it.category.contains(query, true)) }
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(shown) { p ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(58.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFFFFF1F1)), contentAlignment = Alignment.Center) { Text(p.glyph, fontSize = 31.sp) }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(p.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(p.category + if (p.age) " · 18+" else "", fontSize = 10.sp, color = Muted)
                                Text((overrides[p.id] ?: p.price).toString() + " ₽", color = MagnitRed, fontSize = 17.sp, fontWeight = FontWeight.Black)
                            }
                            Button(onClick = { onAdd(p) }, shape = RoundedCornerShape(11.dp), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)) { Text("ДОБАВИТЬ", fontSize = 11.sp, fontWeight = FontWeight.Black) }
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onStaff) { Text("СОТРУДНИК") }
                OutlinedButton(onClick = onClear) { Text("ЗАВЕРШИТЬ ПОКУПКИ") }
            }
        }
        Card(Modifier.weight(.82f).fillMaxHeight(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("МОЯ КОРЗИНА", fontSize = 19.sp, fontWeight = FontWeight.Black, color = Ink)
                    Text(cart.sumOf { it.count }.toString() + " шт.", color = Muted, fontSize = 12.sp)
                }
                HorizontalDivider(color = Line)
                if (cart.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("🛒", fontSize = 50.sp)
                            Text("Корзина пока пуста", color = Muted, fontWeight = FontWeight.Bold)
                            Text("Добавьте товары из каталога", color = Muted, fontSize = 11.sp)
                        }
                    }
                } else {
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(cart) { line ->
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(line.product.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(((overrides[line.product.id] ?: line.product.price) * line.count).toString() + " ₽", modifier = Modifier.weight(1f), color = MagnitRed, fontWeight = FontWeight.Black)
                                    TextButton(onClick = { onMinus(line.product) }, contentPadding = PaddingValues(4.dp)) { Text("−") }
                                    Text(line.count.toString(), fontWeight = FontWeight.Bold)
                                    TextButton(onClick = { onPlus(line.product) }, contentPadding = PaddingValues(4.dp)) { Text("+") }
                                    TextButton(onClick = { onRemove(line.product) }, contentPadding = PaddingValues(4.dp)) { Text("×", color = MagnitRed) }
                                }
                                HorizontalDivider(color = Line)
                            }
                        }
                    }
                }
                OutlinedTextField(loyalty, onLoyalty, modifier = Modifier.fillMaxWidth(), label = { Text("Карта лояльности · 16 цифр") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(12.dp))
                val sum = cart.sumOf { (overrides[it.product.id] ?: it.product.price) * it.count }
                Text("ИТОГО К ОПЛАТЕ", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(String.format(Locale("ru"), "%,d ₽", sum).replace(',', ' '), fontSize = 29.sp, fontWeight = FontWeight.Black, color = Ink)
                Button(onClick = onPay, enabled = cart.isNotEmpty(), modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(14.dp)) { Text("ПЕРЕЙТИ К ОПЛАТЕ", fontWeight = FontWeight.Black) }
            }
        }
    }
}

@Composable
private fun PaymentScreen(total: Int, onPay: () -> Unit, onBack: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Canvas), contentAlignment = Alignment.Center) {
        Card(Modifier.width(570.dp), shape = RoundedCornerShape(26.dp)) {
            Column(Modifier.padding(30.dp), verticalArrangement = Arrangement.spacedBy(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("ОПЛАТА ПОКУПКИ", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Black)
                Text("Демонстрационный режим · реальные платежи не выполняются", color = Muted)
                Text(String.format(Locale("ru"), "%,d ₽", total).replace(',', ' '), color = MagnitRed, fontSize = 42.sp, fontWeight = FontWeight.Black)
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFFF0F1F3)).padding(20.dp), contentAlignment = Alignment.Center) { Text("Приложите карту к терминалу\n(имитация оплаты)", textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = Ink, fontSize = 17.sp) }
                Button(onClick = onPay, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("ПОДТВЕРДИТЬ ДЕМО-ОПЛАТУ") }
                TextButton(onClick = onBack) { Text("Назад к корзине") }
            }
        }
    }
}

@Composable
private fun ReceiptScreen(cart: List<BasketLine>, total: Int, number: Int, onDone: () -> Unit) {
    Row(Modifier.fillMaxSize().background(Canvas).padding(24.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Card(Modifier.width(570.dp).fillMaxHeight(), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("ПОКУПКА ЗАВЕРШЕНА", color = Green, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Text("МАГНИТ", fontSize = 28.sp, fontWeight = FontWeight.Black, color = MagnitRed)
                Text("ДЕМОНСТРАЦИОННЫЙ ЧЕК №" + number, color = Muted, fontSize = 11.sp)
                Text(SimpleDateFormat("dd.MM.yyyy  HH:mm", Locale("ru")).format(Date()), color = Muted, fontSize = 11.sp)
                HorizontalDivider(Modifier.padding(vertical = 10.dp))
                LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                    items(cart) { line -> Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(line.product.name + " × " + line.count, modifier = Modifier.weight(1f), fontSize = 12.sp)
                        Text(((line.product.price) * line.count).toString() + " ₽", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    } }
                }
                HorizontalDivider(Modifier.padding(vertical = 10.dp))
                Text("ИТОГО: " + total + " ₽", fontSize = 25.sp, fontWeight = FontWeight.Black)
                Text("НЕ ФИСКАЛЬНЫЙ · ОПЛАТА НЕ ПРОИЗВОДИЛАСЬ", color = MagnitRed, fontSize = 10.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(10.dp))
                Button(onClick = onDone, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("ЗАВЕРШИТЬ") }
            }
        }
    }
}
