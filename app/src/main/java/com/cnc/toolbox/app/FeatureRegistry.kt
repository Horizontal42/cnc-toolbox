package com.cnc.toolbox.app

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.cnc.toolbox.app.ai.AiAssistantFeature
import com.cnc.toolbox.app.docs.DocsReaderFeature
import com.cnc.toolbox.core.model.CncFeature
import com.cnc.toolbox.feature.cuttingspeeds.ui.CuttingSpeedsFeature
import com.cnc.toolbox.feature.gcode.ui.GCodeFeature
import com.cnc.toolbox.feature.geometry.ui.GeometryFeature
import com.cnc.toolbox.feature.threads.ui.ThreadsFeature
import com.cnc.toolbox.feature.tolerances.ui.TolerancesFeature
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NavFeatureItem(
    val feature: CncFeature,
    val icon: ImageVector,
    val isEnabled: Boolean = true
)

object FeatureRegistry {
    private val allFeatures = listOf(
        NavFeatureItem(TolerancesFeature, Icons.Default.Tune, true),
        NavFeatureItem(CuttingSpeedsFeature, Icons.Default.Speed, true),
        NavFeatureItem(ThreadsFeature, Icons.Default.Build, true),
        NavFeatureItem(GeometryFeature, Icons.Default.Adjust, true),
        NavFeatureItem(GCodeFeature, Icons.Default.Code, true),
        NavFeatureItem(DocsReaderFeature, Icons.AutoMirrored.Filled.MenuBook, true),
        NavFeatureItem(AiAssistantFeature, Icons.Default.SmartToy, false) // В стоке ВЫКЛЮЧЕНО
    )

    private val _featuresState = MutableStateFlow(allFeatures)
    val featuresState = _featuresState.asStateFlow()

    fun toggleFeature(id: String) {
        _featuresState.value = _featuresState.value.map { item ->
            if (item.feature.id == id) {
                val nextState = !item.isEnabled
                if (id == "ai_assistant") {
                    AppSettingsState.setAiAssistantEnabled(nextState)
                }
                item.copy(isEnabled = nextState)
            } else item
        }
    }

    fun setFeatureEnabled(id: String, enabled: Boolean) {
        _featuresState.value = _featuresState.value.map { item ->
            if (item.feature.id == id) item.copy(isEnabled = enabled) else item
        }
    }
}
