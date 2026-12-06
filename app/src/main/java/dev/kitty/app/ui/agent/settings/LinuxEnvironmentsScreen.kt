package dev.kitty.app.ui.agent.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Add
import com.composables.icons.materialsymbols.outlined.Terminal
import dev.kitty.app.R
import dev.kitty.app.agent.environment.NATIVE_ENVIRONMENT_ID
import dev.kitty.app.features.api.agent.WeAgentService
import dev.kitty.app.ui.content.m3.BaseWidget
import dev.kitty.app.ui.content.m3.RadioButtonWidget
import dev.kitty.app.ui.content.m3.SegmentedColumn
import dev.kitty.app.ui.content.m3.SettingsScaffold

@Composable
fun LinuxEnvironmentsScreen(onBack: () -> Unit, onOpen: (String?) -> Unit) {
    val environments by
        WeAgentService.linuxEnvironmentManager
            .observeEnvironments()
            .collectAsState(initial = emptyList())
    var defaultId by
        androidx.compose.runtime.remember {
            androidx.compose.runtime.mutableStateOf(NATIVE_ENVIRONMENT_ID)
        }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        defaultId =
            dev.kitty.app.agent.data.WeAgentSettings.defaultLinuxEnvironmentId()
                ?: NATIVE_ENVIRONMENT_ID
    }
    SettingsScaffold(
        title = stringResource(R.string.agent_linux_environments_title),
        onBack = onBack,
    ) {
        item {
            SegmentedColumn(title = stringResource(R.string.agent_linux_environments_section)) {
                environments.forEach { environment ->
                    item {
                        RadioButtonWidget(
                            icon = MaterialSymbols.Outlined.Terminal,
                            title = environment.displayName,
                            description = "${environment.type} · ${environment.workingDirectory}",
                            selected = environment.id == defaultId,
                            onClick = { onOpen(environment.id) },
                            onSelect = {
                                defaultId = environment.id
                                WeAgentService.setDefaultLinuxEnvironment(environment.id)
                            },
                        )
                    }
                }
                item {
                    BaseWidget(
                        icon = MaterialSymbols.Outlined.Add,
                        title = stringResource(R.string.agent_linux_environment_add),
                        onClick = { onOpen(null) },
                    )
                }
            }
        }
    }
}
