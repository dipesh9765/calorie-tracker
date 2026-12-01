package com.calorietracker.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.ui.theme.Tiffin

private val PillShape = RoundedCornerShape(22.dp)

/** Minimum touch target used across the app. */
val TouchTarget = 44.dp

/** Page heading (display weight). */
@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
  Text(
    text = text,
    color = Tiffin.colors.ink,
    fontSize = 28.sp,
    lineHeight = 31.sp,
    fontWeight = FontWeight.Bold,
    modifier = modifier
  )
}

/** Section heading inside a screen. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
  Text(
    text = text,
    color = Tiffin.colors.ink,
    fontSize = 19.sp,
    lineHeight = 23.sp,
    fontWeight = FontWeight.SemiBold,
    modifier = modifier
  )
}

/** Quiet supporting text. */
@Composable
fun SubText(text: String, modifier: Modifier = Modifier, size: Int = 13) {
  Text(text = text, color = Tiffin.colors.ink2, fontSize = size.sp, modifier = modifier)
}

/** The one container style: a surface with a hairline border. */
@Composable
fun TiffinPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
  val c = Tiffin.colors
  val shape = RoundedCornerShape(18.dp)
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(c.surface, shape)
        .border(1.dp, c.line, shape)
        .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    content = content
  )
}

/** A hairline rule. */
@Composable
fun Rule(modifier: Modifier = Modifier) {
  Box(modifier.fillMaxWidth().heightIn(min = 1.dp).background(Tiffin.colors.line))
}

/** Pill button. [primary] uses the turmeric accent; otherwise a quiet outlined pill. */
@Composable
fun TiffinButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  primary: Boolean = false,
  enabled: Boolean = true
) {
  val c = Tiffin.colors
  Button(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier.heightIn(min = TouchTarget),
    shape = PillShape,
    colors =
      ButtonDefaults.buttonColors(
        containerColor = if (primary) c.accent else c.bg,
        contentColor = if (primary) c.onAccent else c.ink,
        disabledContainerColor = c.line,
        disabledContentColor = c.ink2
      ),
    border = if (primary) null else BorderStroke(1.dp, c.line),
    contentPadding = PaddingValues(horizontal = 16.dp)
  ) {
    Text(text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
  }
}

/** Outlined quick-reply pill; [selected] fills it so it can also act as a choice. */
@Composable
fun TiffinChip(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  selected: Boolean = false
) {
  val c = Tiffin.colors
  Button(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier.heightIn(min = TouchTarget),
    shape = PillShape,
    colors =
      ButtonDefaults.buttonColors(
        containerColor = if (selected) c.ink else c.bg,
        contentColor = if (selected) c.bg else c.ink,
        disabledContainerColor = c.bg,
        disabledContentColor = c.ink2
      ),
    border = BorderStroke(1.dp, if (enabled) c.ink2 else c.line),
    contentPadding = PaddingValues(horizontal = 14.dp)
  ) {
    Text(text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
  }
}

/** Segmented control: one pressed segment, filled with the ink colour. */
@Composable
fun TiffinSegmented(
  options: List<String>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  val c = Tiffin.colors
  val shape = RoundedCornerShape(22.dp)
  Row(
    modifier =
      modifier
        .background(c.surface, shape)
        .border(1.dp, c.line, shape)
        .padding(3.dp)
        .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(2.dp)
  ) {
    options.forEachIndexed { index, label ->
      val selected = index == selectedIndex
      Box(
        modifier =
          Modifier.heightIn(min = 38.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(if (selected) c.ink else c.surface)
            .clickable(role = Role.Tab) { onSelect(index) }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = label,
          color = if (selected) c.bg else c.ink2,
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold
        )
      }
    }
  }
}

/** Single-line or multi-line pill text field with a placeholder. */
@Composable
fun TiffinTextField(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
  singleLine: Boolean = true,
  maxLines: Int = if (singleLine) 1 else 4,
  shape: androidx.compose.ui.graphics.Shape = PillShape,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
  visualTransformation: VisualTransformation = VisualTransformation.None,
  isError: Boolean = false
) {
  val c = Tiffin.colors
  BasicTextField(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier.heightIn(min = TouchTarget),
    singleLine = singleLine,
    maxLines = maxLines,
    textStyle = TextStyle(color = c.ink, fontSize = 15.sp),
    cursorBrush = SolidColor(c.ink),
    keyboardOptions = keyboardOptions,
    keyboardActions = keyboardActions,
    visualTransformation = visualTransformation,
    decorationBox = { inner ->
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = TouchTarget)
            .background(c.surface, shape)
            .border(1.dp, if (isError) c.over else c.line, shape)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart
      ) {
        if (value.isEmpty()) {
          Text(placeholder, color = c.ink2, fontSize = 15.sp, maxLines = 1)
        }
        inner()
      }
    }
  )
}

/** A label above a pill field. */
@Composable
fun LabeledField(
  label: String,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(label, color = Tiffin.colors.ink2, fontSize = 13.5.sp)
    content()
  }
}

/** Label on the left, value on the right; used for targets and proposals. */
@Composable
fun KeyValueRow(label: String, value: String, modifier: Modifier = Modifier) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(label, color = Tiffin.colors.ink2, fontSize = 15.sp)
    Text(value, color = Tiffin.colors.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
  }
}

/** On/off switch in the accent colour. */
@Composable
fun TiffinSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
  val c = Tiffin.colors
  Switch(
    checked = checked,
    onCheckedChange = onCheckedChange,
    colors =
      SwitchDefaults.colors(
        checkedThumbColor = c.onAccent,
        checkedTrackColor = c.accent,
        checkedBorderColor = c.accent,
        uncheckedThumbColor = c.surface,
        uncheckedTrackColor = c.line,
        uncheckedBorderColor = c.line
      )
  )
}

/** A row of pills that scrolls sideways instead of wrapping. */
@Composable
fun PillRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
  Row(
    modifier = modifier.horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    content = content
  )
}

@Composable
fun HorizontalGap(width: Int) {
  Spacer(Modifier.width(width.dp))
}

/** Full-width screen padding used by the scrolling tabs. */
val ScreenPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 28.dp)

@Composable
fun FullWidthColumn(
  modifier: Modifier = Modifier,
  spacing: Int = 22,
  content: @Composable ColumnScope.() -> Unit
) {
  Column(
    modifier = modifier.fillMaxWidth().padding(ScreenPadding),
    verticalArrangement = Arrangement.spacedBy(spacing.dp),
    content = content
  )
}
