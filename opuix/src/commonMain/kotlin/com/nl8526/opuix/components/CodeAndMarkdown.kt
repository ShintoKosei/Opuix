package com.nl8526.opuix.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.theme.OpuixFontWeights
import com.nl8526.opuix.theme.OpuixLightSyntaxColors
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixSyntaxColors
import com.nl8526.opuix.theme.OpuixTheme
import kotlinx.coroutines.delay

private val CopyConfirmGreen = Color(0xFF16A34A)
private val LightHeaderMuted = Color(0xFF71717A)
private val LightActionIconInk = Color(0xFF52525B)
private val LightMarkdownRule = Color(0xFFDCDCE0)
private val LightQuoteBar = Color(0xFFBBBBBB)
private val DarkQuoteBar = Color(0xFF5A5955)
private val LightTableDivider = Color(0xFFBBBBBB)
private val DarkTableDivider = Color(0xFF3E3D3A)
private val LightBulletInk = Color(0xFF141413)
private val LightLinkBlue = Color(0xFF1A56DB)
private val DarkLinkBlue = Color(0xFF6DA7EC)
internal const val InlineCodeAnnotationTag = "OPUIX_INLINE_CODE"

internal fun formatCodeLanguageLabel(language: String?): String {
    val raw = language?.trim().orEmpty()
    if (raw.isEmpty()) return "Code"
    return when (raw.lowercase()) {
        "kt", "kotlin" -> "Kotlin"
        "py", "python" -> "Python"
        "js", "javascript", "jsx" -> "JavaScript"
        "ts", "typescript", "tsx" -> "TypeScript"
        "html", "htm" -> "HTML"
        "xml" -> "XML"
        "css", "scss", "less" -> "CSS"
        "sql", "postgres", "postgresql", "sqlite" -> "SQL"
        "sh", "bash", "zsh", "shell" -> "Bash"
        "json", "jsonc" -> "JSON"
        "diff", "patch" -> "Diff"
        "md", "markdown" -> "Markdown"
        "yaml", "yml" -> "YAML"
        "rs", "rust" -> "Rust"
        "go", "golang" -> "Go"
        "java" -> "Java"
        "swift" -> "Swift"
        "c" -> "C"
        "cpp", "c++" -> "C++"
        else -> raw.replaceFirstChar { it.uppercaseChar() }
    }
}

/**
 * Clean editorial code block card (`12.dp` radius, `0.6.dp` border, zero shadow) with a `40.dp`
 * seamless header, one-tap clipboard Copy with emerald checkmark morph, multi-language syntax
 * highlighting, soft wrapping by default, and an optional full-screen line-numbered viewer sheet.
 */
