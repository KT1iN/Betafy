package com.betafy.betafyapp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val faqEntries = listOf(
    "Как начать пользоваться Betafy?" to "Создайте профиль ридера или писателя во вкладке профиля. Можно создать оба профиля и переключаться между ними в меню.",
    "Как создать профиль ридера?" to "Откройте профиль, выберите создание профиля ридера и заполните предпочтения: жанры, язык, объём и формат сотрудничества.",
    "Как писателю найти бета-ридера?" to "Создайте профиль писателя, добавьте книгу и откройте бета-чтение в её карточке. После этого подходящие ридеры появятся во вкладке мэтчинга.",
    "Нужно ли загружать текст книги?" to "При добавлении книги укажите информацию о произведении; загружать сам текст не требуется.",
    "Как работает мэтчинг?" to "Betafy сопоставляет параметры книги и предпочтения ридера. В карточке показаны общий показатель и отдельные критерии; данные, которых не хватает, отмечаются отдельно.",
    "Что означают ориджинал и фанфик?" to "Ориджинал — самостоятельное произведение. Фанфик использует элементы чужого произведения; использование и публикация могут требовать разрешения правообладателя.",
    "Как найти пользователя или книгу?" to "Во вкладке поиска введите никнейм или название книги и используйте фильтры, чтобы сузить результаты.",
    "Как начать переписку?" to "Откройте профиль пользователя и отправьте запрос на переписку. После принятия запроса откроется чат.",
    "Где посмотреть уведомления?" to "Нажмите колокольчик в верхней части экрана. Там отображаются события, запросы и сообщения.",
    "Как сменить данные аккаунта?" to "Откройте меню профиля и перейдите в раздел настроек безопасности. Там доступны действия с данными аккаунта.",
    "Что делать, если я забыл пароль?" to "На экране входа выберите восстановление пароля и следуйте инструкциям, отправленным на вашу почту."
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
                navigationIcon = { TextButton(onClick = onBack) { Text("‹ Назад") } }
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
