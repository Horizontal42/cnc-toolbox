package com.cnc.toolbox.app.docs

import com.cnc.toolbox.app.ai.rag.CncKnowledgeCorpus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object DocsRepository {

    suspend fun fetchCatalog(baseUrl: String): Result<List<DocBookItem>> = withContext(Dispatchers.IO) {
        val trimmedUrl = baseUrl.trimEnd('/')
        try {
            val url = URL("$trimmedUrl/api/v1/docs")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12000
                readTimeout = 18000
                setRequestProperty("Accept", "application/json")
            }

            if (connection.responseCode == 200) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                val jsonArray = JSONArray(responseText)
                val list = mutableListOf<DocBookItem>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    list.add(
                        DocBookItem(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            category = obj.optString("category"),
                            controller = obj.optString("controller"),
                            description = obj.optString("description", ""),
                            totalSections = obj.optInt("total_sections", 0)
                        )
                    )
                }
                if (list.isNotEmpty()) {
                    return@withContext Result.success(list)
                }
            }
        } catch (_: Exception) {
            // Ошибка сети или сервер временно недоступен — используем оффлайн базу
        }

        // Автономный оффлайн-каталог из встроенного корпуса
        Result.success(getOfflineCatalog())
    }

    suspend fun fetchDocWithToc(baseUrl: String, docId: String): Result<DocBookItem> = withContext(Dispatchers.IO) {
        val trimmedUrl = baseUrl.trimEnd('/')
        try {
            val url = URL("$trimmedUrl/api/v1/docs/$docId/toc")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12000
                readTimeout = 18000
                setRequestProperty("Accept", "application/json")
            }

            if (connection.responseCode == 200) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                val obj = JSONObject(responseText)
                val tocArray = obj.optJSONArray("toc") ?: JSONArray()
                val tocList = mutableListOf<DocTocItem>()
                for (i in 0 until tocArray.length()) {
                    val tObj = tocArray.getJSONObject(i)
                    tocList.add(
                        DocTocItem(
                            id = tObj.optString("id"),
                            title = tObj.optString("title"),
                            level = tObj.optInt("level", 1),
                            page = if (tObj.has("page") && !tObj.isNull("page")) tObj.optInt("page") else null
                        )
                    )
                }

                // Дополнительно получаем метаданные книги из каталога
                val catalogItem = getOfflineCatalog().find { it.id == docId }
                val title = obj.optString("title", catalogItem?.title ?: docId)
                val category = obj.optString("category", catalogItem?.category ?: "general")
                val controller = obj.optString("controller", catalogItem?.controller ?: "General")
                val description = obj.optString("description", catalogItem?.description ?: "")

                return@withContext Result.success(
                    DocBookItem(
                        id = docId,
                        title = title,
                        category = category,
                        controller = controller,
                        description = description,
                        totalSections = tocList.size,
                        rawToc = tocList
                    )
                )
            }
        } catch (_: Exception) {
            // Оффлайн фоллбэк
        }

        val offline = getOfflineCatalog().find { it.id == docId }
        if (offline != null) {
            Result.success(offline)
        } else {
            Result.failure(NoSuchElementException("Справочник не найден"))
        }
    }

    suspend fun fetchSectionContent(
        baseUrl: String,
        docId: String,
        sectionId: String
    ): Result<DocSectionDetail> = withContext(Dispatchers.IO) {
        val trimmedUrl = baseUrl.trimEnd('/')
        try {
            val url = URL("$trimmedUrl/api/v1/docs/$docId/section/$sectionId")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12000
                readTimeout = 18000
                setRequestProperty("Accept", "application/json")
            }

            if (connection.responseCode == 200) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                val obj = JSONObject(responseText)
                val bcArray = obj.optJSONArray("breadcrumbs") ?: JSONArray()
                val bcList = mutableListOf<String>()
                for (i in 0 until bcArray.length()) {
                    bcList.add(bcArray.getString(i))
                }

                return@withContext Result.success(
                    DocSectionDetail(
                        id = obj.optString("id"),
                        title = obj.optString("title"),
                        level = obj.optInt("level", 1),
                        page = if (obj.has("page") && !obj.isNull("page")) obj.optInt("page") else null,
                        breadcrumbs = bcList,
                        content = obj.optString("content", "")
                    )
                )
            }
        } catch (_: Exception) {
            // Оффлайн фоллбэк
        }

        val offlineSection = getOfflineSection(docId, sectionId)
        if (offlineSection != null) {
            Result.success(offlineSection)
        } else {
            Result.failure(NoSuchElementException("Раздел не найден"))
        }
    }

    private fun getOfflineCatalog(): List<DocBookItem> {
        return listOf(
            DocBookItem(
                id = "doc_fanuc_0i_series_operator_manual",
                title = "Fanuc 0i / 31i: Руководство оператора и наладчика",
                category = "fanuc",
                controller = "Fanuc",
                description = "Токарные циклы G70–G76 (Type I/II), фрезерование G80–G89, M29+G84, макросы Custom Macro B, ошибки 414/401 DGNOS.",
                totalSections = 6,
                rawToc = listOf(
                    DocTocItem("sec_fanuc_g71", "Токарные циклы G71/G70 Type I и Type II", 1),
                    DocTocItem("sec_fanuc_g76", "Многозаходная и однозаходная резьба G76", 1),
                    DocTocItem("sec_fanuc_g84", "Жесткое нарезание резьбы метчиком G84 и M29", 1),
                    DocTocItem("sec_fanuc_macro", "Программирование макросов Custom Macro B", 1),
                    DocTocItem("sec_fanuc_414", "Диагностика сервоаларма 414 (Axis Detect Err)", 1),
                    DocTocItem("sec_fanuc_401", "Сервоаларм 401 (V-Ready Off) и цепи безопасности", 1)
                )
            ),
            DocBookItem(
                id = "doc_sinumerik_840d_828d_programming",
                title = "Siemens Sinumerik 840D / 828D: Руководство по программированию",
                category = "siemens",
                controller = "Sinumerik",
                description = "Циклы CYCLE95 (контурное точение), CYCLE97 (резьба), CYCLE83 (глубокое сверление), смещения TRANS/AROT, ошибка 25201.",
                totalSections = 5,
                rawToc = listOf(
                    DocTocItem("sec_sin_cycle95", "CYCLE95: Черновая и чистовая контурная обработка", 1),
                    DocTocItem("sec_sin_cycle97", "CYCLE97: Нарезание резьбы резцом", 1),
                    DocTocItem("sec_sin_cycle83", "CYCLE83: Глубокое сверление со стружколоманием", 1),
                    DocTocItem("sec_sin_trans", "Смещения и преобразования координат TRANS / AROT", 1),
                    DocTocItem("sec_sin_25201", "Диагностика ошибки 25201 (Axis drive fault)", 1)
                )
            ),
            DocBookItem(
                id = "doc_haas_cnc_operator_guide",
                title = "Haas CNC: Руководство оператора фрезерных и токарных станков",
                category = "haas",
                controller = "Haas",
                description = "Круговые карманы G12/G13, жесткое нарезание резьбы Setting 33, разблокировка и диагностика аварий 102/107.",
                totalSections = 3,
                rawToc = listOf(
                    DocTocItem("sec_haas_g12", "Круговая выборка карманов G12 и G13", 1),
                    DocTocItem("sec_haas_tapping", "Жесткое нарезание резьбы и параметр Setting 33", 1),
                    DocTocItem("sec_haas_alarms", "Устранение аварий 102 (Servos Off) и 107 (Emergency Stop)", 1)
                )
            ),
            DocBookItem(
                id = "doc_heidenhain_tnc_klartext_manual",
                title = "Heidenhain TNC: Диалоговое программирование Klartext",
                category = "heidenhain",
                controller = "Heidenhain",
                description = "Циклы сверления CYCL 200/205, фрезерование карманов CYCL 251, пятиосевой режим TCPM M128.",
                totalSections = 4,
                rawToc = listOf(
                    DocTocItem("sec_heid_cycl200", "Сверлильные циклы: CYCL DEF 200 и CYCL DEF 205", 1),
                    DocTocItem("sec_heid_cycl251", "Прямоугольный карман: CYCL DEF 251", 1),
                    DocTocItem("sec_heid_cycl262", "Резьбофрезерование: CYCL DEF 262", 1),
                    DocTocItem("sec_heid_tcpm", "Пятиосевая кинематика TCPM (M128)", 1)
                )
            ),
            DocBookItem(
                id = "doc_sandvik_coromant_metalworking_guide",
                title = "Режущий инструмент и режимы резания (Sandvik / Walter)",
                category = "tooling",
                controller = "General",
                description = "Выбор стружколомов, геометрия пластин, трохоидальное фрезерование, диагностика вибраций и наклёпа.",
                totalSections = 4,
                rawToc = listOf(
                    DocTocItem("sec_tool_trochoidal", "Трохоидальное фрезерование и динамические режимы", 1),
                    DocTocItem("sec_tool_chatter", "Борьба с вибрациями (дроблением) при точении и фрезеровании", 1),
                    DocTocItem("sec_tool_inserts", "Выбор сплава и геометрии сменных многогранных пластин", 1),
                    DocTocItem("sec_tool_wear", "Диагностика износа инструмента: нарост, термотрещины, лунка", 1)
                )
            ),
            DocBookItem(
                id = "doc_steels_and_alloys_machining_handbook",
                title = "Справочник обрабатываемых материалов, сталей и сплавов",
                category = "materials",
                controller = "General",
                description = "Особенности обработки нержавейки 12Х18Н10Т, титана ВТ6, сталей 45/40Х, сводная таблица твердости.",
                totalSections = 3,
                rawToc = listOf(
                    DocTocItem("sec_mat_stainless", "Обработка аустенитных нержавеющих сталей (12Х18Н10Т / AISI 304)", 1),
                    DocTocItem("sec_mat_titanium", "Особенности резания титановых сплавов (ВТ6 / Ti-6Al-4V)", 1),
                    DocTocItem("sec_mat_hardness", "Сводная таблица твердости (HRC, HB, HV, предел прочности МПа)", 1)
                )
            ),
            DocBookItem(
                id = "doc_renishaw_probing_and_workholding",
                title = "Измерительные системы Renishaw и базирование деталей",
                category = "metrology",
                controller = "General",
                description = "Калибровка и макросы Renishaw OMP40/60 (G65 P9810/P9811/P9812/P9814), выставление баз WCS.",
                totalSections = 2,
                rawToc = listOf(
                    DocTocItem("sec_reni_macros", "Макросы Renishaw: измерение отверстий, бобышек и кромок", 1),
                    DocTocItem("sec_reni_calib", "Калибровка длины и радиуса измерительного щупа", 1)
                )
            ),
            DocBookItem(
                id = "doc_gost_iso_tolerances_and_threads",
                title = "Стандарты ГОСТ и ISO: Допуски, посадки и резьбы",
                category = "standards",
                controller = "General",
                description = "Квалитеты точности ISO 286 / ГОСТ 25346, метрические резьбы, дюймовые трубные резьбы BSP (G).",
                totalSections = 3,
                rawToc = listOf(
                    DocTocItem("sec_std_tolerances", "Система допусков и посадок ГОСТ 25346 / ISO 286", 1),
                    DocTocItem("sec_std_threads", "Отверстия под нарезание метрических резьб (основной и мелкий шаг)", 1),
                    DocTocItem("sec_std_pipe_threads", "Трубная цилиндрическая резьба BSP (G) по ГОСТ 6357-81", 1)
                )
            )
        )
    }

    private fun getOfflineSection(docId: String, sectionId: String): DocSectionDetail? {
        val matchingChunk = CncKnowledgeCorpus.CHUNKS.find { chunk ->
            when (sectionId) {
                "sec_fanuc_g71" -> chunk.id == "cycle_fanuc_g71"
                "sec_fanuc_g76" -> chunk.id == "cycle_fanuc_g76"
                "sec_fanuc_g84" -> chunk.id == "cycle_fanuc_g84"
                "sec_fanuc_macro" -> chunk.id == "fanuc_custom_macro_b"
                "sec_fanuc_414" -> chunk.id == "alarm_fanuc_414"
                "sec_fanuc_401" -> chunk.id == "alarm_fanuc_401"
                "sec_sin_cycle95" -> chunk.id == "cycle_sinumerik_cycle95"
                "sec_sin_cycle97" -> chunk.id == "cycle_sinumerik_cycle97"
                "sec_sin_cycle83" -> chunk.id == "cycle_sinumerik_cycle83"
                "sec_sin_trans" -> chunk.id == "sinumerik_transformations"
                "sec_sin_25201" -> chunk.id == "alarm_sinumerik_25201"
                "sec_haas_g12" -> chunk.id == "cycle_haas_g12_g13"
                "sec_haas_tapping" -> chunk.id == "haas_rigid_tapping"
                "sec_haas_alarms" -> chunk.id == "alarm_haas_102"
                "sec_heid_cycl200" -> chunk.id == "cycle_heidenhain_200"
                "sec_heid_cycl251" -> chunk.id == "cycle_heidenhain_251"
                "sec_heid_cycl262" -> chunk.id == "cycle_heidenhain_262"
                "sec_heid_tcpm" -> chunk.id == "heidenhain_tcpm_m128"
                "sec_tool_trochoidal" -> chunk.id == "machining_trochoidal"
                "sec_tool_chatter" -> chunk.id == "troubleshooting_chatter"
                "sec_mat_stainless" -> chunk.id == "materials_stainless_12x18h10t"
                "sec_mat_hardness" -> chunk.id == "hardness_conversion_table"
                "sec_reni_macros" -> chunk.id == "reni_macros_inspection"
                "sec_reni_calib" -> chunk.id == "reni_tool_probing"
                "sec_std_tolerances" -> chunk.id == "fits_iso_286_explanation"
                "sec_std_threads" -> chunk.id == "threads_tapping_formulas"
                else -> chunk.id.contains(sectionId.replace("sec_", ""))
            }
        } ?: CncKnowledgeCorpus.CHUNKS.find { chunk ->
            if (docId.contains("fanuc")) chunk.controller == "Fanuc"
            else if (docId.contains("haas")) chunk.controller == "Haas"
            else if (docId.contains("sinumerik") || docId.contains("siemens")) chunk.controller == "Sinumerik"
            else if (docId.contains("heidenhain")) chunk.controller == "Heidenhain"
            else if (docId.contains("renishaw")) chunk.id == "reni_tool_probing"
            else false
        }

        if (matchingChunk != null) {
            return DocSectionDetail(
                id = sectionId,
                title = matchingChunk.title,
                level = 1,
                breadcrumbs = listOf(matchingChunk.controller, matchingChunk.title),
                content = matchingChunk.content.trimIndent()
            )
        }

        return DocSectionDetail(
            id = sectionId,
            title = "Справочный раздел ЧПУ",
            level = 1,
            breadcrumbs = listOf("База знаний", "Документация"),
            content = """
### Справочный раздел документации

Раздел временно недоступен в автономном режиме.
Для чтения полного руководства оператора со схемами и G-кодами подключитесь к RAG-серверу (https://cnc.3dvex.ru).
""".trimIndent()
        )
    }
}
