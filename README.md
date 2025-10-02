# Clickable and Selectable Text in Jetpack Compose

This project demonstrates how to fix an issue in Jetpack Compose where combining
[`SelectionContainer`](https://developer.android.com/reference/kotlin/androidx/compose/foundation/text/package-summary#SelectionContainer(kotlin.Function1))  
with `AnnotatedString` and `LinkAnnotation.Url` causes **unexpected link clicks** when long-pressing text.

Instead of allowing text selection, long-pressing a link immediately opens the browser.

We provide a **custom `ClickableText` composable** that restores proper text selection while keeping links clickable.

---

## 📌 The Issue

Example code that leads to the bug:

```kotlin
SelectionContainer(modifier = Modifier.padding(16.dp)) {
    val annotatedText = buildAnnotatedString {
        append("Go to the ")
        withLink(LinkAnnotation.Url("https://developer.android.com/")) {
            append("Android Developers ")
        }
        append("website, and check out the ")
        withLink(LinkAnnotation.Url("https://developer.android.com/jetpack/compose")) {
            append("Compose guidance")
        }
        append(".")
    }
    Text(annotatedText)
}