@Composable
fun CodeBlock(
    code: String,
    modifier: Modifier = Modifier,
    language: String? = null,
    wrapLines: Boolean = true,
    expandable: Boolean = true,
    expandSheetWrapLabel: String = "Wrap long lines",
    codeTitleSuffix: String = "code",
    onCopy: ((String) -> Unit)? = null,
) {
    val colors = OpuixTheme.colors
    val syntax = OpuixTheme.syntaxColors
    val typography = OpuixTheme.typography
    val clipboard = LocalClipboardManager.current

    val normalizedCode = remember(code) {
        code.replace("\r\n", "\n").replace("\r", "\n").trimEnd('\n')
    }
    val displayLang = remember(language) { formatCodeLanguageLabel(language) }
    val highlighted = remember(normalizedCode, language, syntax) {
        highlightCode(normalizedCode, language, syntax)
    }

    var cardCopied by remember { mutableStateOf(false) }
    var cardCopyNonce by remember { mutableIntStateOf(0) }
    LaunchedEffect(cardCopyNonce) {
        if (cardCopyNonce > 0) {
            cardCopied = true
            delay(2000L)
            cardCopied = false
        }
    }

    var expandOpen by remember { mutableStateOf(false) }
    var sheetWrapLines by remember(wrapLines) { mutableStateOf(wrapLines) }
    var sheetCopied by remember { mutableStateOf(false) }
    var sheetCopyNonce by remember { mutableIntStateOf(0) }
    var moreMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(sheetCopyNonce) {
        if (sheetCopyNonce > 0) {
            sheetCopied = true
            delay(2000L)
            sheetCopied = false
        }
    }
    LaunchedEffect(expandOpen) {
        if (!expandOpen) {
            moreMenuOpen = false
        }
    }

    val cardShape = RoundedCornerShape(12.dp)
    val headerLabelColor = if (colors.isDark) colors.textTertiary else LightHeaderMuted
    val actionIconTint = if (colors.isDark) colors.textSecondary else LightActionIconInk
    val codeTextStyle = typography.code.copy(
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        color = syntax.plain,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(syntax.container, cardShape)
            .border(0.6.dp, syntax.cardBorder, cardShape),
    ) {
        // Seamless 40.dp header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(horizontal = 15.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = displayLang,
                style = typography.code.copy(
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Normal,
                ),
                color = headerLabelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                CodeActionCopyButton(
                    copied = cardCopied,
                    iconTint = actionIconTint,
                    buttonSize = 34.dp,
                    iconSize = 16.dp,
                    onClick = {
                        clipboard.setText(AnnotatedString(code))
                        cardCopyNonce++
                        onCopy?.invoke(code)
                    },
                )
                if (expandable) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClick = { expandOpen = true },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = OpuixIcons.ArrowsOutSimple,
                            contentDescription = "Expand",
                            size = 16.dp,
                            tint = actionIconTint,
                        )
                    }
                }
            }
        }

        HorizontalDivider(thickness = 0.6.dp, color = syntax.headerDivider)

        // Code body (no inline line numbers)
        SelectionContainer {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (!wrapLines) {
                            Modifier.horizontalScroll(rememberScrollState())
                        } else {
                            Modifier
                        },
                    )
                    .padding(horizontal = 16.dp, vertical = 13.dp),
            ) {
                BasicText(
                    text = highlighted,
                    style = codeTextStyle,
                    softWrap = wrapLines,
                )
            }
        }
    }

    // Expanded full-screen line-numbered code viewer sheet
    if (expandable) {
        val logicalLines = remember(normalizedCode, highlighted) {
            sliceHighlightedLines(normalizedCode, highlighted)
        }
        val gutterWidth = remember(logicalLines.size) {
            val digits = maxOf(2, logicalLines.size.toString().length)
            maxOf(28.dp, (digits * 9 + 10).dp)
        }
        val lineNumberStyle = typography.code.copy(
            fontSize = 13.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.End,
            color = headerLabelColor,
        )

        SuperBottomSheet(
            visible = expandOpen,
            onDismissRequest = { expandOpen = false },
            containerColor = syntax.container,
            showDragHandle = true,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.84f),
            ) {
                // Sheet header row: [ ✕ ]  "$displayLang $codeTitleSuffix"  [ Copy ] [ ⋮ ]
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClick = { expandOpen = false },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = OpuixIcons.Close,
                            contentDescription = "Close",
                            size = 18.dp,
                            tint = colors.textPrimary,
                        )
                    }

                    Text(
                        text = "$displayLang $codeTitleSuffix".trim(),
                        style = typography.bodyLarge.copy(
                            fontSize = 17.sp,
                            fontWeight = OpuixFontWeights.Medium,
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 82.dp),
                    )

                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        CodeActionCopyButton(
                            copied = sheetCopied,
                            iconTint = actionIconTint,
                            buttonSize = 36.dp,
                            iconSize = 17.dp,
                            onClick = {
                                clipboard.setText(AnnotatedString(code))
                                sheetCopyNonce++
                                onCopy?.invoke(code)
                            },
                        )

                        Box {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable(
                                        role = Role.Button,
                                        onClick = { moreMenuOpen = !moreMenuOpen },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = OpuixIcons.MoreVertical,
                                    contentDescription = "More options",
                                    size = 18.dp,
                                    tint = actionIconTint,
                                )
                            }

                            DropdownMenu(
                                expanded = moreMenuOpen,
                                onDismissRequest = { moreMenuOpen = false },
                                options = listOf(
                                    DropdownOption(
                                        label = expandSheetWrapLabel,
                                        selected = sheetWrapLines,
                                    ),
                                ),
                                onOptionSelected = {
                                    sheetWrapLines = !sheetWrapLines
                                },
                                alignment = Alignment.TopEnd,
                                offsetDp = DpOffset(0.dp, 40.dp),
                                transformOrigin = TransformOrigin(1f, 0f),
                                minWidth = 184.dp,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                HorizontalDivider(thickness = 1.dp, color = syntax.headerDivider)

                // Line-numbered scrollable code viewer body
                SelectionContainer {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .then(
                                if (!sheetWrapLines) {
                                    Modifier.horizontalScroll(rememberScrollState())
                                } else {
                                    Modifier
                                },
                            )
                            .padding(top = 12.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        logicalLines.forEachIndexed { index, lineText ->
                            Row(
                                modifier = if (sheetWrapLines) Modifier.fillMaxWidth() else Modifier,
                                verticalAlignment = Alignment.Top,
                            ) {
                                DisableSelection {
                                    BasicText(
                                        text = "${index + 1}",
                                        style = lineNumberStyle,
                                        modifier = Modifier
                                            .width(gutterWidth)
                                            .padding(end = 12.dp),
                                    )
                                }
                                BasicText(
                                    text = if (lineText.isEmpty()) AnnotatedString(" ") else lineText,
                                    style = codeTextStyle,
                                    softWrap = sheetWrapLines,
                                    modifier = if (sheetWrapLines) Modifier.weight(1f) else Modifier,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeActionCopyButton(
    copied: Boolean,
    iconTint: Color,
    buttonSize: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(buttonSize)
            .clip(CircleShape)
            .clickable(
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = copied,
            transitionSpec = {
                (
                    fadeIn(tween(180, easing = OpuixMotion.EaseOut)) +
                        scaleIn(tween(180, easing = OpuixMotion.EaseOut), initialScale = 0.82f)
                    ) togetherWith (
                    fadeOut(tween(140, easing = OpuixMotion.EaseExit)) +
                        scaleOut(tween(140, easing = OpuixMotion.EaseExit), targetScale = 0.82f)
                    )
            },
            label = "CodeCopyMorph",
        ) { isCopied ->
            if (isCopied) {
                AnimatedCheckmark(
                    checked = true,
                    size = iconSize,
                    color = CopyConfirmGreen,
                    strokeWidth = 2.dp,
                    animateOnFirstCompose = true,
                )
            } else {
                Icon(
                    imageVector = OpuixIcons.Copy,
                    contentDescription = "Copy",
                    size = iconSize,
                    tint = iconTint,
                )
            }
        }
    }
}

/**
 * Standalone inline code chip (`5.dp` rounded pill, zero border, steel-blue monospace text).
 */
@Composable
fun InlineCode(
    text: String,
    modifier: Modifier = Modifier,
) {
    val syntax = OpuixTheme.syntaxColors
    val chipShape = RoundedCornerShape(5.dp)
    Box(
        modifier = modifier
            .clip(chipShape)
            .background(syntax.inlineContainer, chipShape)
            .padding(horizontal = 5.dp, vertical = 1.5.dp),
    ) {
        Text(
            text = text,
            style = OpuixTheme.typography.code.copy(
                fontSize = 14.sp,
                lineHeight = 19.sp,
            ),
            color = syntax.inlineText,
        )
    }
}

private fun sliceHighlightedLines(
    source: String,
    highlighted: AnnotatedString,
): List<AnnotatedString> {
    if (source.isEmpty()) return listOf(AnnotatedString(""))
    val lines = mutableListOf<AnnotatedString>()
    var start = 0
    for (i in source.indices) {
        if (source[i] == '\n') {
            lines.add(highlighted.subSequence(start, i))
            start = i + 1
        }
    }
    lines.add(highlighted.subSequence(start, source.length))
    return lines
}

// ---------------------------------------------------------------------------
// Multi-language Syntax Highlighter (upright comments, strict token priority)
// ---------------------------------------------------------------------------

private class CodeSpanPainter(
    private val source: String,
) {
    private val claimed = BooleanArray(source.length)
    private val spans = mutableListOf<Triple<Int, Int, SpanStyle>>()

    fun claim(start: Int, end: Int, style: SpanStyle) {
        val s = start.coerceIn(0, source.length)
        val e = end.coerceIn(s, source.length)
        if (s >= e) return
        for (i in s until e) {
            if (claimed[i]) return
        }
        for (i in s until e) {
            claimed[i] = true
        }
        spans.add(Triple(s, e, style))
    }

    fun isClaimed(index: Int): Boolean =
        index in claimed.indices && claimed[index]

    fun claimAll(regex: Regex, style: SpanStyle, groupIndex: Int = 0) {
        regex.findAll(source).forEach { match ->
            if (groupIndex == 0) {
                claim(match.range.first, match.range.last + 1, style)
            } else {
                val group = match.groups[groupIndex] ?: return@forEach
                val rel = match.value.indexOf(group.value)
                if (rel >= 0) {
                    val start = match.range.first + rel
                    claim(start, start + group.value.length, style)
                }
            }
        }
    }

    fun build(): AnnotatedString = buildAnnotatedString {
        append(source)
        for ((start, end, style) in spans) {
            addStyle(style, start, end)
        }
    }
}

private val CCommentOrStringRegex = Regex(
    """(/\*[\s\S]*?\*/|//[^\n]*)|(\"\"\"[\s\S]*?\"\"\"|\"(?:\\.|[^\"\\\n])*\"|'(?:\\.|[^'\\\n])*')""",
)
private val JsCommentOrStringRegex = Regex(
    """(/\*[\s\S]*?\*/|//[^\n]*)|(`(?:\\.|[^`\\])*`|\"(?:\\.|[^\"\\\n])*\"|'(?:\\.|[^'\\\n])*')""",
)
private val PyCommentOrStringRegex = Regex(
    """(#[^\n]*)|([furbFURB]{0,2}\"\"\"[\s\S]*?\"\"\"|[furbFURB]{0,2}'''[\s\S]*?'''|[furbFURB]{0,2}\"(?:\\.|[^\"\\\n])*\"|[furbFURB]{0,2}'(?:\\.|[^'\\\n])*')""",
)
private val SqlCommentOrStringRegex = Regex(
    """(/\*[\s\S]*?\*/|--[^\n]*)|('(?:''|[^'])*'|\"(?:\"\"|[^\"])*\")""",
)
private val BashCommentOrStringRegex = Regex(
    """(#[^\n]*)|(\"(?:\\.|[^\"\\])*\"|'[^']*')""",
)
private val JsonCommentOrStringRegex = Regex(
    """(/\*[\s\S]*?\*/|//[^\n]*)|(\"(?:\\.|[^\"\\\n])*\")""",
)
private val CssCommentOrStringRegex = Regex(
    """(/\*[\s\S]*?\*/)|(\"(?:\\.|[^\"\\\n])*\"|'(?:\\.|[^'\\\n])*')""",
)

private val KotlinKeywordRegex = Regex(
    """\b(package|import|fun|val|var|class|object|interface|enum|sealed|data|value|inline|noinline|crossinline|reified|suspend|operator|infix|tailrec|external|abstract|open|final|override|private|protected|internal|public|const|lateinit|companion|init|constructor|by|where|when|if|else|for|while|do|try|catch|finally|throw|return|break|continue|in|is|as|this|super|true|false|null|typealias|expect|actual)\b""",
)
private val PythonKeywordRegex = Regex(
    """\b(def|class|return|yield|if|elif|else|for|while|break|continue|pass|import|from|as|with|try|except|finally|raise|assert|lambda|in|not|and|or|is|async|await|global|nonlocal|del|match|case|True|False|None)\b""",
)
private val PythonTypeRegex = Regex(
    """\b(int|float|str|bool|list|dict|set|tuple|bytes|Any|Optional|Union|Sequence|Mapping|Iterable|Callable|Literal|Final|Protocol|TypedDict|Self|[A-Z][A-Za-z0-9_]*)\b""",
)
private val JsKeywordRegex = Regex(
    """\b(async|await|break|case|catch|class|const|continue|debugger|default|delete|do|else|enum|export|extends|false|finally|for|from|function|if|implements|import|in|instanceof|interface|let|new|null|of|package|private|protected|public|readonly|return|static|super|switch|this|throw|true|try|type|typeof|undefined|var|void|while|with|yield|as|satisfies|keyof|infer)\b""",
)
private val JsTypeRegex = Regex(
    """\b(string|number|boolean|unknown|never|any|bigint|symbol|object|Promise|Record|Partial|Required|Readonly|Array|Map|Set|Response|Request|Error|[A-Z][A-Za-z0-9_]*)\b""",
)
private val SqlKeywordRegex = Regex(
    """\b(SELECT|FROM|WHERE|JOIN|LEFT|RIGHT|INNER|OUTER|FULL|ON|GROUP|BY|ORDER|HAVING|LIMIT|OFFSET|INSERT|INTO|VALUES|UPDATE|SET|DELETE|CREATE|TABLE|INDEX|VIEW|DROP|ALTER|ADD|AS|AND|OR|NOT|IN|IS|NULL|TRUE|FALSE|DISTINCT|CASE|WHEN|THEN|ELSE|END|UNION|ALL|ASC|DESC|WITH|RETURNING|PRIMARY|KEY|FOREIGN|REFERENCES|DEFAULT|CHECK|UNIQUE|EXISTS|BETWEEN|LIKE|ILIKE)\b""",
    RegexOption.IGNORE_CASE,
)
private val SqlTypeRegex = Regex(
    """\b(INT|INTEGER|BIGINT|SMALLINT|TEXT|VARCHAR|CHAR|BOOLEAN|BOOL|FLOAT|DOUBLE|DECIMAL|NUMERIC|DATE|TIMESTAMP|TIMESTAMPTZ|JSONB|JSON|UUID|SERIAL)\b""",
    RegexOption.IGNORE_CASE,
)
private val BashKeywordRegex = Regex(
    """\b(if|then|else|elif|fi|for|in|do|done|while|until|case|esac|function|return|local|export|readonly|unset|shift|exit|break|continue|set|trap|source)\b""",
)
private val BashCommandRegex = Regex(
    """\b(echo|printf|cd|ls|grep|sed|awk|find|xargs|gzip|gunzip|tar|curl|mkdir|rm|cp|mv|cat|head|tail|sort|uniq|wc|chmod|chown|git|docker|npm|npx|python|python3|gradle|gradlew)\b""",
)
private val BashVarRegex = Regex("""\$\{[^}]+\}|\$[A-Za-z_][A-Za-z0-9_]*|\$[0-9@*#?$!]""")

private val AnnotationRegex = Regex("""@[A-Za-z_][A-Za-z0-9_.]*""")
private val PascalTypeRegex = Regex("""\b[A-Z][A-Za-z0-9_]*\b""")
private val FunctionCallRegex = Regex("""\b([A-Za-z_$][A-Za-z0-9_$]*)\s*(?=\()""")
private val NumberRegex = Regex("""\b(0x[0-9A-Fa-f_]+|0b[01_]+|\d[\d_]*(?:\.[\d_]+)?(?:[eE][+-]?\d+)?[fFLuUj]?)\b""")
private val JsonNumberOrLiteralRegex = Regex("""-?\b\d+(?:\.\d+)?(?:[eE][+-]?\d+)?\b|\b(true|false|null)\b""")

private val HtmlCommentRegex = Regex("""<!--[\s\S]*?-->""")
private val HtmlDoctypeRegex = Regex("""<!DOCTYPE[^>]*>""", RegexOption.IGNORE_CASE)
private val HtmlTagRegex = Regex("""<(/?)([A-Za-z][A-Za-z0-9:-]*)([^>]*?)(/?)>""")
private val HtmlAttrStringRegex = Regex("""\"[^\"]*\"|'[^']*'""")
private val HtmlAttrNameRegex = Regex("""([A-Za-z_:][A-Za-z0-9_.:-]*)(?=\s*=|\s|$)""")
private val HtmlEntityRegex = Regex("""&[A-Za-z0-9#]+;""")

private val CssAtOrImportantRegex = Regex("""@[A-Za-z-]+|!important\b""")
private val CssHexOrNumberRegex = Regex(
    """#[0-9A-Fa-f]{3,8}\b|-?\b\d+(?:\.\d+)?(?:px|rem|em|vh|vw|vmin|vmax|ch|%|dp|ms|s|deg|rad|turn|fr)?\b""",
)
private val CssSelectorTokenRegex = Regex("""[.#:]?[A-Za-z_][A-Za-z0-9_-]*""")

private val MarkdownHeadingRegex = Regex("""^#{1,6}[ \t]+.*$""", RegexOption.MULTILINE)
private val MarkdownLinkRegex = Regex("""(\[[^\]]+\])(\([^)]+\))""")
private val MarkdownInlineCodeRegex = Regex("""`[^`\n]+`""")
private val MarkdownQuoteMarkerRegex = Regex("""^>\s?""", RegexOption.MULTILINE)
private val MarkdownBoldRegex = Regex("""\*\*[^*\n]+\*\*""")

internal fun highlightCode(
    source: String,
    language: String?,
    syntax: OpuixSyntaxColors,
): AnnotatedString {
    if (source.isEmpty()) return AnnotatedString("")

    val lang = language?.trim()?.lowercase().orEmpty()
    val commentStyle = SpanStyle(color = syntax.comment, fontStyle = FontStyle.Normal)
    val stringStyle = SpanStyle(color = syntax.string)
    val keywordStyle = SpanStyle(color = syntax.keyword, fontWeight = OpuixFontWeights.Medium)
    val typeStyle = SpanStyle(color = syntax.type)
    val functionStyle = SpanStyle(color = syntax.function)
    val numberStyle = SpanStyle(color = syntax.number)
    val tagStyle = SpanStyle(color = syntax.tag)

    return when (lang) {
        "diff", "patch" -> highlightDiff(source, syntax)
        "json", "jsonc" -> highlightJson(source, commentStyle, stringStyle, typeStyle, numberStyle)
        "html", "htm", "xml" -> highlightHtml(source, commentStyle, keywordStyle, typeStyle, stringStyle, numberStyle)
        "css", "scss", "less" -> highlightCss(source, commentStyle, stringStyle, keywordStyle, typeStyle, functionStyle, numberStyle)
        "sql", "postgres", "postgresql", "sqlite" -> highlightSql(source, commentStyle, stringStyle, keywordStyle, typeStyle, functionStyle, numberStyle)
        "bash", "sh", "zsh", "shell" -> highlightBash(source, commentStyle, stringStyle, keywordStyle, typeStyle, functionStyle, numberStyle)
        "py", "python" -> highlightPython(source, commentStyle, stringStyle, tagStyle, keywordStyle, typeStyle, functionStyle, numberStyle)
        "js", "javascript", "jsx", "ts", "typescript", "tsx" -> highlightJsTs(source, commentStyle, stringStyle, tagStyle, keywordStyle, typeStyle, functionStyle, numberStyle)
        "md", "markdown" -> highlightMarkdownCode(source, keywordStyle, stringStyle, typeStyle, numberStyle, commentStyle, syntax.plain)
        else -> highlightKotlinLike(source, commentStyle, stringStyle, tagStyle, keywordStyle, typeStyle, functionStyle, numberStyle)
    }
}

private fun highlightDiff(
    source: String,
    syntax: OpuixSyntaxColors,
): AnnotatedString = buildAnnotatedString {
    append(source)
    var lineStart = 0
    val len = source.length
    while (lineStart <= len) {
        val nextNewline = source.indexOf('\n', lineStart)
        val lineEnd = if (nextNewline == -1) len else nextNewline
        if (lineEnd > lineStart) {
            val line = source.substring(lineStart, lineEnd)
            val style = when {
                line.startsWith("@@") -> SpanStyle(color = syntax.type, fontWeight = OpuixFontWeights.Medium)
                line.startsWith("+") -> SpanStyle(
                    color = syntax.diffAddedText,
                    background = syntax.diffAddedBg,
                )
                line.startsWith("-") -> SpanStyle(
                    color = syntax.diffRemovedText,
                    background = syntax.diffRemovedBg,
                )
                line.startsWith("diff ") || line.startsWith("index ") -> SpanStyle(
                    color = syntax.comment,
                    fontStyle = FontStyle.Normal,
                )
                else -> null
            }
            if (style != null) {
                addStyle(style, lineStart, lineEnd)
            }
        }
        if (nextNewline == -1) break
        lineStart = nextNewline + 1
    }
}

private fun highlightJson(
    source: String,
    commentStyle: SpanStyle,
    stringStyle: SpanStyle,
    typeStyle: SpanStyle,
    numberStyle: SpanStyle,
): AnnotatedString {
    val painter = CodeSpanPainter(source)
    JsonCommentOrStringRegex.findAll(source).forEach { match ->
        val commentGroup = match.groups[1]
        val stringGroup = match.groups[2]
        val matchStart = match.range.first
        val matchEnd = match.range.last + 1
        when {
            commentGroup != null -> painter.claim(matchStart, matchEnd, commentStyle)
            stringGroup != null -> {
                var probe = matchEnd
                while (probe < source.length && (source[probe] == ' ' || source[probe] == '\t')) {
                    probe++
                }
                val isKey = probe < source.length && source[probe] == ':'
                painter.claim(
                    matchStart,
                    matchEnd,
                    if (isKey) typeStyle else stringStyle,
                )
            }
        }
    }
    painter.claimAll(JsonNumberOrLiteralRegex, numberStyle)
    return painter.build()
}

private fun highlightHtml(
    source: String,
    commentStyle: SpanStyle,
    keywordStyle: SpanStyle,
    typeStyle: SpanStyle,
    stringStyle: SpanStyle,
    numberStyle: SpanStyle,
): AnnotatedString {
    val painter = CodeSpanPainter(source)
    painter.claimAll(HtmlCommentRegex, commentStyle)
    painter.claimAll(HtmlDoctypeRegex, keywordStyle)
    HtmlTagRegex.findAll(source).forEach { match ->
        val fullStart = match.range.first
        val fullEnd = match.range.last + 1
        if (painter.isClaimed(fullStart)) return@forEach

        val closeSlashLen = match.groups[1]?.value?.length ?: 0
        val nameGroup = match.groups[2]
        val attrsGroup = match.groups[3]
        val selfCloseGroup = match.groups[4]

        val nameEnd = fullStart + 1 + closeSlashLen + (nameGroup?.value?.length ?: 0)
        if (nameGroup != null) {
            painter.claim(fullStart, nameEnd, keywordStyle)
        }
        if (attrsGroup != null && attrsGroup.value.isNotEmpty()) {
            val attrText = attrsGroup.value
            val baseOffset = nameEnd
            HtmlAttrStringRegex.findAll(attrText).forEach { strMatch ->
                painter.claim(
                    baseOffset + strMatch.range.first,
                    baseOffset + strMatch.range.last + 1,
                    stringStyle,
                )
            }
            HtmlAttrNameRegex.findAll(attrText).forEach { nameMatch ->
                painter.claim(
                    baseOffset + nameMatch.range.first,
                    baseOffset + nameMatch.range.last + 1,
                    typeStyle,
                )
            }
        }
        val selfCloseLen = selfCloseGroup?.value?.length ?: 0
        val closeStart = fullEnd - 1 - selfCloseLen
        painter.claim(closeStart, fullEnd, keywordStyle)
    }
    painter.claimAll(HtmlEntityRegex, numberStyle)
    return painter.build()
}

private fun highlightCss(
    source: String,
    commentStyle: SpanStyle,
    stringStyle: SpanStyle,
    keywordStyle: SpanStyle,
    typeStyle: SpanStyle,
    functionStyle: SpanStyle,
    numberStyle: SpanStyle,
): AnnotatedString {
    val painter = CodeSpanPainter(source)
    CssCommentOrStringRegex.findAll(source).forEach { match ->
        val commentGroup = match.groups[1]
        val stringGroup = match.groups[2]
        if (commentGroup != null) {
            painter.claim(match.range.first, match.range.last + 1, commentStyle)
        } else if (stringGroup != null) {
            painter.claim(match.range.first, match.range.last + 1, stringStyle)
        }
    }
    painter.claimAll(CssAtOrImportantRegex, keywordStyle)

    // Scan brace depth to separate selectors (outside `{}`) from property declarations (inside `{}`)
    var depth = 0
    var segmentStart = 0
    var i = 0
    while (i <= source.length) {
        val ch = if (i < source.length) source[i] else '\u0000'
        val isUnclaimed = i < source.length && !painter.isClaimed(i)
        if (isUnclaimed && ch == '{') {
            if (depth == 0) {
                val selectorSlice = source.substring(segmentStart, i)
                CssSelectorTokenRegex.findAll(selectorSlice).forEach { token ->
                    painter.claim(
                        segmentStart + token.range.first,
                        segmentStart + token.range.last + 1,
                        functionStyle,
                    )
                }
            }
            depth++
            segmentStart = i + 1
        } else if (isUnclaimed && ch == '}') {
            if (depth > 0) {
                highlightCssDeclaration(source, segmentStart, i, painter, typeStyle, functionStyle, numberStyle)
                depth--
            }
            segmentStart = i + 1
        } else if (isUnclaimed && ch == ';' && depth > 0) {
            highlightCssDeclaration(source, segmentStart, i, painter, typeStyle, functionStyle, numberStyle)
            segmentStart = i + 1
        } else if (i == source.length && depth > 0) {
            highlightCssDeclaration(source, segmentStart, i, painter, typeStyle, functionStyle, numberStyle)
        }
        i++
    }
    painter.claimAll(CssHexOrNumberRegex, numberStyle)
    return painter.build()
}

private fun highlightCssDeclaration(
    source: String,
    start: Int,
    end: Int,
    painter: CodeSpanPainter,
    typeStyle: SpanStyle,
    functionStyle: SpanStyle,
    numberStyle: SpanStyle,
) {
    if (start >= end) return
    var colonIdx = -1
    for (idx in start until end) {
        if (!painter.isClaimed(idx) && source[idx] == ':') {
            colonIdx = idx
            break
        }
    }
    if (colonIdx == -1) return

    // Property name before `:`
    var propStart = start
    while (propStart < colonIdx && (source[propStart].isWhitespace() || painter.isClaimed(propStart))) {
        propStart++
    }
    var propEnd = colonIdx
    while (propEnd > propStart && source[propEnd - 1].isWhitespace()) {
        propEnd--
    }
    if (propStart < propEnd) {
        painter.claim(propStart, propEnd, typeStyle)
    }

    // Value after `:`
    val valueStart = colonIdx + 1
    if (valueStart < end) {
        val valueSlice = source.substring(valueStart, end)
        FunctionCallRegex.findAll(valueSlice).forEach { match ->
            val group = match.groups[1] ?: return@forEach
            val fnStart = valueStart + match.range.first
            painter.claim(fnStart, fnStart + group.value.length, functionStyle)
        }
        CssHexOrNumberRegex.findAll(valueSlice).forEach { match ->
            painter.claim(valueStart + match.range.first, valueStart + match.range.last + 1, numberStyle)
        }
    }
}

private fun highlightSql(
    source: String,
    commentStyle: SpanStyle,
    stringStyle: SpanStyle,
    keywordStyle: SpanStyle,
    typeStyle: SpanStyle,
    functionStyle: SpanStyle,
    numberStyle: SpanStyle,
): AnnotatedString {
    val painter = CodeSpanPainter(source)
    SqlCommentOrStringRegex.findAll(source).forEach { match ->
        val commentGroup = match.groups[1]
        val stringGroup = match.groups[2]
        if (commentGroup != null) {
            painter.claim(match.range.first, match.range.last + 1, commentStyle)
        } else if (stringGroup != null) {
            painter.claim(match.range.first, match.range.last + 1, stringStyle)
        }
    }
    painter.claimAll(SqlKeywordRegex, keywordStyle)
    painter.claimAll(FunctionCallRegex, functionStyle, groupIndex = 1)
    painter.claimAll(SqlTypeRegex, typeStyle)
    painter.claimAll(NumberRegex, numberStyle)
    return painter.build()
}

private fun highlightBash(
    source: String,
    commentStyle: SpanStyle,
    stringStyle: SpanStyle,
    keywordStyle: SpanStyle,
    typeStyle: SpanStyle,
    functionStyle: SpanStyle,
    numberStyle: SpanStyle,
): AnnotatedString {
    val painter = CodeSpanPainter(source)
    BashCommentOrStringRegex.findAll(source).forEach { match ->
        val commentGroup = match.groups[1]
        val stringGroup = match.groups[2]
        if (commentGroup != null) {
            painter.claim(match.range.first, match.range.last + 1, commentStyle)
        } else if (stringGroup != null) {
            painter.claim(match.range.first, match.range.last + 1, stringStyle)
        }
    }
    painter.claimAll(BashVarRegex, typeStyle)
    painter.claimAll(BashKeywordRegex, keywordStyle)
    painter.claimAll(BashCommandRegex, functionStyle)
    painter.claimAll(NumberRegex, numberStyle)
    return painter.build()
}

private fun highlightPython(
    source: String,
    commentStyle: SpanStyle,
    stringStyle: SpanStyle,
    tagStyle: SpanStyle,
    keywordStyle: SpanStyle,
    typeStyle: SpanStyle,
    functionStyle: SpanStyle,
    numberStyle: SpanStyle,
): AnnotatedString {
    val painter = CodeSpanPainter(source)
    PyCommentOrStringRegex.findAll(source).forEach { match ->
        val commentGroup = match.groups[1]
        val stringGroup = match.groups[2]
        if (commentGroup != null) {
            painter.claim(match.range.first, match.range.last + 1, commentStyle)
        } else if (stringGroup != null) {
            painter.claim(match.range.first, match.range.last + 1, stringStyle)
        }
    }
    painter.claimAll(AnnotationRegex, tagStyle)
    painter.claimAll(PythonKeywordRegex, keywordStyle)
    painter.claimAll(FunctionCallRegex, functionStyle, groupIndex = 1)
    painter.claimAll(PythonTypeRegex, typeStyle)
    painter.claimAll(NumberRegex, numberStyle)
    return painter.build()
}

private fun highlightJsTs(
    source: String,
    commentStyle: SpanStyle,
    stringStyle: SpanStyle,
    tagStyle: SpanStyle,
    keywordStyle: SpanStyle,
    typeStyle: SpanStyle,
    functionStyle: SpanStyle,
    numberStyle: SpanStyle,
): AnnotatedString {
    val painter = CodeSpanPainter(source)
    JsCommentOrStringRegex.findAll(source).forEach { match ->
        val commentGroup = match.groups[1]
        val stringGroup = match.groups[2]
        if (commentGroup != null) {
            painter.claim(match.range.first, match.range.last + 1, commentStyle)
        } else if (stringGroup != null) {
            painter.claim(match.range.first, match.range.last + 1, stringStyle)
        }
    }
    painter.claimAll(AnnotationRegex, tagStyle)
    painter.claimAll(JsKeywordRegex, keywordStyle)
    painter.claimAll(FunctionCallRegex, functionStyle, groupIndex = 1)
    painter.claimAll(JsTypeRegex, typeStyle)
    painter.claimAll(NumberRegex, numberStyle)
    return painter.build()
}

private fun highlightKotlinLike(
    source: String,
    commentStyle: SpanStyle,
    stringStyle: SpanStyle,
    tagStyle: SpanStyle,
    keywordStyle: SpanStyle,
    typeStyle: SpanStyle,
    functionStyle: SpanStyle,
    numberStyle: SpanStyle,
): AnnotatedString {
    val painter = CodeSpanPainter(source)
    CCommentOrStringRegex.findAll(source).forEach { match ->
        val commentGroup = match.groups[1]
        val stringGroup = match.groups[2]
        if (commentGroup != null) {
            painter.claim(match.range.first, match.range.last + 1, commentStyle)
        } else if (stringGroup != null) {
            painter.claim(match.range.first, match.range.last + 1, stringStyle)
        }
    }
    painter.claimAll(AnnotationRegex, tagStyle)
    painter.claimAll(KotlinKeywordRegex, keywordStyle)
    painter.claimAll(FunctionCallRegex, functionStyle, groupIndex = 1)
    painter.claimAll(PascalTypeRegex, typeStyle)
    painter.claimAll(NumberRegex, numberStyle)
    return painter.build()
}

private fun highlightMarkdownCode(
    source: String,
    keywordStyle: SpanStyle,
    stringStyle: SpanStyle,
    typeStyle: SpanStyle,
    numberStyle: SpanStyle,
    commentStyle: SpanStyle,
    plainColor: Color,
): AnnotatedString {
    val painter = CodeSpanPainter(source)
    painter.claimAll(MarkdownHeadingRegex, keywordStyle)
    MarkdownLinkRegex.findAll(source).forEach { match ->
        val labelGroup = match.groups[1]
        val urlGroup = match.groups[2]
        val labelStart = match.range.first
        val labelEnd = labelStart + (labelGroup?.value?.length ?: 0)
        if (labelGroup != null) {
            painter.claim(labelStart, labelEnd, stringStyle)
        }
        if (urlGroup != null) {
            painter.claim(labelEnd, labelEnd + urlGroup.value.length, typeStyle)
        }
    }
    painter.claimAll(MarkdownInlineCodeRegex, numberStyle)
    painter.claimAll(MarkdownQuoteMarkerRegex, commentStyle)
    painter.claimAll(MarkdownBoldRegex, SpanStyle(color = plainColor, fontWeight = FontWeight.Bold))
    return painter.build()
}

// ---------------------------------------------------------------------------
// Structured Editorial Markdown AST & Renderer (`OpuixMarkdown`)
// ---------------------------------------------------------------------------

internal enum class MarkdownTableAlignment {
    Start,
    Center,
    End,
}

internal sealed interface MarkdownListItem {
    val text: String

    data class Unordered(override val text: String, val level: Int = 0) : MarkdownListItem
    data class Ordered(val number: Int, override val text: String) : MarkdownListItem
    data class Task(val checked: Boolean, override val text: String) : MarkdownListItem
}

internal sealed interface MarkdownBlock {
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
    data class CodeFence(val language: String?, val code: String) : MarkdownBlock
    data class Blockquote(val lines: List<String>) : MarkdownBlock
    data object HorizontalRule : MarkdownBlock
    data class Table(
        val headers: List<String>,
        val alignments: List<MarkdownTableAlignment>,
        val rows: List<List<String>>,
    ) : MarkdownBlock
    data class BulletList(val items: List<MarkdownListItem>) : MarkdownBlock
}

private val MdHeadingRegex = Regex("""^(#{1,6})\s+(.+?)\s*#*$""")
private val MdHrRegex = Regex("""^([-*_])(?:\s*\1){2,}$""")
private val MdTaskItemRegex = Regex("""^\s*[-*•]\s+\[([ xX])\]\s+(.*)$""")
private val MdUnorderedItemRegex = Regex("""^(\s*)[-*•]\s+(.*)$""")
private val MdOrderedItemRegex = Regex("""^\s*(\d+)\.\s+(.*)$""")
private val MdTableDelimCellRegex = Regex("""^:?-{1,}:?$""")

private fun parseTableCells(line: String): List<String> {
    var trimmed = line.trim()
    if (trimmed.startsWith("|")) trimmed = trimmed.substring(1)
    if (trimmed.endsWith("|") && !trimmed.endsWith("\\|")) {
        trimmed = trimmed.substring(0, trimmed.length - 1)
    }
    val cells = mutableListOf<String>()
    val current = StringBuilder()
    var i = 0
    while (i < trimmed.length) {
        val ch = trimmed[i]
        if (ch == '\\' && i + 1 < trimmed.length && trimmed[i + 1] == '|') {
            current.append('|')
            i += 2
        } else if (ch == '|') {
            cells.add(current.toString().trim())
            current.setLength(0)
            i++
        } else {
            current.append(ch)
            i++
        }
    }
    cells.add(current.toString().trim())
    return cells
}

private fun parseTableDelimiterAlignments(line: String): List<MarkdownTableAlignment>? {
    if (!line.contains('|') || !line.contains('-')) return null
    val cells = parseTableCells(line)
    if (cells.isEmpty()) return null
    val alignments = ArrayList<MarkdownTableAlignment>(cells.size)
    for (cell in cells) {
        val clean = cell.trim()
        if (!MdTableDelimCellRegex.matches(clean)) return null
        val align = when {
            clean.startsWith(":") && clean.endsWith(":") -> MarkdownTableAlignment.Center
            clean.endsWith(":") -> MarkdownTableAlignment.End
            else -> MarkdownTableAlignment.Start
        }
        alignments.add(align)
    }
    return alignments
}

private fun parseListLine(rawLine: String): MarkdownListItem? {
    val taskMatch = MdTaskItemRegex.matchEntire(rawLine)
    if (taskMatch != null) {
        val checked = taskMatch.groupValues[1].equals("x", ignoreCase = true)
        return MarkdownListItem.Task(checked = checked, text = taskMatch.groupValues[2].trim())
    }
    val unorderedMatch = MdUnorderedItemRegex.matchEntire(rawLine)
    if (unorderedMatch != null) {
        val indentRaw = unorderedMatch.groupValues[1]
        var indentWidth = 0
        for (ch in indentRaw) {
            indentWidth += if (ch == '\t') 2 else 1
        }
        val level = if (indentWidth >= 2) 1 else 0
        return MarkdownListItem.Unordered(text = unorderedMatch.groupValues[2].trim(), level = level)
    }
    val orderedMatch = MdOrderedItemRegex.matchEntire(rawLine)
    if (orderedMatch != null) {
        val number = orderedMatch.groupValues[1].toIntOrNull() ?: 1
        return MarkdownListItem.Ordered(number = number, text = orderedMatch.groupValues[2].trim())
    }
    return null
}

internal fun parseMarkdownBlocks(markdown: String): List<MarkdownBlock> {
    if (markdown.isBlank()) return emptyList()
    val lines = markdown.replace("\r\n", "\n").replace("\r", "\n").split("\n")
    val blocks = mutableListOf<MarkdownBlock>()
    var i = 0

    while (i < lines.size) {
        val raw = lines[i]
        val trimmed = raw.trim()

        if (trimmed.isEmpty()) {
            i++
            continue
        }

        // 1. Fenced code block ```lang ... ```
        if (trimmed.startsWith("```")) {
            val lang = trimmed.removePrefix("```").trim().ifEmpty { null }
            val codeLines = mutableListOf<String>()
            i++
            while (i < lines.size) {
                if (lines[i].trim().startsWith("```")) {
                    i++
                    break
                }
                codeLines.add(lines[i])
                i++
            }
            blocks.add(MarkdownBlock.CodeFence(language = lang, code = codeLines.joinToString("\n")))
            continue
        }

        // 2. Headings (# / ## / ### ...)
        val headingMatch = MdHeadingRegex.matchEntire(trimmed)
        if (headingMatch != null) {
            blocks.add(
                MarkdownBlock.Heading(
                    level = headingMatch.groupValues[1].length.coerceIn(1, 6),
                    text = headingMatch.groupValues[2].trim(),
                ),
            )
            i++
            continue
        }

        // 3. Horizontal rule (--- / *** / ___)
        if (MdHrRegex.matches(trimmed)) {
            blocks.add(MarkdownBlock.HorizontalRule)
            i++
            continue
        }

        // 4. Blockquote (> ...)
        if (trimmed.startsWith(">")) {
            val quoteLines = mutableListOf<String>()
            while (i < lines.size && lines[i].trim().startsWith(">")) {
                val content = lines[i].trim().removePrefix(">").removePrefix(" ")
                quoteLines.add(content)
                i++
            }
            blocks.add(MarkdownBlock.Blockquote(quoteLines))
            continue
        }

        // 5. GFM Table (header row + delimiter row + body rows)
        if (raw.contains('|') && i + 1 < lines.size) {
            val alignments = parseTableDelimiterAlignments(lines[i + 1])
            if (alignments != null) {
                val headers = parseTableCells(raw)
                val colCount = maxOf(headers.size, alignments.size)
                val normalizedHeaders = List(colCount) { idx -> headers.getOrElse(idx) { "" } }
                val normalizedAlignments = List(colCount) { idx ->
                    alignments.getOrElse(idx) { MarkdownTableAlignment.Start }
                }
                i += 2
                val rows = mutableListOf<List<String>>()
                while (i < lines.size) {
                    val rowLine = lines[i]
                    val rowTrimmed = rowLine.trim()
                    if (rowTrimmed.isEmpty() || !rowLine.contains('|') || rowTrimmed.startsWith("```")) {
                        break
                    }
                    val parsedRow = parseTableCells(rowLine)
                    rows.add(List(colCount) { idx -> parsedRow.getOrElse(idx) { "" } })
                    i++
                }
                blocks.add(
                    MarkdownBlock.Table(
                        headers = normalizedHeaders,
                        alignments = normalizedAlignments,
                        rows = rows,
                    ),
                )
                continue
            }
        }

        // 6. Lists (Task / Unordered / Ordered)
        val firstListItem = parseListLine(raw)
        if (firstListItem != null) {
            val items = mutableListOf(firstListItem)
            i++
            while (i < lines.size) {
                val nextItem = parseListLine(lines[i]) ?: break
                items.add(nextItem)
                i++
            }
            blocks.add(MarkdownBlock.BulletList(items))
            continue
        }

        // 7. Prose paragraph
        val paraLines = mutableListOf(trimmed)
        i++
        while (i < lines.size) {
            val nextRaw = lines[i]
            val nextTrimmed = nextRaw.trim()
            if (
                nextTrimmed.isEmpty() ||
                nextTrimmed.startsWith("```") ||
                MdHeadingRegex.matches(nextTrimmed) ||
                MdHrRegex.matches(nextTrimmed) ||
                nextTrimmed.startsWith(">") ||
                parseListLine(nextRaw) != null ||
                (nextRaw.contains('|') && i + 1 < lines.size && parseTableDelimiterAlignments(lines[i + 1]) != null)
            ) {
                break
            }
            paraLines.add(nextTrimmed)
            i++
        }
        blocks.add(MarkdownBlock.Paragraph(paraLines.joinToString(" ")))
    }

    return blocks
}

internal fun parseInlineMarkdown(
    text: String,
    syntax: OpuixSyntaxColors,
    monoFamily: FontFamily,
    linkColor: Color,
): AnnotatedString = buildAnnotatedString {
    appendInlineMarkdown(
        builder = this,
        text = text,
        syntax = syntax,
        monoFamily = monoFamily,
        linkColor = linkColor,
    )
}

private fun appendInlineMarkdown(
    builder: AnnotatedString.Builder,
    text: String,
    syntax: OpuixSyntaxColors,
    monoFamily: FontFamily,
    linkColor: Color,
) {
    val len = text.length
    var i = 0
    while (i < len) {
        val ch = text[i]

        // Escape sequence (\*, \`, \[, \\, \~)
        if (ch == '\\' && i + 1 < len && text[i + 1] in "\\`*_{}[]()#+-.!~") {
            builder.append(text[i + 1])
            i += 2
            continue
        }

        // Inline code `...`
        if (ch == '`') {
            val close = text.indexOf('`', i + 1)
            if (close > i + 1) {
                val codeContent = text.substring(i + 1, close)
                builder.pushStringAnnotation(tag = InlineCodeAnnotationTag, annotation = "1")
                builder.withStyle(
                    SpanStyle(
                        fontFamily = monoFamily,
                        fontSize = 14.sp,
                        color = syntax.inlineText,
                    ),
                ) {
                    append("\u2009$codeContent\u2009")
                }
                builder.pop()
                i = close + 1
                continue
            }
        }

        // Link [label](url)
        if (ch == '[') {
            val closeBracket = text.indexOf(']', i + 1)
            if (closeBracket > i + 1 && closeBracket + 1 < len && text[closeBracket + 1] == '(') {
                val closeParen = text.indexOf(')', closeBracket + 2)
                if (closeParen > closeBracket + 2) {
                    val label = text.substring(i + 1, closeBracket)
                    val url = text.substring(closeBracket + 2, closeParen).trim()
                    builder.withLink(
                        LinkAnnotation.Url(
                            url = url,
                            styles = TextLinkStyles(
                                style = SpanStyle(
                                    color = linkColor,
                                    textDecoration = TextDecoration.Underline,
                                ),
                            ),
                        ),
                    ) {
                        appendInlineMarkdown(
                            builder = this,
                            text = label,
                            syntax = syntax,
                            monoFamily = monoFamily,
                            linkColor = linkColor,
                        )
                    }
                    i = closeParen + 1
                    continue
                }
            }
        }

        // Bold + Italic ***...***
        if (text.startsWith("***", i)) {
            val close = text.indexOf("***", i + 3)
            if (close > i + 3) {
                builder.withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                    ),
                ) {
                    appendInlineMarkdown(
                        builder = this,
                        text = text.substring(i + 3, close),
                        syntax = syntax,
                        monoFamily = monoFamily,
                        linkColor = linkColor,
                    )
                }
                i = close + 3
                continue
            }
        }

        // Bold **...**
        if (text.startsWith("**", i)) {
            val close = text.indexOf("**", i + 2)
            if (close > i + 2) {
                builder.withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    appendInlineMarkdown(
                        builder = this,
                        text = text.substring(i + 2, close),
                        syntax = syntax,
                        monoFamily = monoFamily,
                        linkColor = linkColor,
                    )
                }
                i = close + 2
                continue
            }
        }

        // Strikethrough ~~...~~
        if (text.startsWith("~~", i)) {
            val close = text.indexOf("~~", i + 2)
            if (close > i + 2) {
                builder.withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                    appendInlineMarkdown(
                        builder = this,
                        text = text.substring(i + 2, close),
                        syntax = syntax,
                        monoFamily = monoFamily,
                        linkColor = linkColor,
                    )
                }
                i = close + 2
                continue
            }
        }

        // Italic *...*
        if (ch == '*' && i + 1 < len && !text[i + 1].isWhitespace()) {
            val close = text.indexOf('*', i + 1)
            if (close > i + 1 && !text[close - 1].isWhitespace()) {
                builder.withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    appendInlineMarkdown(
                        builder = this,
                        text = text.substring(i + 1, close),
                        syntax = syntax,
                        monoFamily = monoFamily,
                        linkColor = linkColor,
                    )
                }
                i = close + 1
                continue
            }
        }

        // Underscore italic _..._ (word-bounded so snake_case stays upright)
        if (
            ch == '_' &&
            (i == 0 || !text[i - 1].isLetterOrDigit()) &&
            i + 1 < len &&
            !text[i + 1].isWhitespace()
        ) {
            val close = text.indexOf('_', i + 1)
            if (
                close > i + 1 &&
                !text[close - 1].isWhitespace() &&
                (close + 1 >= len || !text[close + 1].isLetterOrDigit())
            ) {
                builder.withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    appendInlineMarkdown(
                        builder = this,
                        text = text.substring(i + 1, close),
                        syntax = syntax,
                        monoFamily = monoFamily,
                        linkColor = linkColor,
                    )
                }
                i = close + 1
                continue
            }
        }

        builder.append(ch)
        i++
    }
}

