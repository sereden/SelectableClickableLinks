package io.github.sereden.components

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink

@Composable
fun ScreenContentOld(modifier: Modifier = Modifier) {
    // Add SelectionContainer to have the ability to select text
    SelectionContainer(modifier = modifier) {
        // Create annotatedText with links
        val annotatedText = buildAnnotatedString {
            append("Go to the ")
            withLink(
                LinkAnnotation.Url(
                    url = "https://developer.android.com/",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = Color.Blue,
                            textDecoration = TextDecoration.Underline
                        )
                    )
                )
            ) {
                append("Android Developers ")
            }
            append("website, and check out the ")
            withLink(
                LinkAnnotation.Url(
                    url = "https://developer.android.com/jetpack/compose",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = Color.Blue,
                            textDecoration = TextDecoration.Underline
                        )
                    )
                )
            ) {
                append("Compose guidance")
            }
            append(".")
        }
        // Display text with links
        Text(annotatedText)
    }
}