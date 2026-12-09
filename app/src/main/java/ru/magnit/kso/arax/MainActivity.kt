package ru.magnit.kso.arax

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

private val Red=Color(0xFFD71920)
private val Bg=Color(0xFFF2F2F2)
data class Item(val id:Int,val name:String,val cat:String,val price:Int,val adult:Boolean=false)
data class Line(val item:Item,val qty:Int=1)

private val counts=linkedMapOf(
"Выпечка и хлеб" to 20,"Молочная продукция" to 25,"Детское питание" to 20,"Овощи и фрукты" to 20,
"Сладости и шоколад" to 25,"Энергетики, газировка и вода" to 25,"Кофе и чай" to 15,"Бакалея и консервы" to 25,
"Мясо и колбасы" to 20,"Рыба и морепродукты" to 10,"Замороженные продукты" to 15,"Алкоголь" to 15,
"Табачная продукция" to 10,"Бритвы и товары около кассы" to 15,"Гигиена и косметика" to 15,
"Бытовая химия" to 10,"Корм для животных" to 5,"Сезонные и прочие товары" to 10)
private val seeds=listOf("Хлеб пшеничный","Молоко 2,5%","Пюре детское","Бананы","Шоколад молочный","Вода питьевая",
"Чай чёрный","Макароны","Колбаса докторская","Филе сельди","Пельмени","Напиток алкогольный демо 18+",
"Товар табачной категории демо 18+","Жевательная резинка","Зубная паста","Средство для посуды","Корм для кошек","Пакет-майка")
private val catalog=buildList {
 var n=1
 counts.entries.forEachIndexed { index,e ->
  repeat(e.value) { i ->
   val name=when(index) {
    13 -> listOf("Жевательная резинка","Батарейки AA","Зажигалка","Салфетки","Сменные кассеты для бритья","Батончик","Конфеты")[i%7]
    3 -> listOf("Бананы","Яблоки","Огурцы","Помидоры","Картофель","Мандарины")[i%6]
    11 -> listOf("Вино демонстрационное 18+","Пиво демонстрационное 18+","Напиток алкогольный демо 18+")[i%3]
    12 -> "Товар табачной категории демо 18+"
    else -> seeds[index] + if(i==0) "" else " " + (i+1)
   }
   add(Item(n++,name,e.key, listOf(39,59,79,99,119,149,179,229,269,319)[(n+i)%10],index==11||index==12))
  }
 }
}

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;setContent{MaterialTheme{App()}}}
}
@Composable private fun App(){
 var boot by remember{mutableStateOf(true)}
 var screen by remember{mutableStateOf("sleep")}
 var cart by remember{mutableStateOf(listOf<Line>())}
 var category by remember{mutableStateOf(counts.keys.first())}
 var search by remember{mutableStateOf("")}
 var loyalty by remember{mutableStateOf("")}
 var staffCode by remember{mutableStateOf("")}
 var role by remember{mutableStateOf("")}
 var cards by remember{mutableStateOf(listOf<String>())}
 var ask by remember{mutableStateOf<Item?>(null)}
 var receipt by remember{mutableStateOf(listOf<Line>())}
 var receiptTotal by remember{mutableIntStateOf(0)}
 var receiptNo by remember{mutableIntStateOf(1001)}
 var note by remember{mutableStateOf("")}
 var maintenance by remember{mutableStateOf(false)}
 LaunchedEffect(Unit){kotlinx.coroutines.delay(1600);boot=false}
 if(boot){Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){Text("МАГНИТ",color=Red,fontSize=44.sp,fontWeight=FontWeight.Black);CircularProgressIndicator(color=Red);Text("Подготавливаем кассу · Проверяем каталог · Готовим рабочее место")};return}
 if(maintenance){Column(Modifier.fillMaxSize().background(Color.DarkGray),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){Text("⚠",color=Color.Yellow,fontSize=90.sp);Text("ЭТА КАССА НЕДОСТУПНА",color=Color.Yellow,fontSize=28.sp);Text("Ожидается приход мастера.",color=Color.White);Button(onClick={maintenance=false;screen="staff"}){Text("Завершить обслуживание")}};return}
 if(screen=="sleep"){Box(Modifier.fillMaxSize().background(Red),contentAlignment=Alignment.Center){Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(20.dp)){Text("МАГНИТ",color=Color.White,fontSize=54.sp,fontWeight=FontWeight.Black);Text("Покупки начинаются здесь",color=Color.White,fontSize=24.sp);Button(onClick={screen="shop"},modifier=Modifier.width(360.dp).height(78.dp),colors=ButtonDefaults.buttonColors(containerColor=Color.White,contentColor=Color.Black)){Text("➜ НАЧАТЬ ПОКУПКИ",fontSize=24.sp)} };TextButton(onClick={screen="login"},Modifier.align(Alignment.BottomEnd)){Text("Меню сотрудника",color=Color.White)}};return}
 if(screen=="login"){AlertDialog(onDismissRequest={screen="sleep"},title={Text("Авторизация сотрудника")},text={OutlinedTextField(staffCode,{staffCode=it},label={Text("Код сотрудника")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number))},confirmButton={TextButton(onClick={role=if(staffCode=="619101")"Продавец-консультант" else "";screen=if(role.isNotEmpty())"staff" else "login";if(role.isEmpty())note="Код не распознан"}){Text("Войти")}},dismissButton={TextButton(onClick={screen="sleep"}){Text("Отмена")}});if(note.isNotEmpty())AlertDialog(onDismissRequest={note=""},confirmButton={TextButton(onClick={note=""}){Text("ОК")}},text={Text(note)});return}
 if(screen=="staff"){Column(Modifier.fillMaxSize().background(Bg).padding(24.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Text("МЕНЮ СОТРУДНИКА",color=Red,fontSize=30.sp,fontWeight=FontWeight.Black);Text("Роль: "+role);Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Button(onClick={val c=buildString{repeat(16){append(Random.nextInt(10))}};cards=cards+c;note="Выдана карта: "+c}){Text("Выдать карту лояльности")};Button(onClick={screen="reconcile"}){Text("Сверка итогов")};Button(onClick={maintenance=true}){Text("Техобслуживание")};Button(onClick={screen="sleep"}){Text("Завершить смену")}};Text("Выдано карт: "+cards.size);LazyColumn{items(cards){Text(it)}}};if(note.isNotEmpty())AlertDialog(onDismissRequest={note=""},confirmButton={TextButton(onClick={note=""}){Text("ОК")}},text={Text(note)});return}
 if(screen=="reconcile"){Column(Modifier.fillMaxSize().padding(28.dp),verticalArrangement=Arrangement.spacedBy(18.dp)){Text("СВЕРКА ИТОГОВ",fontSize=30.sp,color=Red);Text("Демонстрационные показатели");Text("Покупок: 0 · Возвраты: 0 · Выручка: 0,00 ₽ · Средний чек: 0,00 ₽");Text("Сверка завершена");Button(onClick={screen="staff"}){Text("Готово")};Button(onClick={screen="sleep"}){Text("Завершить смену")}};return}
 if(screen=="receipt"){val sub=receipt.sumOf{it.item.price*it.qty};Column(Modifier.fillMaxSize().background(Color(0xFFE5E5E5)).padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally){Text("ПОКУПКА ЗАВЕРШЕНА",color=Red,fontSize=25.sp,fontWeight=FontWeight.Black);Card(Modifier.weight(1f).widthIn(max=550.dp)){Column(Modifier.fillMaxSize().padding(18.dp)){Text("МАГНИТ",Modifier.align(Alignment.CenterHorizontally),fontSize=28.sp,fontWeight=FontWeight.Black);Text("г. Москва, ул. Тверская, 6с1",Modifier.align(Alignment.CenterHorizontally));Text("ЧЕК №"+receiptNo+" · "+SimpleDateFormat("dd.MM.yyyy HH:mm",Locale("ru")).format(Date()));HorizontalDivider();LazyColumn(Modifier.weight(1f)){items(receipt){l->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(l.item.name+" × "+l.qty,Modifier.weight(1f));Text((l.item.price*l.qty).toString()+",00 ₽")}}};HorizontalDivider();Text("ИТОГО: "+receiptTotal+",00 ₽",fontSize=24.sp,fontWeight=FontWeight.Black);Text("СПАСИБО ЗА ПОКУПКУ!",Modifier.align(Alignment.CenterHorizontally));Text("ДЕМОНСТРАЦИОННЫЙ / НЕ ФИСКАЛЬНЫЙ ЧЕК",Modifier.align(Alignment.CenterHorizontally),color=Red,fontSize=11.sp,fontWeight=FontWeight.Bold)}};Button(onClick={cart=emptyList();loyalty="";receiptNo++;screen="sleep"},modifier=Modifier.width(300.dp)){Text("Готово")}};return}
 Row(Modifier.fillMaxSize().background(Bg).padding(12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)){
 Column(Modifier.weight(1.35f).fillMaxHeight()){
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("МАГНИТ · КСО №001",color=Red,fontSize=21.sp,fontWeight=FontWeight.Black);Text("ДЕМО",color=Red)}
 Row {counts.keys.forEach{c->TextButton(onClick={category=c;search=""}){Text(c.take(9),fontSize=10.sp,color=if(c==category)Red else Color.DarkGray)}}}
 OutlinedTextField(search,{search=it},Modifier.fillMaxWidth(),label={Text("Поиск по каталогу")},singleLine=true)
 LazyColumn(Modifier.weight(1f)){items(catalog.filter{(it.cat==category||search.isNotBlank())&&(search.isBlank()||it.name.contains(search,true)||it.cat.contains(search,true))}){p->Row(Modifier.fillMaxWidth().padding(3.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(p.name,fontWeight=FontWeight.SemiBold);Text(p.cat+" · "+p.price+" ₽"+if(p.adult)" · 18+" else "",fontSize=11.sp,color=Color.Gray)};Button(onClick={ask=p},colors=ButtonDefaults.buttonColors(containerColor=Red)){Text("Добавить")}}}}
 Row{OutlinedButton(onClick={screen="login"}){Text("Сотрудник")};OutlinedButton(onClick={screen="sleep"}){Text("Завершить")}}
 }
 Card(Modifier.weight(1f).fillMaxHeight()){Column(Modifier.fillMaxSize().padding(12.dp)){Text("ВАША КОРЗИНА",fontSize=21.sp,fontWeight=FontWeight.Bold);Text("Позиций: "+cart.sumOf{it.qty},color=Color.Gray);LazyColumn(Modifier.weight(1f)){items(cart){l->Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(l.item.name);Text(l.item.price.toString()+" ₽ × "+l.qty,fontSize=11.sp)};TextButton(onClick={cart=cart.mapNotNull{if(it.item.id!=l.item.id)it else if(it.qty>1)it.copy(qty=it.qty-1)else null}}){Text("−")};TextButton(onClick={cart=cart.map{if(it.item.id==l.item.id)it.copy(qty=it.qty+1)else it}}){Text("+")};TextButton(onClick={cart=cart.filterNot{it.item.id==l.item.id}}){Text("×")}}}};OutlinedTextField(loyalty,{loyalty=it.filter(Char::isDigit).take(16)},Modifier.fillMaxWidth(),label={Text("Карта лояльности · 16 цифр")},singleLine=true);val sum=cart.sumOf{it.item.price*it.qty};Text("ИТОГО: "+sum+",00 ₽",fontSize=25.sp,fontWeight=FontWeight.Black);Button(onClick={if(cart.isNotEmpty()){receipt=cart;receiptTotal=sum;screen="confirm"}},Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Red)){Text("Перейти к оплате")};if(screen=="confirm"){Text("ДЕМОНСТРАЦИОННАЯ ОПЛАТА",color=Red);Button(onClick={screen="receipt"},Modifier.fillMaxWidth()){Text("Оплатить · демо")}}}}
 }
 if(ask!=null)AlertDialog(onDismissRequest={ask=null},title={Text("Добавить товар в корзину?")},text={Text(ask!!.name+" · "+ask!!.price+" ₽")},confirmButton={TextButton(onClick={val p=ask!!;cart=if(cart.any{it.item.id==p.id})cart.map{if(it.item.id==p.id)it.copy(qty=it.qty+1)else it}else cart+Line(p);ask=null}){Text("ДА")}},dismissButton={TextButton(onClick={ask=null}){Text("НЕТ")}})
}
