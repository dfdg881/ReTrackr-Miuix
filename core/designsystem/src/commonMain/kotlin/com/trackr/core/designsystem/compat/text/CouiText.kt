package com.trackr.core.designsystem.compat.text

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.trackr.core.designsystem.compat.theme.CouiTheme

/** 语义排版预设（兼容旧 `CouiTextKind` API，字号 / 字重跟随 Miuix 的层级）。 */
enum class CouiTextKind(val size: Float, val weight: Int) {
    ItemTitle(16f, 500),
    ItemSummary(13f, 400),
    TopBar(18f, 500),
    HomeTitle(40f, 700),
    Search(15f, 400),
    ItemValue(14f, 400),
    GroupTitle(12f, 500),
    GroupFooter(12f, 400),
    SheetTitle(18f, 500),
    Button(16f, 500),
}

@Composable
fun rememberCouiTextStyle(kind: CouiTextKind): TextStyle = remember(kind) {
    TextStyle(
        fontSize = kind.size.sp,
        fontWeight = FontWeight(kind.weight),
        lineHeight = (kind.size * 1.25f).sp,
    )
}

@Composable
fun Text(
    modifier: Modifier = Modifier,
    text: String,
    kind: CouiTextKind,
    color: Color = Color.Unspecified,
    onLineCount: (Int) -> Unit = {},
    textAlign: TextAlign? = null,
    maxLines: Int = when (kind) {
        CouiTextKind.SheetTitle -> 1
        CouiTextKind.Button -> 2
        else -> Int.MAX_VALUE
    },
    overflow: TextOverflow = when (kind) {
        CouiTextKind.SheetTitle, CouiTextKind.Button -> TextOverflow.Ellipsis
        else -> TextOverflow.Clip
    },
) {
    val style = rememberCouiTextStyle(kind)
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(
            color = color.takeOrElse { CouiTheme.contentColor },
            textAlign = textAlign ?: when (kind) {
                CouiTextKind.ItemTitle, CouiTextKind.ItemSummary, CouiTextKind.GroupFooter -> TextAlign.Start
                else -> TextAlign.Center
            },
        ),
        onTextLayout = { onLineCount(it.lineCount) },
        maxLines = maxLines,
        overflow = overflow,
    )
}