@Composable
internal fun MarkdownRichText(
    text: AnnotatedString,
    style: TextStyle,
    inlineCodeBg: Color,
    modifier: Modifier = Modifier,
) {
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val inlineCodeRanges = remember(text) {
        text.getStringAnnotations(tag = InlineCodeAnnotationTag, start = 0, end = text.length)
    }
    BasicText(
        text = text,
        style = style,
        onTextLayout = { layoutResult = it },
        modifier = if (inlineCodeRanges.isEmpty()) {
            modifier
        } else {
            modifier.drawBehind {
                val result = layoutResult ?: return@drawBehind
                if (result.layoutInput.text != text) return@drawBehind
                val textLen = text.length
                if (textLen == 0) return@drawBehind
                val radiusPx = 5.5.dp.toPx()
                val vPadPx = 1.dp.toPx()
                for (range in inlineCodeRanges) {
                    if (range.start >= range.end || range.start >= textLen) continue
                    val start = range.start.coerceIn(0, textLen - 1)
                    val endInclusive = (range.end - 1).coerceIn(start, textLen - 1)
                    val startLine = result.getLineForOffset(start)
                    val endLine = result.getLineForOffset(endInclusive)
                    for (line in startLine..endLine) {
                        val lineStart = result.getLineStart(line)
                        val lineEnd = result.getLineEnd(line, visibleEnd = true)
                        if (lineEnd <= lineStart) continue
                        val segStart = if (line == startLine) start else lineStart
                        val segEnd = if (line == endLine) endInclusive else (lineEnd - 1)
                        if (segStart > segEnd || segStart >= textLen) continue
                        val startBox = result.getBoundingBox(segStart.coerceIn(0, textLen - 1))
                        val endBox = result.getBoundingBox(segEnd.coerceIn(0, textLen - 1))
                        val rawLeft = when {
                            startLine == endLine -> minOf(startBox.left, endBox.left)
                            line == startLine -> startBox.left
                            else -> result.getLineLeft(line)
                        }
                        val rawRight = when {
                            startLine == endLine -> maxOf(startBox.right, endBox.right)
                            line == endLine -> endBox.right
                            else -> result.getLineRight(line)
                        }
                        val left = rawLeft.coerceIn(0f, size.width)
                        val right = rawRight.coerceIn(left, size.width)
                        val lineTop = minOf(startBox.top, endBox.top)
                        val lineBottom = maxOf(startBox.bottom, endBox.bottom)
                        val top = (lineTop + vPadPx).coerceIn(0f, size.height)
                        val bottom = (lineBottom - vPadPx).coerceIn(top, size.height)
                        if (right - left > 1f && bottom - top > 1f) {
                            drawRoundRect(
                                color = inlineCodeBg,
                                topLeft = Offset(left, top),
                                size = Size(right - left, bottom - top),
                                cornerRadius = CornerRadius(radiusPx, radiusPx),
                            )
                        }
                    }
                }
            }
        },
    )
}

