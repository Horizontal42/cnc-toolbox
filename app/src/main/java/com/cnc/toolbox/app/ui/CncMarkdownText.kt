package com.cnc.toolbox.app.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CncMarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    isUser: Boolean = false
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val lines = markdown.lines()
    var inCodeBlock = false
    val codeBlockBuilder = StringBuilder()
    var codeBlockLang = ""

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            val trimmed = line.trim()

            // Проверка открытия/закрытия блока кода ``` или '''
            if (trimmed.startsWith("```") || trimmed.startsWith("'''")) {
                if (inCodeBlock) {
                    // Закрытие блока кода
                    val codeContent = codeBlockBuilder.toString().trimEnd()
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF181A1F),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (codeBlockLang.isNotBlank()) codeBlockLang.uppercase() else "G-CODE / PROGRAM",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF00B4D8)
                                )
                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(codeContent))
                                        Toast.makeText(context, "Код скопирован", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Копировать код",
                                        tint = Color.LightGray,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = codeContent,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = Color(0xFFD4D4D4)
                                )
                            }
                        }
                    }
                    inCodeBlock = false
                    codeBlockBuilder.clear()
                    codeBlockLang = ""
                } else {
                    // Открытие блока кода
                    inCodeBlock = true
                    codeBlockLang = trimmed.removePrefix("```").removePrefix("'''").trim()
                    codeBlockBuilder.clear()
                }
                i++
                continue
            }

            if (inCodeBlock) {
                codeBlockBuilder.append(line).append("\n")
                i++
                continue
            }

            // Разделитель ---
            if (trimmed == "---" || trimmed == "***" || trimmed == "___") {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                i++
                continue
            }

            // Пустая строка
            if (trimmed.isEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                i++
                continue
            }

            // Заголовки #, ##, ###, ####, #####, ######
            val headerMatch = Regex("""^(#{1,6})\s*(.*)""").find(trimmed)
            if (headerMatch != null) {
                val level = headerMatch.groupValues[1].length
                val headerContent = headerMatch.groupValues[2].trim()
                val cleanHeader = cleanMarkdownFormatting(headerContent)

                val fontSize = when (level) {
                    1 -> 16.sp
                    2 -> 15.sp
                    3 -> 14.sp
                    4 -> 13.5.sp
                    else -> 13.sp
                }

                Text(
                    text = cleanHeader,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize,
                    color = if (isUser) textColor else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
                i++
                continue
            }

            // Списки (маркированные - или *)
            if (trimmed.startsWith("- ") || trimmed.startsWith("* ")) {
                val itemText = trimmed.substring(2).trim()
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 1.dp, bottom = 1.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Text(
                        text = buildFormattedAnnotatedString(itemText, textColor),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = textColor
                    )
                }
                i++
                continue
            }

            // Нумерованные списки 1., 2., etc.
            val numMatch = Regex("""^(\d+)\.\s+(.*)""").find(trimmed)
            if (numMatch != null) {
                val num = numMatch.groupValues[1]
                val itemText = numMatch.groupValues[2]
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 1.dp, bottom = 1.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "$num.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Text(
                        text = buildFormattedAnnotatedString(itemText, textColor),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = textColor
                    )
                }
                i++
                continue
            }

            // Обычный абзац текста
            Text(
                text = buildFormattedAnnotatedString(trimmed, textColor),
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = textColor
            )

            i++
        }

        // Если блок кода остался незакрытым
        if (inCodeBlock && codeBlockBuilder.isNotEmpty()) {
            val codeContent = codeBlockBuilder.toString().trimEnd()
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF181A1F),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Text(
                    text = codeContent,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = Color(0xFFD4D4D4),
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

private fun cleanMarkdownFormatting(raw: String): String {
    return raw
        .replace("**", "")
        .replace("__", "")
        .replace("`", "")
        .trim()
}

/**
 * Парсер жирного шрифта (**bold**) и инлайн-кода (`code`) в AnnotatedString
 */
private fun buildFormattedAnnotatedString(raw: String, baseColor: Color): AnnotatedString {
    return buildAnnotatedString {
        var cursor = 0
        val length = raw.length

        while (cursor < length) {
            // Поиск инлайн-кода `...`
            if (raw[cursor] == '`') {
                val nextTick = raw.indexOf('`', cursor + 1)
                if (nextTick != -1) {
                    val codeContent = raw.substring(cursor + 1, nextTick)
                    pushStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF00B4D8),
                            background = Color(0x3300B4D8)
                        )
                    )
                    append(" $codeContent ")
                    pop()
                    cursor = nextTick + 1
                    continue
                }
            }

            // Поиск жирного текста **...** или __...__
            if (cursor + 1 < length && ((raw[cursor] == '*' && raw[cursor + 1] == '*') || (raw[cursor] == '_' && raw[cursor + 1] == '_'))) {
                val marker = raw.substring(cursor, cursor + 2)
                val nextMarker = raw.indexOf(marker, cursor + 2)
                if (nextMarker != -1) {
                    val boldContent = raw.substring(cursor + 2, nextMarker)
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    append(boldContent)
                    pop()
                    cursor = nextMarker + 2
                    continue
                }
            }

            append(raw[cursor])
            cursor++
        }
    }
}
