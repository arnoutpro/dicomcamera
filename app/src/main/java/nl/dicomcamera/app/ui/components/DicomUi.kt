package nl.dicomcamera.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import nl.dicomcamera.app.R
import nl.dicomcamera.app.ui.theme.DicomColors
import nl.dicomcamera.app.ui.theme.DicomShapes
import nl.dicomcamera.app.ui.theme.DicomType

@Composable
fun BrandLogo(
    modifier: Modifier = Modifier,
    showWordmark: Boolean = true,
) {
    if (!showWordmark) return
    Text(
        text = brandAnnotated(stringResource(R.string.brand_mark)),
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = DicomType.Brand,
            fontWeight = FontWeight.W700,
            color = DicomColors.Ink,
            letterSpacing = (-0.2).sp,
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** Wordmark with the ".pro" suffix in teal (flat, no gradient). */
private fun brandAnnotated(mark: String) = buildAnnotatedString {
    val i = mark.lastIndexOf('.')
    if (i <= 0) {
        append(mark)
    } else {
        append(mark.substring(0, i))
        withStyle(SpanStyle(color = DicomColors.Forest)) { append(mark.substring(i)) }
    }
}

@Composable
fun BrandProductLabel(
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(R.string.brand_product),
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = DicomType.Brand,
            fontWeight = FontWeight.Normal,
            color = DicomColors.Slate700,
            letterSpacing = 0.sp,
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.End,
    )
}

@Composable
fun BrandWordmark(
    modifier: Modifier = Modifier,
    size: Int = 18,
) {
    Text(
        text = stringResource(R.string.brand_mark),
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = DicomType.Brand,
            fontWeight = FontWeight.W700,
            fontSize = size.sp,
            color = DicomColors.Forest,
            letterSpacing = (-0.2).sp,
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun ScreenTitle(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        if (!subtitle.isNullOrBlank()) {
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DicomColors.Slate500,
) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        style = MaterialTheme.typography.labelMedium.copy(color = color),
    )
}

@Composable
fun SoftPanel(
    modifier: Modifier = Modifier,
    background: Color = DicomColors.Panel,
    border: Color = DicomColors.Hairline,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    shape: RoundedCornerShape = DicomShapes.Panel,
    content: @Composable ColumnScope.() -> Unit,
) {
    val flat = background == DicomColors.Panel
    if (flat) {
        // Plain section: no box, edge to edge, 1 px line on top.
        val line = border
        Column(
            modifier = modifier
                .fillMaxWidth()
                .drawBehind { drawRect(line, size = androidx.compose.ui.geometry.Size(size.width, 1.dp.toPx())) }
                .padding(top = 12.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape)
                .background(background)
                .border(1.dp, border, shape)
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

/**
 * Two-option mode switch (e.g. Worklist / Manual): flat underline tabs, 3 dp teal indicator.
 */
@Composable
fun SegmentedChoice(
    leftLabel: String,
    rightLabel: String,
    leftSelected: Boolean,
    onLeft: () -> Unit,
    onRight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(DicomColors.White),
    ) {
        SegmentCell(
            label = leftLabel,
            selected = leftSelected,
            onClick = onLeft,
            modifier = Modifier.weight(1f),
        )
        SegmentCell(
            label = rightLabel,
            selected = !leftSelected,
            onClick = onRight,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SegmentCell(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fg = if (selected) DicomColors.Ink else DicomColors.Slate700
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
            ),
            color = fg,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 13.dp, horizontal = 8.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(if (selected) DicomColors.Forest else DicomColors.Hairline),
        )
    }
}

@Composable
fun MetaChip(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = DicomColors.White,
    foreground: Color = DicomColors.Slate700,
    mono: Boolean = false,
) {
    Text(
        text = text,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        color = foreground,
        fontFamily = if (mono) DicomType.Mono else DicomType.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = if (mono) 11.sp else 10.sp,
        modifier = modifier
            .clip(DicomShapes.Chip)
            .background(background)
            .border(1.dp, DicomColors.Hairline, DicomShapes.Chip)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

@Composable
fun ForestButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = DicomColors.Forest,
    compact: Boolean = false,
) {
    val content = DicomColors.onColor(containerColor)
    val interaction = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier
            .then(if (compact) Modifier.height(40.dp) else Modifier),
        shape = DicomShapes.Chip,
        contentPadding = if (compact) {
            PaddingValues(horizontal = 16.dp, vertical = 0.dp)
        } else {
            PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = content,
            disabledContainerColor = containerColor.copy(alpha = 0.35f),
            disabledContentColor = content.copy(alpha = 0.7f),
        ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                color = content,
                letterSpacing = 0.4.sp,
            ),
            maxLines = 1,
        )
    }
}

@Composable
fun QuietOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier,
        shape = DicomShapes.Chip,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = DicomColors.Forest,
            disabledContentColor = DicomColors.Forest.copy(alpha = 0.4f),
        ),
        border = BorderStroke(2.dp, DicomColors.Forest),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                color = DicomColors.Forest,
                letterSpacing = 0.3.sp,
            ),
        )
    }
}

@Composable
fun QuietTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = DicomColors.ForestMid,
    enabled: Boolean = true,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        shape = DicomShapes.Chip,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(color = color, letterSpacing = 0.2.sp),
        )
    }
}

