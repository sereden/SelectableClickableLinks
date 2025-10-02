package io.github.sereden.components

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler

@Composable
fun ScreenContent(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    SelectionContainer(modifier = modifier) {
        ClickableText(
            text = "Go to the Android Developers website, and check out the Compose guidance.",
            clickableSpans = listOf(
                ClickableSpan(
                    title = "Android Developers",
                    link = "https://developer.android.com/"
                ),
                ClickableSpan(
                    title = "Compose guidance",
                    link = "https://developer.android.com/jetpack/compose"
                )
            ),
            onLinkClicked = { link ->
                uriHandler.openUri(link)
            }
        )
    }
}