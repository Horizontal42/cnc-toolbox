package com.cnc.toolbox.app.docs

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cnc.toolbox.app.AppSettingsState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocsReaderScreen(
    onNavigateToSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    val backendUrl by AppSettingsState.backendUrl.collectAsState()

    var catalog by remember { mutableStateOf<List<DocBookItem>>(emptyList()) }
    var isLoadingCatalog by remember { mutableStateOf(true) }
    var catalogError by remember { mutableStateOf<String?>(null) }

    // Навигационное состояние внутри ридера
    var selectedBookId by remember { mutableStateOf<String?>(null) }
    var selectedBookDetail by remember { mutableStateOf<DocBookItem?>(null) }
    var isLoadingBook by remember { mutableStateOf(false) }

    var selectedSectionId by remember { mutableStateOf<String?>(null) }
    var selectedSectionDetail by remember { mutableStateOf<DocSectionDetail?>(null) }
    var isLoadingSection by remember { mutableStateOf(false) }

    var selectedCategoryFilter by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }

    // Загрузка каталога книг
    fun loadCatalog() {
        scope.launch {
            isLoadingCatalog = true
            catalogError = null
            DocsRepository.fetchCatalog(backendUrl)
                .onSuccess {
                    catalog = it
                    isLoadingCatalog = false
                }
                .onFailure {
                    catalogError = it.localizedMessage ?: "Ошибка загрузки"
                    isLoadingCatalog = false
                }
        }
    }

    LaunchedEffect(backendUrl) {
        loadCatalog()
    }

    // Загрузка книги с оглавлением
    fun openBook(bookId: String) {
        selectedBookId = bookId
        selectedSectionId = null
        selectedSectionDetail = null
        scope.launch {
            isLoadingBook = true
            DocsRepository.fetchDocWithToc(backendUrl, bookId)
                .onSuccess {
                    selectedBookDetail = it
                    isLoadingBook = false
                }
                .onFailure {
                    isLoadingBook = false
                    Toast.makeText(context, "Не удалось открыть справочник", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // Загрузка главы
    fun openSection(sectionId: String) {
        val bookId = selectedBookId ?: return
        selectedSectionId = sectionId
        scope.launch {
            isLoadingSection = true
            DocsRepository.fetchSectionContent(backendUrl, bookId, sectionId)
                .onSuccess {
                    selectedSectionDetail = it
                    isLoadingSection = false
                }
                .onFailure {
                    isLoadingSection = false
                    Toast.makeText(context, "Не удалось загрузить раздел", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // Обработка кнопки Назад (BackHandler)
    BackHandler(enabled = selectedSectionId != null) {
        selectedSectionId = null
        selectedSectionDetail = null
    }

    BackHandler(enabled = selectedSectionId == null && selectedBookId != null) {
        selectedBookId = null
        selectedBookDetail = null
    }

    val categories = listOf(
        "all" to "Все справочники",
        "fanuc" to "Fanuc",
        "siemens" to "Sinumerik",
        "haas" to "Haas",
        "heidenhain" to "Heidenhain",
        "tooling" to "Инструмент",
        "materials" to "Материалы",
        "metrology" to "Метрология",
        "standards" to "Стандарты"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ==========================================
        // 1. РЕЖИМ ЧТЕНИЯ РАЗДЕЛА (SECTION READER)
        // ==========================================
        if (selectedSectionId != null) {
            val section = selectedSectionDetail
            val book = selectedBookDetail

            Column(modifier = Modifier.fillMaxSize()) {
                // Верхний бар раздела с кнопкой "Назад"
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            selectedSectionId = null
                            selectedSectionDetail = null
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад к оглавлению")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = section?.title ?: "Загрузка раздела...",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1
                            )
                            if (section != null && section.breadcrumbs.isNotEmpty()) {
                                Text(
                                    text = section.breadcrumbs.joinToString(" › "),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                            }
                        }
                        IconButton(onClick = {
                            section?.let {
                                clipboardManager.setText(AnnotatedString(it.content))
                                Toast.makeText(context, "Раздел скопирован в буфер", Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Скопировать", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                if (isLoadingSection) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else if (section != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        // Карточка с заголовком и метаинформацией
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = section.title,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                        Text(
                                            book?.controller ?: "CNC",
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (section.page != null) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Стр. ${section.page}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Текст содержимого с моноширинными вставками для кодов
                        val paragraphs = section.content.split("\n\n")
                        for (paragraph in paragraphs) {
                            val trimmed = paragraph.trim()
                            if (trimmed.isEmpty()) continue

                            if (trimmed.startsWith("```") || trimmed.contains("G71") || trimmed.contains("G76") ||
                                trimmed.contains("CYCLE95") || trimmed.contains("#1 =") || trimmed.contains("N10") ||
                                trimmed.contains("G65 P") || trimmed.contains("CYCL DEF")
                            ) {
                                // Блок программного кода или параметров
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF121212),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        text = trimmed.removePrefix("```").removeSuffix("```").trim(),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 13.sp,
                                        color = Color(0xFF81C784),
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            } else if (trimmed.startsWith("- ") || trimmed.startsWith("* ")) {
                                Text(
                                    text = trimmed,
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.padding(vertical = 3.dp)
                                )
                            } else {
                                Text(
                                    text = trimmed,
                                    fontSize = 15.sp,
                                    lineHeight = 23.sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Кнопки перехода между разделами
                        val toc = book?.rawToc ?: emptyList()
                        val currentIndex = toc.indexOfFirst { it.id == section.id }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (currentIndex > 0) {
                                OutlinedButton(
                                    onClick = { openSection(toc[currentIndex - 1].id) },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Назад", fontSize = 13.sp)
                                }
                            } else {
                                Spacer(modifier = Modifier.width(10.dp))
                            }

                            if (currentIndex >= 0 && currentIndex < toc.size - 1) {
                                Button(
                                    onClick = { openSection(toc[currentIndex + 1].id) },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Далее", fontSize = 13.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }

            return
        }

        // ==========================================
        // 2. РЕЖИМ ОГЛАВЛЕНИЯ КНИГИ (BOOK TOC)
        // ==========================================
        if (selectedBookId != null) {
            val book = selectedBookDetail

            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            selectedBookId = null
                            selectedBookDetail = null
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад к каталогу")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = book?.title ?: "Справочник",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1
                            )
                            Text(
                                text = "Оглавление • ${book?.totalSections ?: 0} глав",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                if (isLoadingBook) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else if (book != null) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Описание книги
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = book.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = book.description,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Главы и разделы",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }

                        items(book.rawToc) { item ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { openSection(item.id) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = item.title,
                                        fontSize = 14.sp,
                                        fontWeight = if (item.level == 1) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            return
        }

        // ==========================================
        // 3. РЕЖИМ КАТАЛОГА СПРАВОЧНИКОВ (BOOK CATALOG)
        // ==========================================

        // Поле поиска и кнопка настроек
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Поиск по документации...", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Поиск") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Очистить")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { loadCatalog() },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Обновить")
            }
        }

        // Горизонтальные чипы категорий
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { (catId, catTitle) ->
                val selected = selectedCategoryFilter == catId
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategoryFilter = catId },
                    label = { Text(catTitle, fontSize = 12.sp) }
                )
            }
        }

        // Информационная плашка стриминга
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.CloudQueue,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Потоковое чтение без расхода памяти устройства",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (isLoadingCatalog) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            val filteredCatalog = remember(catalog, selectedCategoryFilter, searchQuery) {
                catalog.filter { book ->
                    val matchesCategory = if (selectedCategoryFilter == "all") true else {
                        book.category.equals(selectedCategoryFilter, ignoreCase = true) ||
                                book.controller.equals(selectedCategoryFilter, ignoreCase = true)
                    }
                    val matchesSearch = if (searchQuery.isBlank()) true else {
                        book.title.contains(searchQuery, ignoreCase = true) ||
                                book.description.contains(searchQuery, ignoreCase = true) ||
                                book.controller.contains(searchQuery, ignoreCase = true)
                    }
                    matchesCategory && matchesSearch
                }
            }

            if (filteredCatalog.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Справочники не найдены",
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredCatalog) { book ->
                        DocBookCard(
                            book = book,
                            onClick = { openBook(book.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DocBookCard(
    book: DocBookItem,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Badge(
                    containerColor = when (book.controller.lowercase()) {
                        "fanuc" -> Color(0xFFFBC02D)
                        "sinumerik" -> Color(0xFF00B0FF)
                        "haas" -> Color(0xFFFF5252)
                        "heidenhain" -> Color(0xFFFF9100)
                        else -> MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Text(
                        text = book.controller,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.Black
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${book.totalSections} глав",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = book.title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 21.sp
            )

            if (book.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = book.description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp,
                    maxLines = 2
                )
            }
        }
    }
}
