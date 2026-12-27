package com.nl8526.opuix

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.nl8526.opuix.components.AospButtonPopDurationMs
import com.nl8526.opuix.components.AospPushDurationMs
import com.nl8526.opuix.components.AospSwipeCommitPopDurationMs
import com.nl8526.opuix.components.ConnectedIconButtonAction
import com.nl8526.opuix.components.DefaultCircularRevealDurationMillis
import com.nl8526.opuix.components.DefaultFanCarouselAutoAdvanceMillis
import com.nl8526.opuix.components.DefaultImageCarouselAutoAdvanceMillis
import com.nl8526.opuix.components.DropdownOption
import com.nl8526.opuix.components.FanCardMaxTiltDeg
import com.nl8526.opuix.components.FanCardTiltPerPageDeg
import com.nl8526.opuix.components.FanCardWheelRadiusDp
import com.nl8526.opuix.components.FanCarouselBottomPaddingDp
import com.nl8526.opuix.components.FanCarouselPageSpacingDp
import com.nl8526.opuix.components.FanCarouselVirtualCount
import com.nl8526.opuix.components.InlineCodeAnnotationTag
import com.nl8526.opuix.components.MarkdownBlock
import com.nl8526.opuix.components.MarkdownListItem
import com.nl8526.opuix.components.MarkdownTableAlignment
import com.nl8526.opuix.components.NavigationBarScrubState
import com.nl8526.opuix.components.RevealWaveEasing
import com.nl8526.opuix.components.SnowfallState
import com.nl8526.opuix.components.TabIconPopInitialScale
import com.nl8526.opuix.components.TabIconPopLiftDp
import com.nl8526.opuix.components.TabIconPopPeakScale
import com.nl8526.opuix.components.TabIconPopSpringStiffness
import com.nl8526.opuix.components.OpuixCardArtworkPreset
import com.nl8526.opuix.components.OpuixMediaSlide
import com.nl8526.opuix.components.capturePredictiveSwipeSnapshot
import com.nl8526.opuix.components.computeButtonPopFrame
import com.nl8526.opuix.components.computeFanCardWheelTransform
import com.nl8526.opuix.components.computeOriginHaloAlpha
import com.nl8526.opuix.components.computePredictiveSwipeFrame
import com.nl8526.opuix.components.computePushFrame
import com.nl8526.opuix.components.computeSwipeCommitPopFrame
import com.nl8526.opuix.components.fanCarouselInitialPage
import com.nl8526.opuix.components.fanCarouselNearestTargetPage
import com.nl8526.opuix.components.fanCarouselRealIndex
import com.nl8526.opuix.components.fanCarouselVirtualPageCount
import com.nl8526.opuix.components.formatCodeLanguageLabel
import com.nl8526.opuix.components.highlightCode
import com.nl8526.opuix.components.parseInlineMarkdown
import com.nl8526.opuix.components.parseMarkdownBlocks
import com.nl8526.opuix.components.quotaTierColor
import com.nl8526.opuix.components.shouldPlayTabSelectionPop
import com.nl8526.opuix.components.snapSliderFraction
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.theme.OpuixDarkSyntaxColors
import com.nl8526.opuix.theme.OpuixLightSyntaxColors
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixShapes
import com.nl8526.opuix.theme.OpuixSpacing
import com.nl8526.opuix.theme.opuixDarkColors
import com.nl8526.opuix.theme.opuixLightColors
import com.nl8526.opuix.theme.opuixTypography
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class OpuixDesignTokensTest {
    @Test
    fun typographyScaleMatchesSpec() {
        val t = opuixTypography()

        assertEquals(34.sp, t.display.fontSize)
        assertEquals(FontWeight(600), t.display.fontWeight)
        assertEquals(1.3.em, t.display.lineHeight)

        assertEquals(30.sp, t.displaySerif.fontSize)
        assertEquals(FontWeight(430), t.displaySerif.fontWeight)
        assertEquals(1.3.em, t.displaySerif.lineHeight)

        assertEquals(29.sp, t.drawerWordmark.fontSize)
        assertEquals(36.sp, t.drawerWordmark.lineHeight)
        assertEquals(FontWeight(500), t.drawerWordmark.fontWeight)

        assertEquals(16.5.sp, t.serifBody.fontSize)
        assertEquals(26.sp, t.serifBody.lineHeight)
        assertEquals(FontWeight(420), t.serifBody.fontWeight)

        assertEquals(28.sp, t.titleLarge.fontSize)
        assertEquals(FontWeight(550), t.titleLarge.fontWeight)
        assertEquals(1.3.em, t.titleLarge.lineHeight)

        assertEquals(22.sp, t.titleMedium.fontSize)
        assertEquals(FontWeight(550), t.titleMedium.fontWeight)
        assertEquals(1.3.em, t.titleMedium.lineHeight)

        assertEquals(20.sp, t.headline.fontSize)
        assertEquals(FontWeight(550), t.headline.fontWeight)
        assertEquals(1.4.em, t.headline.lineHeight)

        assertEquals(17.sp, t.bodyLarge.fontSize)
        assertEquals(FontWeight.Normal, t.bodyLarge.fontWeight)
        assertEquals(1.4.em, t.bodyLarge.lineHeight)

        assertEquals(17.sp, t.bodyLargeEmphasized.fontSize)
        assertEquals(FontWeight(550), t.bodyLargeEmphasized.fontWeight)
        assertEquals(1.4.em, t.bodyLargeEmphasized.lineHeight)

        assertEquals(15.sp, t.bodyMedium.fontSize)
        assertEquals(FontWeight.Normal, t.bodyMedium.fontWeight)
        assertEquals(1.4.em, t.bodyMedium.lineHeight)

        assertEquals(15.sp, t.bodyMediumEmphasized.fontSize)
        assertEquals(FontWeight(550), t.bodyMediumEmphasized.fontWeight)
        assertEquals(1.4.em, t.bodyMediumEmphasized.lineHeight)

        assertEquals(13.sp, t.bodySmall.fontSize)
        assertEquals(FontWeight.Normal, t.bodySmall.fontWeight)
        assertEquals(1.4.em, t.bodySmall.lineHeight)

        assertEquals(13.sp, t.bodySmallEmphasized.fontSize)
        assertEquals(FontWeight(550), t.bodySmallEmphasized.fontWeight)
        assertEquals(1.4.em, t.bodySmallEmphasized.lineHeight)

        assertEquals(15.sp, t.button.fontSize)
        assertEquals(FontWeight(550), t.button.fontWeight)
        assertEquals(1.4.em, t.button.lineHeight)

        assertEquals(11.sp, t.label.fontSize)
        assertEquals(FontWeight(500), t.label.fontWeight)
        assertEquals(1.5.em, t.label.lineHeight)

        assertEquals(10.sp, t.caption.fontSize)
        assertEquals(FontWeight(550), t.caption.fontWeight)
        assertEquals(1.5.em, t.caption.lineHeight)

        assertEquals(13.sp, t.code.fontSize)
        assertEquals(FontWeight.Normal, t.code.fontWeight)
        assertEquals(1.5.em, t.code.lineHeight)

        assertEquals(15.sp, t.numeric.fontSize)
        assertEquals(FontWeight.Medium, t.numeric.fontWeight)
        assertEquals("tnum", t.numeric.fontFeatureSettings)
    }

    @Test
    fun colorsMatchPalettes() {
        val light = opuixLightColors()
        val dark = opuixDarkColors()

        assertEquals(Color(0xFF2A78D6), light.interactive)
        assertEquals(Color(0xFF2A78D6), dark.interactive)
        assertEquals(Color(0xFFD97757), light.accent)
        assertEquals(Color(0xFFD97757), dark.accent)
        assertEquals(Color(0xFFEFEFEF), light.bg)
        assertEquals(Color(0xFFFFFFFF), light.surface)
        assertEquals(Color(0xFFF3F3F3), light.surfaceDrawer)
        assertEquals(Color(0xFF1F1F1F), dark.surface)
        assertEquals(Color(0xFF111111), dark.surfaceDrawer)
        assertEquals(Color(0xFFFFFFFF), light.surfaceComposer)
        assertEquals(Color(0xFF212120), dark.surfaceComposer)
        assertEquals(Color(0xFF181818), light.textPrimary)
        assertEquals(Color(0xFFF0EFEC), dark.textPrimary)
        assertEquals(Color(0xFF181817), dark.surfaceSheet)
        assertEquals(Color(0x0D181818), light.surfacePill)
        assertEquals(Color(0x14FFFFFF), dark.surfacePill)
        assertEquals(Color(0x610B0B0B), light.scrim)
        assertEquals(Color(0x610B0B0B), dark.scrim)
        assertEquals(Color(0x18000000), light.ripple)
        assertEquals(Color(0x1AFFFFFF), dark.ripple)
    }

    @Test
    fun shapesMatchSpec() {
        val s = OpuixShapes()
        val density = Density(1f)
        val size = Size(100f, 100f)

        assertEquals(24f, s.popover.topStart.toPx(size, density))
        assertEquals(12f, s.popoverItem.topStart.toPx(size, density))
        assertEquals(24f, s.composer.topStart.toPx(size, density))
        assertEquals(24f, s.sheetTop.topStart.toPx(size, density))
        assertEquals(28f, s.raisedSheetTop.topStart.toPx(size, density))
        assertEquals(42f, s.sheetHeroTop.topStart.toPx(size, density))
        assertEquals(CornerSize(20.dp).toPx(size, density), s.segmentedSingle.topStart.toPx(size, density))
        assertEquals(CornerSize(20.dp).toPx(size, density), s.segmentedFirst.topStart.toPx(size, density))
        assertEquals(CornerSize(2.dp).toPx(size, density), s.segmentedFirst.bottomStart.toPx(size, density))
        assertEquals(CornerSize(2.dp).toPx(size, density), s.segmentedLast.topStart.toPx(size, density))
        assertEquals(CornerSize(20.dp).toPx(size, density), s.segmentedLast.bottomStart.toPx(size, density))
        assertEquals(CornerSize(10.dp).toPx(size, density), s.connectedGroupStart.topEnd.toPx(size, density))
        assertEquals(CornerSize(10.dp).toPx(size, density), s.connectedGroupMiddle.topStart.toPx(size, density))
        assertEquals(CornerSize(10.dp).toPx(size, density), s.connectedGroupEnd.topStart.toPx(size, density))
    }

    @Test
    fun spacingMatchesComponents() {
        val sp = OpuixSpacing()
        assertEquals(12.dp, sp.fieldHorizontalPadding)
        assertEquals(14.dp, sp.fieldVerticalPadding)
        assertEquals(4.dp, sp.fieldSupportingGap)
        assertEquals(1.dp, sp.hairline)
        assertEquals(1.5.dp, sp.focusStroke)
        assertEquals(6.dp, sp.popoverPadding)
        assertEquals(1.dp, sp.popoverItemGap)
        assertEquals(45.dp, sp.popoverItemMinHeight)
        assertEquals(8.dp, sp.popoverElevation)
    }

    @Test
    fun switchAndBottomSheetCushionMetrics() {
        val sp = OpuixSpacing()
        assertEquals(20.dp, sp.pageHorizontal)
        assertEquals(16.dp, sp.settingsHorizontal)
        assertEquals(2.dp, sp.segmentedRowGap)
        assertEquals(24.dp, sp.segmentedSectionGap)
        assertEquals(20.dp, sp.cardPadding)
        assertEquals(24.dp, sp.cardPaddingLarge)
        assertEquals(60.dp, sp.listItemMinHeight)
        assertEquals(76.dp, sp.listItemTwoLineHeight)
        val normalLight = opuixLightColors(highContrast = false)
        val hcLight = opuixLightColors(highContrast = true)
        assertEquals(Color(0xFF6D6B67), normalLight.textTertiary)
        assertEquals(Color(0xFF454442), hcLight.textTertiary)
        assertTrue(normalLight.switchOffTrack != normalLight.surface)
        assertTrue(opuixDarkColors().switchOffTrack != opuixDarkColors().surface)
    }

    @Test
    fun opuixFontResourcesExistOnClasspath() {
        val loader = this::class.java.classLoader
        val required = listOf(
            "font/opuix_sans_var.ttf",
            "font/opuix_sans_italic_var.ttf",
            "font/opuix_serif_var.ttf",
            "font/opuix_serif_italic_var.ttf",
            "font/opuix_mono_var.ttf",
        )
        for (resourcePath in required) {
            val stream = loader.getResourceAsStream(resourcePath)
            assertNotNull(stream, "Missing font resource on classpath: $resourcePath")
            val bytes = stream.use { it.readBytes() }
            assertTrue(
                bytes.size > 1024,
                "Font resource unexpectedly empty/small: $resourcePath (${bytes.size}B)",
            )
            if (resourcePath == "font/opuix_serif_var.ttf") {
                assertTrue(
                    bytes.size > 450 * 1024,
                    "Desktop merged serif font unexpectedly small (CJK glyphs missing?): ${bytes.size}B",
                )
            }
        }
    }

    @Test
    fun originHaloDistanceThresholdMatchesSpec() {
        val pitch = 100f
        val origin = 50f

        // Zero halo at onset and small drifts <= 0.35 * tabPitch
        assertEquals(0f, computeOriginHaloAlpha(origin, origin, pitch))
        assertEquals(0f, computeOriginHaloAlpha(origin + 20f, origin, pitch))
        assertEquals(0f, computeOriginHaloAlpha(origin + 35f, origin, pitch))
        assertEquals(0f, computeOriginHaloAlpha(origin - 35f, origin, pitch))

        // Smooth ramp between 0.35 and 0.60 * tabPitch
        val midRight = computeOriginHaloAlpha(origin + 47.5f, origin, pitch)
        assertTrue(midRight in 0.49f..0.51f, "Expected ~0.5f at 0.475*pitch, got $midRight")
        val midLeft = computeOriginHaloAlpha(origin - 47.5f, origin, pitch)
        assertTrue(midLeft in 0.49f..0.51f, "Expected ~0.5f at -0.475*pitch, got $midLeft")

        // Saturated 1.0f at >= 0.60 * tabPitch and guards zero/negative pitch
        assertEquals(1f, computeOriginHaloAlpha(origin + 60f, origin, pitch))
        assertEquals(1f, computeOriginHaloAlpha(origin + 150f, origin, pitch))
        assertEquals(1f, computeOriginHaloAlpha(origin - 100f, origin, pitch))
        assertEquals(0f, computeOriginHaloAlpha(origin + 60f, origin, 0f))
    }

    @Test
    fun directionalTabTransformsConstructCleanly() {
        assertNotNull(OpuixMotion.tabContentDirectionalTransform(-1))
        assertNotNull(OpuixMotion.tabContentDirectionalTransform(0))
        assertNotNull(OpuixMotion.tabContentDirectionalTransform(1))
    }

    @Test
    fun mediaCarouselPresetsAndSolidActiveActionConstructCleanly() {
        assertEquals(8, OpuixCardArtworkPreset.entries.size)
        val slide = OpuixMediaSlide(
            id = "aurora",
            title = "Aurora Horizon",
            subtitle = "Editorial dusk panorama",
            badge = "Featured",
            icon = OpuixIcons.OpuixSpark,
            preset = OpuixCardArtworkPreset.AuroraHorizon,
        )
        assertEquals("aurora", slide.id)
        assertEquals(OpuixCardArtworkPreset.AuroraHorizon, slide.preset)

        val defaultAction = ConnectedIconButtonAction(
            icon = OpuixIcons.FilterLines,
            contentDescription = "Filter",
            active = true,
            onClick = {},
        )
        assertEquals(false, defaultAction.solidActive)

        val solidAction = ConnectedIconButtonAction(
            icon = OpuixIcons.FilterLines,
            contentDescription = "Filter",
            active = true,
            solidActive = true,
            onClick = {},
        )
        assertEquals(true, solidAction.solidActive)
    }

    @Test
    fun round9DropdownOptionAndSheetMotionSpecsConstructCleanly() {
        val basicOption = DropdownOption(label = "Default")
        assertEquals(null, basicOption.trailingIcon)
        assertEquals(null, basicOption.sectionHeaderBefore)
        assertEquals(null, basicOption.selected)
        assertEquals(null, basicOption.fontFamily)
        assertEquals(false, basicOption.keepOpenOnSelect)

        val richOption = DropdownOption(
            label = "Serif",
            subtitle = "Editorial serif body",
            icon = OpuixIcons.OpuixSpark,
            dividerBefore = true,
            trailingIcon = OpuixIcons.ExternalLink,
            sectionHeaderBefore = "Response font",
            selected = true,
            fontFamily = FontFamily.Serif,
            keepOpenOnSelect = true,
        )
        assertEquals(OpuixIcons.ExternalLink, richOption.trailingIcon)
        assertEquals("Response font", richOption.sectionHeaderBefore)
        assertEquals(true, richOption.selected)
        assertEquals(FontFamily.Serif, richOption.fontFamily)
        assertEquals(true, richOption.keepOpenOnSelect)

        assertNotNull(OpuixMotion.sheetEnter())
        assertNotNull(OpuixMotion.sheetExit())
        assertNotNull(OpuixMotion.slideDownSheetExit())
        assertNotNull(OpuixMotion.scrimEnter())
        assertNotNull(OpuixMotion.scrimExit())
        assertNotNull(OpuixMotion.popoverEnter(TransformOrigin(1f, 0f)))
        assertNotNull(OpuixMotion.popoverExit(TransformOrigin(1f, 0f)))
    }

    @Test
    fun round10IconsScrubStateAndSnowfallConstructCleanly() {
        val addedIcons = listOf(
            OpuixIcons.ArrowDown,
            OpuixIcons.Pause,
            OpuixIcons.ThumbsUp,
            OpuixIcons.ThumbsDown,
            OpuixIcons.ArrowsLeftRight,
        )
        assertEquals(5, addedIcons.size)
        for (icon in addedIcons) {
            assertEquals(20f, icon.viewportWidth)
            assertEquals(20f, icon.viewportHeight)
        }
        val catalogNames = OpuixIcons.AllCatalog.map { it.first }.toSet()
        assertTrue("arrow_down" in catalogNames)
        assertTrue("pause" in catalogNames)
        assertTrue("thumbs_up" in catalogNames)
        assertTrue("thumbs_down" in catalogNames)
        assertTrue("arrows_left_right" in catalogNames)

        val defaultScrub = NavigationBarScrubState()
        assertEquals(false, defaultScrub.isActive)
        assertEquals(false, defaultScrub.startedOnSelectedTab)
        assertEquals(false, defaultScrub.hasDraggedOffOrigin)
        assertEquals(0, defaultScrub.originIndex)
        assertEquals(0f, defaultScrub.scrubPosition)
        assertEquals(0, defaultScrub.hoveredIndex)

        val activeScrub = NavigationBarScrubState(
            isActive = true,
            startedOnSelectedTab = true,
            hasDraggedOffOrigin = true,
            originIndex = 1,
            scrubPosition = 1.65f,
            hoveredIndex = 2,
        )
        assertEquals(true, activeScrub.isActive)
        assertEquals(1.65f, activeScrub.scrubPosition)
        assertEquals(2, activeScrub.hoveredIndex)

        val snowfall = SnowfallState()
        assertEquals(false, snowfall.touchActive)
    }

    @Test
    fun round11IconsSlidersQuotaAndMotionMatchSpec() {
        val addedIcons = listOf(
            OpuixIcons.ThumbsUpFilled,
            OpuixIcons.ThumbsDownFilled,
            OpuixIcons.RefreshCw,
        )
        for (icon in addedIcons) {
            assertEquals(20f, icon.viewportWidth)
            assertEquals(20f, icon.viewportHeight)
        }
        val catalogNames = OpuixIcons.AllCatalog.map { it.first }.toSet()
        assertTrue("thumbs_up_filled" in catalogNames)
        assertTrue("thumbs_down_filled" in catalogNames)
        assertTrue("refresh_cw" in catalogNames)

        // Step snapping across continuous and discrete intervals
        assertEquals(0.37f, snapSliderFraction(0.37f, steps = 0))
        assertEquals(0f, snapSliderFraction(-0.2f, steps = 3))
        assertEquals(0.25f, snapSliderFraction(0.22f, steps = 3))
        assertEquals(0.5f, snapSliderFraction(0.48f, steps = 3))
        assertEquals(0.75f, snapSliderFraction(0.74f, steps = 3))
        assertEquals(1f, snapSliderFraction(1.4f, steps = 3))

        // Quota progress bar color tiers (Editorial terracotta < 65%, amber 65..85%, red >= 85%)
        assertEquals(Color(0xFFD97757), quotaTierColor(0f))
        assertEquals(Color(0xFFD97757), quotaTierColor(0.649f))
        assertEquals(Color(0xFFC98500), quotaTierColor(0.65f))
        assertEquals(Color(0xFFC98500), quotaTierColor(0.849f))
        assertEquals(Color(0xFFD03B3B), quotaTierColor(0.85f))
        assertEquals(Color(0xFFD03B3B), quotaTierColor(1f))
    }

    @Test
    fun round12ExpandIconSyntaxHighlighterAndMarkdownParserMatchSpec() {
        assertEquals(20f, OpuixIcons.ArrowsOutSimple.viewportWidth)
        assertEquals(20f, OpuixIcons.ArrowsOutSimple.viewportHeight)
        val catalogNames = OpuixIcons.AllCatalog.map { it.first }.toSet()
        assertTrue("arrows_out_simple" in catalogNames)

        assertEquals(Color(0xFFFFFFFF), OpuixLightSyntaxColors.container)
        assertEquals(Color(0xFFF2F2F2), OpuixLightSyntaxColors.inlineContainer)
        assertEquals(Color(0xFF1757AC), OpuixLightSyntaxColors.inlineText)
        assertEquals(Color(0xFFCECECE), OpuixLightSyntaxColors.cardBorder)
        assertEquals(Color(0xFFE5E5E5), OpuixLightSyntaxColors.headerDivider)
        assertEquals(Color(0xFF181817), OpuixDarkSyntaxColors.container)
        assertEquals(Color(0xFF83B8F7), OpuixDarkSyntaxColors.inlineText)

        assertEquals("Kotlin", formatCodeLanguageLabel("kt"))
        assertEquals("JavaScript", formatCodeLanguageLabel("javascript"))
        assertEquals("Diff", formatCodeLanguageLabel("diff"))

        // Diff syntax highlighting
        val diffSource = "@@ -1,2 +1,2 @@\n-timeout = 10\n+timeout = 30"
        val diffStyled = highlightCode(diffSource, "diff", OpuixLightSyntaxColors)
        assertTrue(diffStyled.spanStyles.any { it.item.color == OpuixLightSyntaxColors.type })
        assertTrue(diffStyled.spanStyles.any { it.item.color == OpuixLightSyntaxColors.diffRemovedText })
        assertTrue(diffStyled.spanStyles.any { it.item.color == OpuixLightSyntaxColors.diffAddedText })

        // JSON syntax highlighting
        val jsonSource = """{"model": "opuix", "retries": 3, "enabled": true}"""
        val jsonStyled = highlightCode(jsonSource, "json", OpuixLightSyntaxColors)
        assertTrue(jsonStyled.spanStyles.any { it.item.color == OpuixLightSyntaxColors.type })
        assertTrue(jsonStyled.spanStyles.any { it.item.color == OpuixLightSyntaxColors.string })
        assertTrue(jsonStyled.spanStyles.any { it.item.color == OpuixLightSyntaxColors.number })

        // Python syntax highlighting (comments must stay upright / non-italic)
        val pySource = "# Filter warm items\ndef pick(items: list[str]) -> str:\n    return \"ok\""
        val pyStyled = highlightCode(pySource, "python", OpuixLightSyntaxColors)
        assertTrue(pyStyled.spanStyles.any { it.item.color == OpuixLightSyntaxColors.keyword })
        assertTrue(pyStyled.spanStyles.any { it.item.color == OpuixLightSyntaxColors.string })
        val pyCommentSpan = pyStyled.spanStyles.firstOrNull { it.item.color == OpuixLightSyntaxColors.comment }
        assertNotNull(pyCommentSpan)
        assertTrue(pyCommentSpan.item.fontStyle != FontStyle.Italic)

        // Kotlin syntax highlighting
        val ktSource = "// Shell entry\n@Composable\nfun OpuixCard(title: String) = Unit"
        val ktStyled = highlightCode(ktSource, "kotlin", OpuixDarkSyntaxColors)
        assertTrue(ktStyled.spanStyles.any { it.item.color == OpuixDarkSyntaxColors.tag })
        assertTrue(ktStyled.spanStyles.any { it.item.color == OpuixDarkSyntaxColors.keyword })
        assertTrue(ktStyled.spanStyles.any { it.item.color == OpuixDarkSyntaxColors.comment })
        assertTrue(ktStyled.spanStyles.any { it.item.color == OpuixDarkSyntaxColors.type })

        // Markdown block parsing (headings, code fence, table alignment, task list, blockquote, rule)
        val mdSample = """
            ### Editorial Overview

            > Crisp typography on warm paper.

            - [x] Radial ripple wave
            - [ ] Optional wrap lines
            - Top item
              - Nested hollow item
            1. Ordered entry

            ---

            | Language | Typing | Target |
            | :--- | :---: | ---: |
            | Kotlin | Static | JVM |

            ```kotlin
            val ready = true
            ```
        """.trimIndent()
        val blocks = parseMarkdownBlocks(mdSample)
        assertEquals(MarkdownBlock.Heading(3, "Editorial Overview"), blocks[0])
        assertEquals(MarkdownBlock.Blockquote(listOf("Crisp typography on warm paper.")), blocks[1])

        val listBlock = blocks[2] as MarkdownBlock.BulletList
        assertEquals(5, listBlock.items.size)
        assertEquals(MarkdownListItem.Task(true, "Radial ripple wave"), listBlock.items[0])
        assertEquals(MarkdownListItem.Task(false, "Optional wrap lines"), listBlock.items[1])
        assertEquals(MarkdownListItem.Unordered("Top item", level = 0), listBlock.items[2])
        assertEquals(MarkdownListItem.Unordered("Nested hollow item", level = 1), listBlock.items[3])
        assertEquals(MarkdownListItem.Ordered(1, "Ordered entry"), listBlock.items[4])

        assertEquals(MarkdownBlock.HorizontalRule, blocks[3])

        val tableBlock = blocks[4] as MarkdownBlock.Table
        assertEquals(listOf("Language", "Typing", "Target"), tableBlock.headers)
        assertEquals(
            listOf(
                MarkdownTableAlignment.Start,
                MarkdownTableAlignment.Center,
                MarkdownTableAlignment.End,
            ),
            tableBlock.alignments,
        )
        assertEquals(listOf(listOf("Kotlin", "Static", "JVM")), tableBlock.rows)

        assertEquals(MarkdownBlock.CodeFence("kotlin", "val ready = true"), blocks[5])
    }

    @Test
    fun round13SidebarIconAndInlineCodeAnnotationsMatchSpec() {
        assertEquals(20f, OpuixIcons.SidebarSimple.viewportWidth)
        assertEquals(20f, OpuixIcons.SidebarSimple.viewportHeight)
        val catalogMap = OpuixIcons.AllCatalog.toMap()
        assertEquals(OpuixIcons.SidebarSimple, catalogMap["sidebar_simple"])

        val inline = parseInlineMarkdown(
            text = "Use `OpuixMarkdown` with `inline_code` pills.",
            syntax = OpuixLightSyntaxColors,
            monoFamily = FontFamily.Monospace,
            linkColor = Color(0xFF1A56DB),
        )
        val annotations = inline.getStringAnnotations(
            tag = "OPUIX_INLINE_CODE",
            start = 0,
            end = inline.length,
        )
        assertEquals(2, annotations.size)
        assertEquals(InlineCodeAnnotationTag, annotations[0].tag)
        assertEquals("\u2009OpuixMarkdown\u2009", inline.text.substring(annotations[0].start, annotations[0].end))
        assertEquals("\u2009inline_code\u2009", inline.text.substring(annotations[1].start, annotations[1].end))
        for (range in annotations) {
            val codeSpan = inline.spanStyles.firstOrNull {
                it.start == range.start && it.end == range.end
            }
            assertNotNull(codeSpan, "Expected SpanStyle covering inline code range $range")
            assertEquals(OpuixLightSyntaxColors.inlineText, codeSpan.item.color)
            assertEquals(Color.Unspecified, codeSpan.item.background)
        }
    }

    @Test
    fun round14MotionCarouselAndNavigationInvariantsMatchSpec() {
        // 1. Steadier circular reveal curve & 370ms duration
        assertEquals(370, DefaultCircularRevealDurationMillis)
        assertEquals(CubicBezierEasing(0.38f, 0.32f, 0.64f, 0.96f), RevealWaveEasing)
        assertEquals(0f, RevealWaveEasing.transform(0f))
        assertEquals(1f, RevealWaveEasing.transform(1f))
        val revealMid = RevealWaveEasing.transform(0.5f)
        assertTrue(revealMid in 0.52f..0.68f, "Expected steady midpoint reveal progress, got $revealMid")

        // 2. AOSP Inward-Shrink navigation math & zero-snap SwipeCommitPop continuity
        assertEquals(200, AospSwipeCommitPopDurationMs)
        assertEquals(230, AospButtonPopDurationMs)
        assertEquals(250, AospPushDurationMs)

        val swipeEnd = computePredictiveSwipeFrame(progress = 1f, edgeSign = 1f)
        assertEquals(0.90f, swipeEnd.overScale, 0.0001f)
        assertEquals(28f, swipeEnd.overCornerDp, 0.0001f)
        assertEquals(16f, swipeEnd.overOffsetXDp, 0.0001f)
        assertEquals(0.88f, swipeEnd.overPivotX, 0.0001f)
        assertEquals(1.0f, swipeEnd.underScale, 0.0001f)
        assertEquals(0.04f, swipeEnd.underScrimAlpha, 0.0001f)

        val swipeStart = computePredictiveSwipeFrame(progress = 0f, edgeSign = -1f)
        assertEquals(1.0f, swipeStart.overScale, 0.0001f)
        assertEquals(0.12f, swipeStart.overPivotX, 0.0001f)
        assertEquals(0.96f, swipeStart.underScale, 0.0001f)
        assertEquals(0.22f, swipeStart.underScrimAlpha, 0.0001f)

        val liveSwipeMid = computePredictiveSwipeFrame(progress = 0.65f, edgeSign = 1f)
        val snap = capturePredictiveSwipeSnapshot(progress = 0.65f, edgeSign = 1f)
        val commitStart = computeSwipeCommitPopFrame(progress = 0f, snapshot = snap, edgeSign = 1f)
        assertEquals(liveSwipeMid.overScale, commitStart.overScale, 0.0001f)
        assertEquals(liveSwipeMid.overAlpha, commitStart.overAlpha, 0.0001f)
        assertEquals(liveSwipeMid.overCornerDp, commitStart.overCornerDp, 0.0001f)
        assertEquals(liveSwipeMid.overOffsetXDp, commitStart.overOffsetXDp, 0.0001f)
        assertEquals(liveSwipeMid.overShadowDp, commitStart.overShadowDp, 0.0001f)
        assertEquals(liveSwipeMid.underScale, commitStart.underScale, 0.0001f)
        assertEquals(liveSwipeMid.underScrimAlpha, commitStart.underScrimAlpha, 0.0001f)

        val commitEnd = computeSwipeCommitPopFrame(progress = 1f, snapshot = snap, edgeSign = 1f)
        assertEquals(0.86f, commitEnd.overScale, 0.0001f)
        assertEquals(0f, commitEnd.overAlpha, 0.0001f)
        assertEquals(snap.startOffsetXDp + 36f, commitEnd.overOffsetXDp, 0.0001f)
        assertEquals(1.0f, commitEnd.underScale, 0.0001f)
        assertEquals(0f, commitEnd.underScrimAlpha, 0.0001f)

        val buttonPopStart = computeButtonPopFrame(0f)
        val buttonPopMid = computeButtonPopFrame(0.35f)
        val buttonPopEnd = computeButtonPopFrame(1f)
        assertEquals(1.0f, buttonPopStart.overScale, 0.0001f)
        assertEquals(0f, buttonPopStart.overCornerDp, 0.0001f)
        assertEquals(0f, buttonPopStart.overOffsetXDp, 0.0001f)
        assertEquals(-30f, buttonPopStart.underOffsetXDp, 0.0001f)
        assertEquals(0f, buttonPopMid.overAlpha, 0.0001f)
        assertEquals(1.0f, buttonPopEnd.overScale, 0.0001f)
        assertEquals(0f, buttonPopEnd.overCornerDp, 0.0001f)
        assertEquals(30f, buttonPopEnd.overOffsetXDp, 0.0001f)
        assertEquals(0f, buttonPopEnd.overAlpha, 0.0001f)
        assertEquals(1.0f, buttonPopEnd.underScale, 0.0001f)
        assertEquals(1.0f, buttonPopEnd.underAlpha, 0.0001f)
        assertEquals(0f, buttonPopEnd.underOffsetXDp, 0.0001f)

        val pushStart = computePushFrame(0f)
        val pushExitDone = computePushFrame(0.34f)
        val pushEnd = computePushFrame(1f)
        assertEquals(1.0f, pushStart.overScale, 0.0001f)
        assertEquals(0f, pushStart.overCornerDp, 0.0001f)
        assertEquals(30f, pushStart.overOffsetXDp, 0.0001f)
        assertEquals(0f, pushStart.overAlpha, 0.0001f)
        assertEquals(1.0f, pushStart.underScale, 0.0001f)
        assertEquals(1.0f, pushStart.underAlpha, 0.0001f)
        assertEquals(0f, pushExitDone.underAlpha, 0.0001f)
        assertEquals(1.0f, pushEnd.overScale, 0.0001f)
        assertEquals(1f, pushEnd.overAlpha, 0.0001f)
        assertEquals(0f, pushEnd.overOffsetXDp, 0.0001f)
        assertEquals(1.0f, pushEnd.underScale, 0.0001f)
        assertEquals(-30f, pushEnd.underOffsetXDp, 0.0001f)
        assertEquals(0f, pushEnd.underScrimAlpha, 0.0001f)

        // 3. Virtual infinite fan carousel mapping, auto-advance defaults, and calibrated 40dp wheel spacing
        assertEquals(3200L, DefaultFanCarouselAutoAdvanceMillis)
        assertEquals(3600L, DefaultImageCarouselAutoAdvanceMillis)
        assertEquals(10_000, FanCarouselVirtualCount)
        assertEquals(410f, FanCardWheelRadiusDp)
        assertEquals(15f, FanCardTiltPerPageDeg)
        assertEquals(30f, FanCardMaxTiltDeg)
        assertEquals(28f, FanCarouselBottomPaddingDp)
        assertEquals(40f, FanCarouselPageSpacingDp)

        assertEquals(0, fanCarouselVirtualPageCount(0))
        assertEquals(1, fanCarouselVirtualPageCount(1))
        assertEquals(10_000, fanCarouselVirtualPageCount(5))
        assertEquals(0, fanCarouselInitialPage(1))
        for (count in 2..10) {
            val initPage = fanCarouselInitialPage(count)
            assertEquals(0, fanCarouselRealIndex(initPage, count))
            assertEquals(count - 1, fanCarouselRealIndex(initPage - 1, count))
            assertEquals(1, fanCarouselRealIndex(initPage + 1, count))
        }
        assertEquals(5001, fanCarouselNearestTargetPage(currentVirtualPage = 5000, targetRealIndex = 1, itemCount = 5))
        assertEquals(4999, fanCarouselNearestTargetPage(currentVirtualPage = 5000, targetRealIndex = 4, itemCount = 5))

        val centerWheel = computeFanCardWheelTransform(0f)
        assertEquals(0f, centerWheel.rotationDeg, 0.0001f)
        assertEquals(0f, centerWheel.dropDp, 0.0001f)
        assertEquals(1f, centerWheel.scale, 0.0001f)

        val leftWheel = computeFanCardWheelTransform(1f)
        val rightWheel = computeFanCardWheelTransform(-1f)
        assertEquals(-15f, leftWheel.rotationDeg, 0.0001f)
        assertEquals(15f, rightWheel.rotationDeg, 0.0001f)
        assertEquals(1f, leftWheel.scale, 0.0001f)
        assertTrue(leftWheel.dropDp in 34.0f..35.0f, "Expected ~34.5dp circular+quadratic drop, got ${leftWheel.dropDp}")
        assertEquals(leftWheel.dropDp, rightWheel.dropDp, 0.0001f)

        val extremeWheel = computeFanCardWheelTransform(3f)
        assertEquals(-30f, extremeWheel.rotationDeg, 0.0001f)

        // 4. Tab icon selection spring pop invariants (false -> true pops; true -> true stays stationary)
        assertEquals(0.84f, TabIconPopInitialScale)
        assertEquals(1.12f, TabIconPopPeakScale)
        assertEquals(-1.5f, TabIconPopLiftDp)
        assertEquals(650f, TabIconPopSpringStiffness)
        assertEquals(true, shouldPlayTabSelectionPop(wasSelected = false, isSelected = true))
        assertEquals(false, shouldPlayTabSelectionPop(wasSelected = true, isSelected = true))
        assertEquals(false, shouldPlayTabSelectionPop(wasSelected = true, isSelected = false))
        assertEquals(false, shouldPlayTabSelectionPop(wasSelected = false, isSelected = false))
    }

    @Test
    fun round15Fluent20IconsMonetAndAospStylesMatchSpec() {
        val catalog = OpuixIcons.AllCatalog
        assertTrue(catalog.size >= 110, "Expected >= 110 icons in AllCatalog, got ${catalog.size}")
        for ((name, vector) in catalog) {
            assertEquals(20f, vector.viewportWidth, "viewportWidth mismatch on $name")
            assertEquals(20f, vector.viewportHeight, "viewportHeight mismatch on $name")
            assertTrue(vector.root.size > 0, "Empty vector root on $name")
            // Guard against shared mutable PathParser.toNodes() list aliasing across multi-path icons
            val pathNodes = vector.root.filterIsInstance<androidx.compose.ui.graphics.vector.VectorPath>()
            for (i in 0 until pathNodes.size) {
                assertTrue(pathNodes[i].pathData.isNotEmpty(), "Empty pathData[$i] on $name")
                for (j in i + 1 until pathNodes.size) {
                    assertTrue(
                        pathNodes[i].pathData !== pathNodes[j].pathData,
                        "Aliased mutable pathData list on $name ($i vs $j)",
                    )
                }
            }
        }
        // Verify Ghost, Artifacts, and ArtifactsFilled retain distinct multi-path geometry
        for (multiIcon in listOf(OpuixIcons.Ghost, OpuixIcons.Artifacts, OpuixIcons.ArtifactsFilled)) {
            val paths = multiIcon.root.filterIsInstance<androidx.compose.ui.graphics.vector.VectorPath>()
            assertEquals(2, paths.size, "Expected 2 distinct VectorPaths on ${multiIcon.name}")
            assertTrue(paths[0].pathData != paths[1].pathData, "Overwritten pathData on ${multiIcon.name}")
        }
        val pairedNavIcons = listOf(
            OpuixIcons.Chats, OpuixIcons.ChatsFilled,
            OpuixIcons.Projects, OpuixIcons.ProjectsFilled,
            OpuixIcons.Code, OpuixIcons.CodeFilled,
            OpuixIcons.Artifacts, OpuixIcons.ArtifactsFilled,
            OpuixIcons.Ghost, OpuixIcons.GhostFilled,
            OpuixIcons.VoiceWaveform, OpuixIcons.MenuAsymmetric, OpuixIcons.OpuixSpark,
            OpuixIcons.Person, OpuixIcons.Payment, OpuixIcons.ServiceBell,
            OpuixIcons.Briefcase, OpuixIcons.ShieldKeyhole, OpuixIcons.Heart,
            OpuixIcons.Apps, OpuixIcons.Phone,
        )
        for (icon in pairedNavIcons) {
            assertEquals(20f, icon.viewportWidth)
            assertEquals(20f, icon.viewportHeight)
            assertTrue(icon.root.size > 0)
        }
        val snowSlash = com.nl8526.opuix.icons.OpuixIcons.SnowflakeSlash
        assertEquals(20f, snowSlash.viewportWidth)
        assertEquals(20f, snowSlash.viewportHeight)
        assertTrue(snowSlash.root.size > 0)
        assertTrue(
            com.nl8526.opuix.icons.OpuixIcons.AllCatalog.any { it.first == "snowflake_slash" },
            "Expected snowflake_slash in OpuixIcons.AllCatalog",
        )

        // Monet HCT dynamic color schemes across styles & specs
        val seed = Color(0xFF3482FF)
        for (style in com.nl8526.opuix.theme.OpuixPaletteStyle.entries) {
            for (spec in com.nl8526.opuix.theme.OpuixColorSpec.entries) {
                val light = com.nl8526.opuix.theme.opuixMonetColors(
                    seedColor = seed,
                    darkTheme = false,
                    paletteStyle = style,
                    colorSpec = spec,
                )
                val dark = com.nl8526.opuix.theme.opuixMonetColors(
                    seedColor = seed,
                    darkTheme = true,
                    paletteStyle = style,
                    colorSpec = spec,
                )
                assertEquals(false, light.isDark)
                assertEquals(true, dark.isDark)
                assertTrue(light.bg != dark.bg)
            }
        }
        val tonal2021 = com.nl8526.opuix.theme.opuixMonetColors(
            seedColor = seed,
            darkTheme = false,
            paletteStyle = com.nl8526.opuix.theme.OpuixPaletteStyle.TonalSpot,
            colorSpec = com.nl8526.opuix.theme.OpuixColorSpec.Spec2021,
        )
        val tonal2025 = com.nl8526.opuix.theme.opuixMonetColors(
            seedColor = seed,
            darkTheme = false,
            paletteStyle = com.nl8526.opuix.theme.OpuixPaletteStyle.TonalSpot,
            colorSpec = com.nl8526.opuix.theme.OpuixColorSpec.Spec2025,
        )
        assertTrue(tonal2021.accent != tonal2025.accent, "Expected Spec2025 to differentiate accent from Spec2021")
        val mono = com.nl8526.opuix.theme.opuixMonetColors(
            seedColor = seed,
            darkTheme = false,
            paletteStyle = com.nl8526.opuix.theme.OpuixPaletteStyle.Monochrome,
        )
        assertTrue(kotlin.math.abs(mono.accent.red - mono.accent.green) < 0.01f)
        assertTrue(kotlin.math.abs(mono.accent.green - mono.accent.blue) < 0.01f)

        // All 5 AOSP transition styles produce valid transition frames
        assertEquals(5, com.nl8526.opuix.components.OpuixAospTransitionStyle.entries.size)
        for (style in com.nl8526.opuix.components.OpuixAospTransitionStyle.entries) {
            val pushMid = computePushFrame(0.5f, style)
            val popMid = computeButtonPopFrame(0.5f, style)
            val swipeMid = computePredictiveSwipeFrame(0.5f, 1f, style)
            assertTrue(pushMid.overScale in 0.5f..1.2f)
            assertTrue(popMid.overScale in 0.5f..1.2f)
            assertTrue(swipeMid.overScale in 0.5f..1.2f)
        }
    }

    @Test
    fun round17TextSelectIconAndPredictiveBackEventMatchSpec() {
        val textSelect = OpuixIcons.TextSelect
        assertEquals(20f, textSelect.viewportWidth)
        assertEquals(20f, textSelect.viewportHeight)
        assertTrue(textSelect.root.size > 0)
        assertTrue(
            OpuixIcons.AllCatalog.any { it.first == "text_select" },
            "Expected text_select in OpuixIcons.AllCatalog",
        )
        val backEvt = com.nl8526.opuix.platform.OpuixBackEvent(
            progress = 0.42f,
            swipeEdge = com.nl8526.opuix.platform.OpuixBackEvent.EDGE_RIGHT,
            touchY = 512f,
        )
        assertEquals(0.42f, backEvt.progress, 0.0001f)
        assertEquals(com.nl8526.opuix.platform.OpuixBackEvent.EDGE_RIGHT, backEvt.swipeEdge)
        assertEquals(512f, backEvt.touchY, 0.0001f)
    }
}