private fun countPlainOccurrences(text: String, needle: String): Int {
    if (needle.isEmpty() || text.isEmpty()) return 0
    var count = 0
    var cursor = 0
    while (cursor < text.length) {
        val found = text.indexOf(needle, startIndex = cursor, ignoreCase = true)
        if (found < 0) break
        count++
        cursor = found + needle.length
    }
    return count
}

private fun highlightAnnotatedMatches(
    source: AnnotatedString,
    needle: String,
    counter: IntArray,
    activeIndex: Int,
    passiveStyle: SpanStyle,
    activeStyle: SpanStyle,
): AnnotatedString {
    if (needle.isEmpty() || source.text.isEmpty()) return source
    val plain = source.text
    var cursor = 0
    var firstFound = plain.indexOf(needle, startIndex = 0, ignoreCase = true)
    if (firstFound < 0) return source
    return buildAnnotatedString {
        append(source)
        cursor = firstFound
        while (cursor < plain.length) {
            val found = plain.indexOf(needle, startIndex = cursor, ignoreCase = true)
            if (found < 0) break
            val occ = counter[0]++
            addStyle(
                style = if (occ == activeIndex) activeStyle else passiveStyle,
                start = found,
                end = found + needle.length,
            )
            cursor = found + needle.length
        }
    }
}

