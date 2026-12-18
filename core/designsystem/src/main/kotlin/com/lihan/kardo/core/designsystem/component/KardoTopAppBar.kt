package com.lihan.kardo.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lihan.kardo.core.designsystem.R
import com.lihan.kardo.core.designsystem.icon.KardoIcons
import com.lihan.kardo.core.designsystem.theme.KardoTheme

/**
 * Tactile Neo-Pop top app bar wrapping Material 3 [TopAppBar] with optional back navigation
 * and trailing action slot (e.g., [KardoSyncChip]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KardoTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val colors = KardoTheme.colors
    val typography = KardoTheme.typography
    val spacing = KardoTheme.spacing

    TopAppBar(
        title = {
            Text(
                text = title,
                style = typography.appBarTitle,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        modifier = modifier,
        navigationIcon = {
            if (onBackClick != null) {
                KardoIconButton(
                    onClick = onBackClick,
                    icon = KardoIcons.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    modifier = Modifier.padding(start = spacing.xs)
                )
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colors.surfacePage,
            titleContentColor = colors.textPrimary,
            navigationIconContentColor = colors.textPrimary,
            actionIconContentColor = colors.textPrimary
        )
    )
}

@Preview(name = "Root Title Only Light", showBackground = true)
@Composable
private fun KardoTopAppBarRootLightPreview() {
    KardoTheme(darkTheme = false) {
        KardoTopAppBar(
            title = "Kardo",
            actions = {
                KardoSyncChip(
                    label = "同步中",
                    showSyncIcon = true,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }
        )
    }
}

@Preview(name = "Root Title Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoTopAppBarRootDarkPreview() {
    KardoTheme(darkTheme = true) {
        KardoTopAppBar(
            title = "Kardo",
            actions = {
                KardoSyncChip(
                    label = "同步中",
                    showSyncIcon = true,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }
        )
    }
}

@Preview(name = "With Back Button Light", showBackground = true)
@Composable
private fun KardoTopAppBarBackLightPreview() {
    KardoTheme(darkTheme = false) {
        KardoTopAppBar(
            title = "條碼清單",
            onBackClick = {},
            actions = {
                KardoSyncChip(
                    label = "已選 4 張",
                    modifier = Modifier.padding(end = 12.dp)
                )
            }
        )
    }
}

@Preview(name = "Long Title Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun KardoTopAppBarLongTitleDarkPreview() {
    KardoTheme(darkTheme = true) {
        Surface(color = KardoTheme.colors.surfacePage) {
            KardoTopAppBar(
                title = "新增與編輯會員條碼與電子發票載具",
                onBackClick = {}
            )
        }
    }
}
