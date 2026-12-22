package com.betafy.betafyapp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.betafy.betafyapp.core.uikit.components.AppBackButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val faqEntries = listOf(
    "Как начать пользоваться Betafy?" to "Откройте вкладку профиля и создайте профиль ридера или писателя. Можно создать оба и переключаться между ними через боковое меню.",
    "Как заполнить профиль бета-ридера?" to "Укажите язык, опыт, максимальный объём, жанры, компетенции и формат сотрудничества. Выберите ориджинал, фанфик или оба варианта. Доступность для новых работ меняется в настройках профиля ридера.",
    "Где писателю добавить книгу?" to "В своём профиле писателя нажмите «Добавить книгу» в разделе произведений. Заполните название, аннотацию, объём в словах, язык, стадию готовности, жанры и тип произведения.",
    "Как рассчитывается время чтения?" to "В книге и настройках ридера укажите объём в словах. Под полем сразу появится оценка, а в карточках и профилях другие пользователи увидят часы чтения. Расчёт: количество слов ÷ 250 ÷ 60. Это приблизительное время обычного чтения: бета-чтение с заметками и обратной связью может занять больше времени.",
    "Нужно ли загружать текст книги?" to "Нет, в карточке хранится информация о произведении. Как передать текст, в каком формате читать и когда дать отзыв, договоритесь с ридером в переписке.",
    "Что означают ориджинал и фанфик?" to "Ориджинал — самостоятельная история. Фанфик использует элементы чужого произведения; публикация или продажа может требовать разрешения правообладателя. Нажмите ⓘ внутри лавандовой плашки, чтобы прочитать пояснение. В форме невыбранные варианты имеют нейтральный фон.",
    "Учитывается ли тип произведения в мэтчинге?" to "Да, тип книги сопоставляется с предпочтениями ридера. Если ридер выбирает оба варианта, ему могут подойти и ориджиналы, и фанфики. Укажите эти данные в профиле и книге.",
    "Как писателю найти бета-ридера?" to "Добавьте книгу и нажмите «Открыть бета-чтение» в её карточке. Затем перейдите в мэтчинг и выберите поиск ридера. Карточка подбора показывает, для какой вашей книги подходит человек.",
    "Как ридеру найти писателя?" to "Создайте профиль бета-ридера и включите доступность для новых работ в его настройках. В мэтчинге выберите поиск писателя. В карточке будут данные книги и показатели совпадения.",
    "Что означают проценты в карточке мэтчинга?" to "Общий процент отражает совместимость книги и ридера. Отдельные цветные показатели объясняют совпадения по жанрам, объёму, обратной связи и условиям. Дополнительные сведения раскрываются под карточкой.",
    "Как искать пользователей и книги?" to "Во вкладке поиска введите @username или название книги. Категории «Люди», «Ридеры», «Авторы» и «Книги» меняют список результатов. В категориях с фильтрами нажмите кнопку справа от строки поиска и уточните параметры.",
    "Как начать переписку?" to "Откройте профиль пользователя, нажмите «Отправить запрос на переписку» и напишите вводное сообщение. Получатель увидит запрос в уведомлениях и сможет принять или отклонить его. После принятия станет доступен чат.",
    "Можно ли отправить запрос повторно?" to "Пока запрос ожидает ответа, дублировать его не нужно. После отклонения или истечения срока ожидания можно отправить новый. При отклонении отправителю приходит уведомление.",
    "Где найти уведомления и ответы на запросы?" to "Нажмите колокольчик в верхней части экрана. Там можно посмотреть новые события, ответить на запрос и перейти к связанной переписке. Уведомления можно отмечать прочитанными и удалять.",
    "Как закрепить чат или отметить его непрочитанным?" to "Во вкладке чатов удерживайте нужную переписку и выберите действие в меню. Счётчик непрочитанных отображается у чата и на вкладке чатов внизу.",
    "Как изменить почту, пароль или никнейм?" to "Откройте профиль → боковое меню → Настройки → Безопасность. Там находятся действия с данными аккаунта. Для чувствительных изменений может потребоваться подтверждение входа или письмо на почту.",
    "Что делать, если я забыл пароль?" to "На экране входа выберите восстановление пароля, укажите почту аккаунта и следуйте инструкции в письме. Если письма нет, проверьте папку «Спам» и правильность адреса.",
    "Как убрать подсказки навсегда и вернуть их?" to "Нажмите «Убрать подсказки» в любом шаге тура. Пошаговые подсказки отключатся для текущего аккаунта на этом устройстве и не вернутся после перезапуска или повторного входа. Для возврата откройте профиль → боковое меню и включите переключатель «Подсказки»: знакомство с интерфейсом начнётся заново. Пояснения по значку ⓘ остаются доступны.",
    "Где посмотреть версию и инструкцию по приложению?" to "Откройте профиль → боковое меню → О приложении, сразу после FAQ. На странице указаны версия Betafy, назначение приложения, основные возможности и порядок первых действий."
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaqScreen(onBack: () -> Unit) {
    var expanded by rememberSaveable { mutableIntStateOf(-1) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("FAQ", fontWeight = FontWeight.Bold) },
                navigationIcon = { AppBackButton(onBack) }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Поможем разобраться", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("Ответы на частые вопросы о профилях, мэтчинге и общении.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            itemsIndexed(faqEntries) { index, (question, answer) ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) {
                                expanded = if (expanded == index) -1 else index
                            }.padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(question, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.width(8.dp))
                            Text(if (expanded == index) "⌃" else "⌄", style = MaterialTheme.typography.titleLarge)
                        }
                        AnimatedVisibility(visible = expanded == index) {
                            Text(answer, modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