/**
 * Counts case-insensitive non-overlapping occurrences of [query] across all prose, heading,
 * blockquote, table, and list blocks rendered by [OpuixMarkdown], in identical visual order.
 */
fun countMarkdownFindOccurrences(markdown: String, query: String): Int {
    val needle = query.trim()
    if (needle.isEmpty() || markdown.isEmpty()) return 0
    val blocks = parseMarkdownBlocks(markdown)
    var total = 0
    fun countInline(raw: String) {
        val plain = parseInlineMarkdown(
            text = raw,
            syntax = OpuixLightSyntaxColors,
            monoFamily = FontFamily.Monospace,
            linkColor = LightLinkBlue,
        ).text
        total += countPlainOccurrences(plain, needle)
    }
    blocks.forEach { block ->
        when (block) {
            is MarkdownBlock.Heading -> countInline(block.text)
            is MarkdownBlock.Paragraph -> countInline(block.text)
            is MarkdownBlock.Blockquote -> block.lines.forEach { countInline(it) }
            is MarkdownBlock.Table -> {
                val cols = maxOf(block.headers.size, block.rows.maxOfOrNull { it.size } ?: 0).coerceAtLeast(1)
                for (c in 0 until cols) countInline(block.headers.getOrElse(c) { "" })
                block.rows.forEach { row ->
                    for (c in 0 until cols) countInline(row.getOrElse(c) { "" })
                }
            }
            is MarkdownBlock.BulletList -> block.items.forEach { item ->
                when (item) {
                    is MarkdownListItem.Unordered -> countInline(item.text)
                    is MarkdownListItem.Ordered -> countInline(item.text)
                    is MarkdownListItem.Task -> countInline(item.text)
                }
            }
            is MarkdownBlock.CodeFence, MarkdownBlock.HorizontalRule -> Unit
        }
    }
    return total
}

