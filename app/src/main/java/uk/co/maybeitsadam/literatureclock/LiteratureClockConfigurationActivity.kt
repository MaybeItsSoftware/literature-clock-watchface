package uk.co.maybeitsadam.literatureclock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Switch
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.ToggleChip
import androidx.wear.watchface.RenderParameters
import androidx.wear.watchface.editor.EditorSession
import androidx.wear.watchface.style.UserStyleSetting
import androidx.wear.watchface.style.UserStyleSetting.BooleanUserStyleSetting
import androidx.wear.watchface.style.UserStyleSetting.BooleanUserStyleSetting.BooleanOption
import androidx.wear.watchface.style.UserStyleSetting.ListUserStyleSetting
import androidx.wear.watchface.style.UserStyleSetting.ListUserStyleSetting.ListOption
import kotlinx.coroutines.launch

class LiteratureClockConfigurationActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            val session =
                EditorSession.createOnWatchEditorSession(this@LiteratureClockConfigurationActivity)
            setContent { EditorScreen(session) }
        }
    }

    @Composable
    private fun EditorScreen(session: EditorSession) {
        val userStyle by session.userStyle.collectAsState()

        // renderWatchFaceToBitmap reflects the session's live style; userStyle is the
        // recomposition key so the preview re-renders on every change.
        val previewBitmap = remember(userStyle) {
            session.renderWatchFaceToBitmap(
                RenderParameters.DEFAULT_INTERACTIVE,
                session.previewReferenceInstant,
                session.complicationsPreviewData.value
            )
        }

        fun setOption(setting: UserStyleSetting, option: UserStyleSetting.Option) {
            val mutable = session.userStyle.value.toMutableUserStyle()
            mutable[setting] = option
            session.userStyle.value = mutable.toUserStyle()
        }

        MaterialTheme {
            ScalingLazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = rememberScalingLazyListState(),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 24.dp)
            ) {
                item {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = getString(R.string.app_name),
                        modifier = Modifier.size(132.dp).clip(CircleShape)
                    )
                }

                session.userStyleSchema.rootUserStyleSettings.forEach { setting ->
                    when (setting) {
                        is ListUserStyleSetting -> {
                            item { ListHeader { Text(setting.displayName.toString()) } }
                            val currentId = userStyle[setting]?.id?.toString()
                            items(setting.options.filterIsInstance<ListOption>()) { option ->
                                val selected = option.id.toString() == currentId
                                Chip(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { setOption(setting, option) },
                                    colors = if (selected) {
                                        ChipDefaults.primaryChipColors()
                                    } else {
                                        ChipDefaults.secondaryChipColors()
                                    },
                                    label = { Text(themeLabel(option.id.toString())) }
                                )
                            }
                        }

                        is BooleanUserStyleSetting -> {
                            item {
                                val checked = (userStyle[setting] as? BooleanOption)?.value ?: false
                                ToggleChip(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    checked = checked,
                                    onCheckedChange = { setOption(setting, BooleanOption.from(it)) },
                                    label = { Text(setting.displayName.toString()) },
                                    toggleControl = { Switch(checked = checked) }
                                )
                            }
                        }

                        else -> {}
                    }
                }
            }
        }
    }

    private fun themeLabel(optionId: String): String = when (optionId) {
        LiteratureClockWatchFaceService.THEME_LIGHT -> getString(R.string.theme_light)
        LiteratureClockWatchFaceService.THEME_DARK -> getString(R.string.theme_dark)
        LiteratureClockWatchFaceService.THEME_SEPIA -> getString(R.string.theme_sepia)
        LiteratureClockWatchFaceService.THEME_HIGH_CONTRAST -> getString(R.string.theme_high_contrast)
        else -> optionId
    }
}