@Composable
fun ActionPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = DicomColors.Forest,
    filled: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    val bg = if (filled) tint else DicomColors.White
    val content = if (filled) DicomColors.onColor(tint) else tint
    val border = tint
    Row(
        modifier = modifier
            .clip(DicomShapes.Chip)
            .background(bg)
            .border(1.dp, border, DicomShapes.Chip)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(15.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = content,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.2.sp,
            ),
            maxLines = 1,
        )
    }
}

@Composable
fun StatusBanner(
    text: String,
    modifier: Modifier = Modifier,
    tone: StatusTone = StatusTone.Info,
) {
    val (bg, fg, border) = when (tone) {
        StatusTone.Info -> Triple(DicomColors.Forest, DicomColors.OnFill, DicomColors.Forest)
        StatusTone.Warn -> Triple(DicomColors.Amber, DicomColors.AmberInk, DicomColors.Amber)
        StatusTone.Error -> Triple(DicomColors.Rose, DicomColors.OnFill, DicomColors.Rose)
        StatusTone.Success -> Triple(DicomColors.Forest, DicomColors.OnFill, DicomColors.Forest)
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(
            color = fg,
            fontWeight = FontWeight.SemiBold,
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(DicomShapes.Control)
            .background(bg)
            .border(1.dp, border, DicomShapes.Control)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    )
}

enum class StatusTone { Info, Warn, Error, Success }

@Composable
fun ResultRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(DicomShapes.Panel)
            .background(DicomColors.Panel)
            .border(1.dp, DicomColors.Hairline, DicomShapes.Panel)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        trailing?.invoke(this)
    }
}

@Composable
fun DicomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        trailingIcon = trailingIcon,
        label = {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = DicomColors.Slate500,
                    letterSpacing = 0.4.sp,
                ),
            )
        },
        modifier = modifier.fillMaxWidth(),
        singleLine = singleLine,
        enabled = enabled,
        visualTransformation = visualTransformation,
        shape = DicomShapes.Control,
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DicomColors.Forest,
            unfocusedBorderColor = DicomColors.Slate700,
            focusedContainerColor = DicomColors.White,
            unfocusedContainerColor = DicomColors.White,
            cursorColor = DicomColors.Forest,
            focusedLabelColor = DicomColors.ForestMid,
            unfocusedLabelColor = DicomColors.Slate500,
            focusedTextColor = DicomColors.Ink,
            unfocusedTextColor = DicomColors.Ink,
        ),
    )
}

@Composable
fun LabUseBanner(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.lab_use_banner),
        style = MaterialTheme.typography.labelMedium.copy(
            color = DicomColors.AmberInk,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.15.sp,
            textAlign = TextAlign.Center,
        ),
        modifier = modifier
            .fillMaxWidth()
            .background(DicomColors.Amber)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
    )
}

@Composable
fun ChromeTopBar(
    /**
     * When true (main tabs), show brand logo only — bottom nav already names the screen.
     * When false (nested flows), show optional back + a single title.
     */
    branded: Boolean,
    title: String = "",
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    showLabBanner: Boolean = true,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DicomColors.Chrome)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (branded) {
                BrandLogo()
                BrandProductLabel(modifier = Modifier.weight(1f))
                actions()
            } else {
                if (navigationIcon != null) {
                    navigationIcon()
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = DicomColors.Ink,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                actions()
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(DicomColors.Hairline))
        if (showLabBanner) {
            LabUseBanner()
        }
    }
}

enum class MainTab {
    Worklist,
    Archive,
    Settings,
}

@Composable
fun ChromeBottomBar(
    selected: MainTab,
    onSelect: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(DicomColors.Chrome)
            .border(BorderStroke(1.dp, DicomColors.Hairline))
            .windowInsetsPadding(WindowInsets.navigationBars),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BottomTabItem(
            label = "Worklist",
            selected = selected == MainTab.Worklist,
            icon = Icons.AutoMirrored.Filled.ViewList,
            onClick = { onSelect(MainTab.Worklist) },
            modifier = Modifier.weight(1f),
        )
        BottomTabItem(
            label = "Archive",
            selected = selected == MainTab.Archive,
            icon = Icons.Default.FolderOpen,
            onClick = { onSelect(MainTab.Archive) },
            modifier = Modifier.weight(1f),
        )
        BottomTabItem(
            label = "Settings",
            selected = selected == MainTab.Settings,
            icon = Icons.Default.Settings,
            onClick = { onSelect(MainTab.Settings) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun BottomTabItem(
    label: String,
    selected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fg = if (selected) DicomColors.Forest else DicomColors.Slate700
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        // 3 dp teal indicator on the top edge marks the selected tab.
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(3.dp)
                .background(if (selected) DicomColors.Forest else Color.Transparent),
        )
        Spacer(Modifier.height(5.dp))
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = fg,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = fg,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(Modifier.height(8.dp))
    }
}

/**
 * Equal-width flat choice row (e.g. System / Light / Dark): selected option is a solid
 * [DicomColors.Forest] block, the others are outlined.
 */
@Composable
fun ChoiceRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                ),
                color = if (selected) DicomColors.OnFill else DicomColors.Ink,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .background(if (selected) DicomColors.Forest else DicomColors.White)
                    .border(
                        1.dp,
                        if (selected) DicomColors.Forest else DicomColors.Hairline,
                    )
                    .clickable { onSelect(index) }
                    .padding(vertical = 13.dp),
            )
        }
    }
}
