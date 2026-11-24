package com.cnc.toolbox.app.ai.rag

import kotlin.math.ln

data class RetrievalResult(
    val doc: CncDocChunk,
    val score: Double
)

object CncRagRetriever {
    private const val K1 = 1.2
    private const val B = 0.75
    private const val MIN_SCORE_THRESHOLD = 0.8

    // Предварительно токенизированные документы корпуса
    private val docTokens: Map<String, List<String>> = CncKnowledgeCorpus.CHUNKS.associate { chunk ->
        chunk.id to tokenize("${chunk.title} ${chunk.controller} ${chunk.keywords.joinToString(" ")} ${chunk.content}")
    }

    private val docLengths: Map<String, Int> = docTokens.mapValues { it.value.size }
    private val avgDocLength: Double = if (docLengths.isNotEmpty()) docLengths.values.average() else 1.0

    // Словарь терминов и количество документов, содержащих термин (Document Frequency - DF)
    private val docFrequency: Map<String, Int> by lazy {
        val df = mutableMapOf<String, Int>()
        for (tokens in docTokens.values) {
            val uniqueTokens = tokens.toSet()
            for (token in uniqueTokens) {
                df[token] = (df[token] ?: 0) + 1
            }
        }
        df
    }

    private val numDocs: Int = CncKnowledgeCorpus.CHUNKS.size

    /**
     * Токенизация текста: приведение к нижнему регистру, извлечение слов, цифр и кодов (G76, M29, 414, CYCLE95)
     */
    fun tokenize(text: String): List<String> {
        val regex = Regex("[a-zA-Zа-яА-ЯёЁ0-9_#]+")
        return regex.findAll(text.lowercase())
            .map { it.value }
            .filter { it.length >= 2 }
            .toList()
    }

    /**
     * Поиск наиболее релевантных фрагментов базы знаний по алгоритму BM25
     */
    fun retrieve(query: String, topK: Int = 3): List<RetrievalResult> {
        val queryTokens = tokenize(query)
        if (queryTokens.isEmpty()) return emptyList()

        val results = mutableListOf<RetrievalResult>()

        for (chunk in CncKnowledgeCorpus.CHUNKS) {
            val tokens = docTokens[chunk.id] ?: continue
            val docLen = docLengths[chunk.id] ?: continue

            // Подсчет частоты терминов в документе (TF)
            val termCounts = mutableMapOf<String, Int>()
            for (t in tokens) {
                termCounts[t] = (termCounts[t] ?: 0) + 1
            }

            var bm25Score = 0.0

            for (qToken in queryTokens) {
                val tf = termCounts[qToken] ?: 0
                if (tf > 0) {
                    val df = docFrequency[qToken] ?: 1
                    // Вычисление IDF (Inverse Document Frequency)
                    val idf = ln((numDocs - df + 0.5) / (df + 0.5) + 1.0)
                    // Формула BM25 TF
                    val numerator = tf * (K1 + 1.0)
                    val denominator = tf + K1 * (1.0 - B + B * (docLen / avgDocLength))
                    bm25Score += idf * (numerator / denominator)
                }

                // Дополнительный вес за точное совпадение ключевых слов (напр. код "g76", аларм "414")
                if (chunk.keywords.any { it.equals(qToken, ignoreCase = true) }) {
                    bm25Score += 2.5
                }
            }

            if (bm25Score >= MIN_SCORE_THRESHOLD) {
                results.add(RetrievalResult(chunk, bm25Score))
            }
        }

        return results.sortedByDescending { it.score }.take(topK)
    }

    /**
     * Формирование блока контекста RAG для передачи языковой модели
     */
    fun buildRagContext(query: String, topK: Int = 3): Pair<String?, List<String>> {
        val matches = retrieve(query, topK)
        if (matches.isEmpty()) {
            return null to emptyList()
        }

        val titles = matches.map { it.doc.title }
        val sb = StringBuilder()
        sb.append("=== ПРОВЕРЕННЫЙ ИНЖЕНЕРНЫЙ КОНТЕКСТ ИЗ БАЗЫ ЗНАНИЙ ЧПУ (RAG) ===\n")
        sb.append("Используй приведенные ниже проверенные данные при ответе:\n\n")

        for ((idx, match) in matches.withIndex()) {
            sb.append("--- [ФРАГМЕНТ ${idx + 1}: ${match.doc.title} (${match.doc.controller})] ---\n")
            sb.append(match.doc.content.trim())
            sb.append("\n\n")
        }
        sb.append("=================================================================\n")

        return sb.toString() to titles
    }
}
