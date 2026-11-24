package com.cnc.toolbox.app.docs

data class DocBookItem(
    val id: String,
    val title: String,
    val category: String,
    val controller: String,
    val description: String,
    val totalSections: Int,
    val rawToc: List<DocTocItem> = emptyList()
)

data class DocTocItem(
    val id: String,
    val title: String,
    val level: Int = 1,
    val page: Int? = null
)

data class DocSectionDetail(
    val id: String,
    val title: String,
    val level: Int = 1,
    val page: Int? = null,
    val breadcrumbs: List<String> = emptyList(),
    val content: String = ""
)
