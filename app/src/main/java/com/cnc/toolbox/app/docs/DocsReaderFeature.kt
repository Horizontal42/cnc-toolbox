package com.cnc.toolbox.app.docs

import com.cnc.toolbox.core.model.CncFeature

object DocsReaderFeature : CncFeature {
    override val id: String = "docs"
    override val title: String = "Справочники и документация"
    override val shortTitle: String = "Мануалы"
    override val description: String = "Потоковое чтение технической документации ЧПУ и справочников"
    override val route: String = "docs"
    override val defaultEnabled: Boolean = true
}
