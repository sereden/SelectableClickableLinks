package io.github.sereden.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit

private const val LINK_TAG = "link_tag_"

@Composable
fun ClickableText(
    text: String,
    clickableSpans: List<ClickableSpan>,
    onLinkClicked: (String) -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    inlineContent: Map<String, InlineTextContent> = mapOf(),
    style: TextStyle = LocalTextStyle.current,
    linkSpanStyle: SpanStyle = SpanStyle(
        textDecoration = TextDecoration.Underline,
        color = Color.Blue
    )
) {
    // Store the TextLayoutResult once the text is laid out.
    // Needed to map touch positions to character indices for detecting clicks.
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    // Compute the ranges of all clickable spans in the text.
    val clickableSpansRange by rememberClickableSpansRange(text, clickableSpans)

    // Build an AnnotatedString applying the clickable style and a custom annotation
    // to each clickable span.
    val annotatedText = AnnotatedString.Builder(text).apply {
        clickableSpansRange.entries.forEachIndexed { index, spanRange ->
            spanRange.value.forEach { range ->
                // Apply the visual style to the link text
                addStyle(
                    style = linkSpanStyle,
                    start = range.startIndex,
                    end = range.endIndex
                )

                // Add a custom string annotation instead of LinkAnnotation.Url
                // This prevents links from being "too eager" and opening on long-press.
                addStringAnnotation(
                    tag = prepareTag(index),
                    annotation = spanRange.key.title,
                    start = range.startIndex,
                    end = range.endIndex
                )
            }
        }
    }.toAnnotatedString()

    // Render the text
    Text(
        text = annotatedText,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        inlineContent = inlineContent,
        style = style,
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures(
                onTap = { offset ->
                    layoutResult?.let { layout ->
                        // Convert the touch position (pixels) to a character index
                        val position = layout.getOffsetForPosition(offset)

                        // Check if the tapped position matches any clickable annotation
                        clickableSpansRange.keys.filterIndexed { index, _ ->
                            annotatedText.hasStringAnnotations(
                                tag = prepareTag(index),
                                start = position,
                                end = position
                            )
                        }.firstOrNull()?.let {
                            // Call the link click handler manually
                            onLinkClicked(it.link)
                        }
                    }
                }
            )
        },
        onTextLayout = { layout -> layoutResult = layout }
    )
}

@Composable
private fun rememberClickableSpansRange(
    text: String,
    clickableSpans: List<ClickableSpan>
): State<Map<ClickableSpan, List<ModifiedRange>>> {
    return remember(text, clickableSpans) {
        mutableStateOf(
            clickableSpans.associateWith { clickableSpan ->
                text.findAllOccurrences(
                    modifiedText = clickableSpan.title
                ).map { startIndex ->
                    val endIndex = startIndex + clickableSpan.title.length
                    ModifiedRange(startIndex, endIndex)
                }
            }
        )
    }
}

private fun String.findAllOccurrences(
    modifiedText: String,
): List<Int> {
    return Regex(Regex.escape(modifiedText))
        .findAll(this)
        .map { matchText -> matchText.range.first }
        .toList()
}

private fun prepareTag(position: Int): String {
    return LINK_TAG + position
}

@Immutable
data class ModifiedRange(
    val startIndex: Int,
    val endIndex: Int
)

@Immutable
data class ClickableSpan(
    val title: String,
    val link: String
)