/**
 * Editorial Markdown renderer supporting bold serif headings, fenced [CodeBlock]s, upright
 * rounded-bar blockquotes, minimalist borderless tables with column alignment, nested unordered /
 * ordered / monochrome GFM task lists, horizontal rules, and rich inline spans.
 */
@Composable
fun OpuixMarkdown(
    markdown: String,
    modifier: Modifier = Modifier,
    useSerif: Boolean = true,
    expandSheetWrapLabel: String = "Wrap long lines",
    codeTitleSuffix: String = "code",
    highlightQuery: String = "",
    activeHighlightIndex: Int = -1,
) {
    val colors = OpuixTheme.colors
    val syntax = OpuixTheme.syntaxColors
    val typography = OpuixTheme.typography

    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }
    val needle = highlightQuery.trim()
    val passiveHighlight = SpanStyle(
        background = if (colors.isDark) Color(0xFF5C4813) else Color(0xFFFCE8A6),
    )
    val activeHighlight = SpanStyle(
        background = if (colors.isDark) Color(0xFFB8741A) else Color(0xFFF5B942),
        color = if (colors.isDark) Color(0xFFFFFBF2) else Color(0xFF141413),
    )
    val matchCounter = intArrayOf(0)
    val serifFamily = typography.serifBody.fontFamily ?: FontFamily.Serif
    val monoFamily = typography.code.fontFamily ?: FontFamily.Monospace
    val proseStyle = if (useSerif) {
        typography.serifBody.copy(color = colors.textPrimary)
    } else {
        typography.bodyLarge.copy(
            fontSize = 16.sp,
            lineHeight = 25.sp,
            color = colors.textPrimary,
        )
    }
    val linkColor = if (colors.isDark) DarkLinkBlue else LightLinkBlue
    val bulletInk = if (colors.isDark) colors.textPrimary else LightBulletInk
    val ruleColor = if (colors.isDark) colors.divider else LightMarkdownRule
    val quoteBarColor = if (colors.isDark) DarkQuoteBar else LightQuoteBar
    val tableDividerColor = if (colors.isDark) DarkTableDivider else LightTableDivider

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        blocks.forEachIndexed { blockIndex, block ->
            when (block) {
                is MarkdownBlock.Heading -> {
                    val headingSize = when (block.level) {
                        1 -> 22.sp
                        2 -> 20.sp
                        else -> 18.5.sp
                    }
                    val headingLineHeight = when (block.level) {
                        1 -> 29.sp
                        2 -> 27.sp
                        else -> 25.sp
                    }
                    val baseHeading = remember(block.text, syntax, monoFamily, linkColor) {
                        parseInlineMarkdown(block.text, syntax, monoFamily, linkColor)
                    }
                    val headingAnnotated = highlightAnnotatedMatches(
                        baseHeading,
                        needle,
                        matchCounter,
                        activeHighlightIndex,
                        passiveHighlight,
                        activeHighlight,
                    )
                    MarkdownRichText(
                        text = headingAnnotated,
                        style = typography.serifBody.copy(
                            fontFamily = serifFamily,
                            fontSize = headingSize,
                            lineHeight = headingLineHeight,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                        ),
                        inlineCodeBg = syntax.inlineContainer,
                        modifier = Modifier.padding(
                            top = if (blockIndex == 0) 0.dp else 10.dp,
                            bottom = 0.dp,
                        ),
                    )
                }

                is MarkdownBlock.Paragraph -> {
                    val basePara = remember(block.text, syntax, monoFamily, linkColor) {
                        parseInlineMarkdown(block.text, syntax, monoFamily, linkColor)
                    }
                    val paraAnnotated = highlightAnnotatedMatches(
                        basePara,
                        needle,
                        matchCounter,
                        activeHighlightIndex,
                        passiveHighlight,
                        activeHighlight,
                    )
                    MarkdownRichText(
                        text = paraAnnotated,
                        style = proseStyle,
                        inlineCodeBg = syntax.inlineContainer,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                is MarkdownBlock.CodeFence -> {
                    CodeBlock(
                        code = block.code,
                        language = block.language,
                        wrapLines = true,
                        expandable = true,
                        expandSheetWrapLabel = expandSheetWrapLabel,
                        codeTitleSuffix = codeTitleSuffix,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }

                is MarkdownBlock.HorizontalRule -> {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 6.dp),
                        thickness = 1.dp,
                        color = ruleColor,
                    )
                }

                is MarkdownBlock.Blockquote -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, top = 4.dp, bottom = 4.dp)
                            .height(IntrinsicSize.Min),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .background(quoteBarColor),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 3.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            block.lines.forEach { quoteLine ->
                                val baseQuote = remember(quoteLine, syntax, monoFamily, linkColor) {
                                    parseInlineMarkdown(quoteLine, syntax, monoFamily, linkColor)
                                }
                                val quoteAnnotated = highlightAnnotatedMatches(
                                    baseQuote,
                                    needle,
                                    matchCounter,
                                    activeHighlightIndex,
                                    passiveHighlight,
                                    activeHighlight,
                                )
                                MarkdownRichText(
                                    text = quoteAnnotated,
                                    style = proseStyle,
                                    inlineCodeBg = syntax.inlineContainer,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }

                is MarkdownBlock.Table -> {
                    MarkdownEditorialTable(
                        table = block,
                        serifFamily = serifFamily,
                        monoFamily = monoFamily,
                        syntax = syntax,
                        textColor = colors.textPrimary,
                        dividerColor = tableDividerColor,
                        linkColor = linkColor,
                        needle = needle,
                        matchCounter = matchCounter,
                        activeHighlightIndex = activeHighlightIndex,
                        passiveHighlight = passiveHighlight,
                        activeHighlight = activeHighlight,
                    )
                }

                is MarkdownBlock.BulletList -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        block.items.forEach { item ->
                            when (item) {
                                is MarkdownListItem.Unordered -> {
                                    val nested = item.level >= 1
                                    val baseItem = remember(item.text, syntax, monoFamily, linkColor) {
                                        parseInlineMarkdown(item.text, syntax, monoFamily, linkColor)
                                    }
                                    val itemAnnotated = highlightAnnotatedMatches(
                                        baseItem,
                                        needle,
                                        matchCounter,
                                        activeHighlightIndex,
                                        passiveHighlight,
                                        activeHighlight,
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = if (nested) 22.dp else 0.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(22.dp)
                                                .padding(top = 10.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Canvas(modifier = Modifier.size(5.5.dp)) {
                                                val radius = size.minDimension * 0.5f
                                                if (nested) {
                                                    val strokePx = 1.2.dp.toPx()
                                                    drawCircle(
                                                        color = bulletInk,
                                                        radius = (radius - strokePx * 0.5f).coerceAtLeast(0.5f),
                                                        style = Stroke(width = strokePx),
                                                    )
                                                } else {
                                                    drawCircle(
                                                        color = bulletInk,
                                                        radius = radius,
                                                    )
                                                }
                                            }
                                        }
                                        MarkdownRichText(
                                            text = itemAnnotated,
                                            style = proseStyle,
                                            inlineCodeBg = syntax.inlineContainer,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }

                                is MarkdownListItem.Ordered -> {
                                    val baseItem = remember(item.text, syntax, monoFamily, linkColor) {
                                        parseInlineMarkdown(item.text, syntax, monoFamily, linkColor)
                                    }
                                    val itemAnnotated = highlightAnnotatedMatches(
                                        baseItem,
                                        needle,
                                        matchCounter,
                                        activeHighlightIndex,
                                        passiveHighlight,
                                        activeHighlight,
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        BasicText(
                                            text = "${item.number}.",
                                            style = proseStyle.copy(
                                                fontFamily = serifFamily,
                                                color = colors.textPrimary,
                                            ),
                                            modifier = Modifier
                                                .widthIn(min = 22.dp)
                                                .padding(end = 6.dp),
                                        )
                                        MarkdownRichText(
                                            text = itemAnnotated,
                                            style = proseStyle,
                                            inlineCodeBg = syntax.inlineContainer,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }

                                is MarkdownListItem.Task -> {
                                    val baseItem = remember(item.text, syntax, monoFamily, linkColor) {
                                        parseInlineMarkdown(item.text, syntax, monoFamily, linkColor)
                                    }
                                    val itemAnnotated = highlightAnnotatedMatches(
                                        baseItem,
                                        needle,
                                        matchCounter,
                                        activeHighlightIndex,
                                        passiveHighlight,
                                        activeHighlight,
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 5.5.dp, end = 10.dp)
                                                .size(15.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Canvas(modifier = Modifier.size(15.dp)) {
                                                val strokePx = 1.3.dp.toPx()
                                                val inset = strokePx * 0.5f
                                                val boxSize = (size.minDimension - strokePx).coerceAtLeast(1f)
                                                val corner = 3.2.dp.toPx()
                                                drawRoundRect(
                                                    color = bulletInk,
                                                    topLeft = Offset(inset, inset),
                                                    size = Size(boxSize, boxSize),
                                                    cornerRadius = CornerRadius(corner, corner),
                                                    style = Stroke(width = strokePx),
                                                )
                                                if (item.checked) {
                                                    val checkPath = Path().apply {
                                                        moveTo(size.width * 0.25f, size.height * 0.52f)
                                                        lineTo(size.width * 0.44f, size.height * 0.71f)
                                                        lineTo(size.width * 0.76f, size.height * 0.31f)
                                                    }
                                                    drawPath(
                                                        path = checkPath,
                                                        color = bulletInk,
                                                        style = Stroke(
                                                            width = 1.55.dp.toPx(),
                                                            cap = StrokeCap.Round,
                                                            join = StrokeJoin.Round,
                                                        ),
                                                    )
                                                }
                                            }
                                        }
                                        MarkdownRichText(
                                            text = itemAnnotated,
                                            style = proseStyle,
                                            inlineCodeBg = syntax.inlineContainer,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarkdownEditorialTable(
    table: MarkdownBlock.Table,
    serifFamily: FontFamily,
    monoFamily: FontFamily,
    syntax: OpuixSyntaxColors,
    textColor: Color,
    dividerColor: Color,
    linkColor: Color,
    needle: String = "",
    matchCounter: IntArray = intArrayOf(0),
    activeHighlightIndex: Int = -1,
    passiveHighlight: SpanStyle = SpanStyle(),
    activeHighlight: SpanStyle = SpanStyle(),
) {
    val headerBaseStyle = OpuixTheme.typography.serifBody.copy(
        fontFamily = serifFamily,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Bold,
        color = textColor,
    )
    val cellBaseStyle = OpuixTheme.typography.serifBody.copy(
        fontFamily = serifFamily,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = OpuixFontWeights.EditorialBody,
        color = textColor,
    )
    val columnCount = maxOf(
        table.headers.size,
        table.rows.maxOfOrNull { it.size } ?: 0,
    ).coerceAtLeast(1)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        val needsHorizontalScroll = columnCount >= 4 && maxWidth < (columnCount * 108).dp
        val colGap = 12.dp
        val minColWidth = 104.dp
        val tableContentWidth = if (needsHorizontalScroll) {
            maxOf(maxWidth, (minColWidth * columnCount) + (colGap * (columnCount - 1)))
        } else {
            maxWidth
        }

        Box(
            modifier = if (needsHorizontalScroll) {
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            },
        ) {
            Column(
                modifier = if (needsHorizontalScroll) {
                    Modifier.width(tableContentWidth)
                } else {
                    Modifier.fillMaxWidth()
                },
            ) {
                // Header row (zero background fill, zero outer border, zero vertical lines)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(colGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (colIndex in 0 until columnCount) {
                        val headerText = table.headers.getOrElse(colIndex) { "" }
                        val textAlign = when (table.alignments.getOrElse(colIndex) { MarkdownTableAlignment.Start }) {
                            MarkdownTableAlignment.Start -> TextAlign.Start
                            MarkdownTableAlignment.Center -> TextAlign.Center
                            MarkdownTableAlignment.End -> TextAlign.End
                        }
                        val baseHeader = remember(headerText, syntax, monoFamily, linkColor) {
                            parseInlineMarkdown(headerText, syntax, monoFamily, linkColor)
                        }
                        val headerAnnotated = highlightAnnotatedMatches(
                            baseHeader,
                            needle,
                            matchCounter,
                            activeHighlightIndex,
                            passiveHighlight,
                            activeHighlight,
                        )
                        MarkdownRichText(
                            text = headerAnnotated,
                            style = headerBaseStyle.copy(textAlign = textAlign),
                            inlineCodeBg = syntax.inlineContainer,
                            modifier = if (needsHorizontalScroll) {
                                Modifier.weight(1f).widthIn(min = minColWidth)
                            } else {
                                Modifier.weight(1f)
                            },
                        )
                    }
                }

                // Body rows separated ONLY by internal 0.6.dp horizontal dividers (none below last row)
                table.rows.forEach { row ->
                    HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(colGap),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (colIndex in 0 until columnCount) {
                            val cellText = row.getOrElse(colIndex) { "" }
                            val textAlign = when (table.alignments.getOrElse(colIndex) { MarkdownTableAlignment.Start }) {
                                MarkdownTableAlignment.Start -> TextAlign.Start
                                MarkdownTableAlignment.Center -> TextAlign.Center
                                MarkdownTableAlignment.End -> TextAlign.End
                            }
                            val baseCell = remember(cellText, syntax, monoFamily, linkColor) {
                                parseInlineMarkdown(cellText, syntax, monoFamily, linkColor)
                            }
                            val cellAnnotated = highlightAnnotatedMatches(
                                baseCell,
                                needle,
                                matchCounter,
                                activeHighlightIndex,
                                passiveHighlight,
                                activeHighlight,
                            )
                            MarkdownRichText(
                                text = cellAnnotated,
                                style = cellBaseStyle.copy(textAlign = textAlign),
                                inlineCodeBg = syntax.inlineContainer,
                                modifier = if (needsHorizontalScroll) {
                                    Modifier.weight(1f).widthIn(min = minColWidth)
                                } else {
                                    Modifier.weight(1f)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
