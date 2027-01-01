@file:OptIn(ExperimentalComposeUiApi::class)

package io.github.t605.tipcalculator

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shown in a result box while the tip or the number of people is out of range. */
const val NO_VALUE = "—"

// Every control and result has the same name as the website's data-testid. testTagsAsResourceId
// makes the tag the element's resource-id, which is how Appium finds it on the phone.

@Composable
fun TipScreen(vm: TipViewModel, version: String, onShare: () -> Unit) {
    val result = calculate(vm.bill, vm.tip, vm.people)
    val codes = vm.currencies.map { it.code }
    val rates = vm.usableRates
    val format = formatOf(vm.currency, vm.currencies)
    fun show(value: Double?) = if (value == null) NO_VALUE else formatAmount(value, format)
    fun showConverted(value: Double?) =
        if (value == null || rates == null) NO_VALUE
        else formatAmount(convert(value, vm.currency, vm.convertTo, rates), formatOf(vm.convertTo, vm.currencies))

    Box(
        Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true }
            .background(Glass.Canvas)
            // Soft blue and violet glows in the top corners, as on the website.
            .drawBehind {
                fun glow(color: Color, centre: Offset, radius: Float) =
                    drawRect(Brush.radialGradient(listOf(color, Color.Transparent), center = centre, radius = radius))
                glow(Glass.Accent.copy(alpha = 0.12f), Offset(size.width * 0.1f, -size.height * 0.1f), 600.dp.toPx())
                glow(Glass.Violet.copy(alpha = 0.10f), Offset(size.width, 0f), 500.dp.toPx())
            }
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .testTag("screen")
                .padding(horizontal = 12.dp, vertical = 16.dp)
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Glass.Surface.copy(alpha = 0.85f))
                .border(1.dp, Glass.Border.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Header()

            Field("Bill") {
                InputBox {
                    Entry(vm.bill, vm::onBill, "bill-input", "0.00", KeyboardType.Decimal)
                    Picker(
                        selected = vm.currency,
                        options = codes.map { it to it },
                        tag = "currency-select",
                        onSelect = vm::onCurrency,
                    )
                }
            }

            val tipProblem = tipError(vm.tip)
            Field("Tip (0–$MAX_TIP_PERCENT%)") {
                InputBox(problem = tipProblem) {
                    Entry(vm.tip, vm::onTip, "tip-input", "0", KeyboardType.Decimal, tipProblem)
                    Unit_("%")
                }
                if (tipProblem != null) ErrorText(tipProblem, "tip-error")
            }

            Field("Tip amount") { ResultBox(show(result?.tipAmount), vm.currency, "tip-amount") }
            Field("Total") { ResultBox(show(result?.total), vm.currency, "total", strong = true) }

            Field("Convert to") {
                InputBox {
                    Picker(
                        selected = vm.convertTo,
                        options = listOf("" to "No conversion") + codes.filter { it != vm.currency }.map { it to it },
                        tag = "convert-select",
                        onSelect = vm::onConvertTo,
                        wide = true,
                    )
                }
            }

            if (vm.convertTo != "") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field("Total in ${vm.convertTo}") {
                        ResultBox(showConverted(result?.total), vm.convertTo, "converted-total", strong = true)
                    }
                    RatesNote(vm, rates)
                }
            }

            HorizontalDivider(color = Glass.Border.copy(alpha = 0.6f))

            Row(
                Modifier
                    .testTag("split-toggle")
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .clickable(onClickLabel = if (vm.splitOpen) "Close" else "Open") { vm.toggleSplit() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(if (vm.splitOpen) "▴" else "▾", color = Glass.Accent, fontSize = 18.sp)
                Text("Are you splitting the bill?", color = Glass.Text, fontWeight = FontWeight.SemiBold)
            }

            if (vm.splitOpen) {
                Column(Modifier.testTag("split-body"), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    val peopleProblem = peopleError(vm.people)
                    Field("Number of people ($MIN_PEOPLE–$MAX_PEOPLE)") {
                        InputBox(problem = peopleProblem) {
                            Entry(vm.people, vm::onPeople, "people-input", "1", KeyboardType.Number, peopleProblem)
                        }
                        if (peopleProblem != null) ErrorText(peopleProblem, "people-error")
                    }
                    Field("Tip per person") { ResultBox(show(result?.tipPerPerson), vm.currency, "tip-per-person") }
                    Field("Total per person") {
                        ResultBox(show(result?.totalPerPerson), vm.currency, "total-per-person", strong = true)
                        // 10.00 / 3 shows 3.33 each, which adds up to 9.99: say who pays the missing cent.
                        val rounding = result?.let { splitRounding(it.total, parsePeople(vm.people), format.decimals) }
                        if (rounding != null) {
                            val who = if (rounding.count == 1) "person pays" else "people pay"
                            Note("Rounded: ${rounding.count} $who ${show(rounding.amount)} ${vm.currency}", "split-rounding-note")
                        }
                    }
                    if (vm.convertTo != "") {
                        Field("Total per person in ${vm.convertTo}") {
                            ResultBox(showConverted(result?.totalPerPerson), vm.convertTo, "converted-per-person", strong = true)
                        }
                    }
                }
            }

            HorizontalDivider(color = Glass.Border.copy(alpha = 0.6f))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionButton(
                    "Share result",
                    "share-button",
                    Brush.horizontalGradient(listOf(Glass.AccentStrong, Glass.VioletStrong)),
                    onShare,
                    icon = { ShareIcon() },
                )
                ActionButton("Clear all changes", "clear-button", SolidColor(Glass.Elevated), vm::clear)
            }
            if (vm.shareNote != "") Note(vm.shareNote, "share-note", center = true)
            Text(
                "Version $version",
                Modifier.testTag("app-version").fillMaxWidth(),
                color = Glass.Muted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun Header() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // The owner's panda logo, shown unchanged on a dark backing.
        Box(
            Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black)
                .border(1.dp, Glass.Border.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                .padding(horizontal = 4.dp, vertical = 4.dp),
        ) {
            Image(
                painterResource(R.drawable.logo),
                contentDescription = "Panda logo",
                modifier = Modifier.testTag("logo").size(45.dp, 32.dp),
                contentScale = ContentScale.Fit,
            )
        }
        Text("Tip Calculator", Modifier.testTag("app-title"), color = Glass.Text, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Field(label: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = Glass.Soft, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        content()
    }
}

@Composable
private fun InputBox(problem: String? = null, content: @Composable RowScope.() -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(Glass.Sunken)
            .border(1.dp, if (problem != null) Glass.Danger else Glass.Border, shape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

private val NumberStyle = TextStyle(color = Glass.Text, fontSize = 18.sp, fontFamily = FontFamily.Monospace)

@Composable
private fun RowScope.Entry(
    value: String,
    onValue: (String) -> Unit,
    tag: String,
    placeholder: String,
    keyboard: KeyboardType,
    problem: String? = null,
) {
    BasicTextField(
        value = value,
        onValueChange = onValue,
        modifier = Modifier
            .testTag(tag)
            .weight(1f)
            .semantics { if (problem != null) error(problem) },
        textStyle = NumberStyle,
        singleLine = true,
        cursorBrush = SolidColor(Glass.Accent),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        decorationBox = { field ->
            Box(Modifier.heightIn(min = 44.dp), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) Text(placeholder, style = NumberStyle, color = Glass.Muted)
                field()
            }
        },
    )
}

@Composable
private fun Unit_(text: String) {
    Text(text, color = Glass.Accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
}

/** A drop-down list. `options` are value to shown text. */
@Composable
private fun RowScope.Picker(
    selected: String,
    options: List<Pair<String, String>>,
    tag: String,
    onSelect: (String) -> Unit,
    wide: Boolean = false,
) {
    var open by remember { mutableStateOf(false) }
    val shown = options.find { it.first == selected }?.second ?: selected
    Box(if (wide) Modifier.weight(1f) else Modifier) {
        Text(
            "$shown ▾",
            Modifier
                .testTag(tag)
                .then(if (wide) Modifier.fillMaxWidth() else Modifier)
                .clickable { open = true }
                .padding(vertical = 14.dp, horizontal = 4.dp),
            color = if (wide) Glass.Text else Glass.Accent,
            fontSize = if (wide) 16.sp else 14.sp,
            fontWeight = if (wide) FontWeight.Normal else FontWeight.SemiBold,
            maxLines = 1,
        )
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            // The menu is its own window, so the resource-id setting has to be repeated here.
            modifier = Modifier.semantics { testTagsAsResourceId = true },
        ) {
            options.forEach { (value, text) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = {
                        open = false
                        onSelect(value)
                    },
                    modifier = Modifier.testTag("$tag-option-${value.ifEmpty { "none" }}"),
                )
            }
        }
    }
}

@Composable
private fun ResultBox(value: String, currency: String, tag: String, strong: Boolean = false) {
    val shape = RoundedCornerShape(12.dp)
    val edge = if (strong) Glass.Accent.copy(alpha = 0.45f) else Glass.Border
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(if (strong) Glass.Accent.copy(alpha = 0.12f) else Glass.Sunken.copy(alpha = 0.6f))
            .drawBehind {
                // Results can't be edited: the plain ones have a dashed edge, as on the website.
                drawRoundRect(
                    color = edge,
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = if (strong) null else PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                    ),
                )
            }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            value,
            Modifier.testTag(tag).weight(1f),
            style = NumberStyle,
            color = if (strong) Glass.Text else Glass.AccentSoftText,
            fontWeight = if (strong) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Unit_(currency)
    }
}

@Composable
private fun ErrorText(text: String, tag: String) {
    Text(text, Modifier.testTag(tag), color = Glass.DangerSoft, fontSize = 14.sp, fontWeight = FontWeight.Medium)
}

@Composable
private fun Note(text: String, tag: String, center: Boolean = false, color: Color = Glass.Muted) {
    Text(
        text,
        Modifier.testTag(tag).then(if (center) Modifier.fillMaxWidth() else Modifier),
        color = color,
        fontSize = 13.sp,
        textAlign = if (center) TextAlign.Center else TextAlign.Start,
    )
}

@Composable
private fun RatesNote(vm: TipViewModel, rates: Rates?) {
    val status = vm.ratesState.status
    val text = when {
        status == RatesStatus.LOADING -> "Loading exchange rates…"
        status == RatesStatus.ERROR -> "Exchange rates are unavailable. Check the internet connection."
        rates != null -> {
            val rate = formatRate(rateBetween(vm.currency, vm.convertTo, rates), formatOf(vm.convertTo, vm.currencies))
            val saved = if (status == RatesStatus.SAVED) "offline, saved rates of " else "rates of "
            val source = if (rates.source == SOURCE_API) "Frankfurter via Tip Calculator API" else "Frankfurter"
            "1 ${vm.currency} = $rate ${vm.convertTo} · $saved${rates.date} ($source)"
        }
        else -> return
    }
    Note(text, "rates-note", color = if (status == RatesStatus.ERROR) Glass.DangerSoft else Glass.Muted)
    if (status == RatesStatus.ERROR) {
        Box(
            Modifier
                .testTag("rates-retry")
                .clip(RoundedCornerShape(12.dp))
                .background(Glass.Elevated)
                .border(1.dp, Glass.Border, RoundedCornerShape(12.dp))
                .clickable { vm.refreshRates() }
                .heightIn(min = 44.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text("Try again", color = Glass.Text, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun RowScope.ActionButton(
    text: String,
    tag: String,
    fill: Brush,
    onClick: () -> Unit,
    icon: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier
            .testTag(tag)
            .weight(1f)
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(fill)
            .border(1.dp, Glass.Border.copy(alpha = 0.6f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            icon?.invoke()
            Text(text, color = Glass.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        }
    }
}

/** Three dots joined by two lines, the same shape as the icon on the website's Share button. */
@Composable
private fun ShareIcon() {
    Canvas(Modifier.size(16.dp)) {
        val unit = size.width / 24f
        fun at(x: Float, y: Float) = Offset(x * unit, y * unit)
        for (dot in listOf(at(18f, 5f), at(6f, 12f), at(18f, 19f))) drawCircle(Glass.Text, 3 * unit, dot)
        drawLine(Glass.Text, at(8.6f, 10.5f), at(15.6f, 6.5f), strokeWidth = 2 * unit)
        drawLine(Glass.Text, at(8.6f, 13.5f), at(15.6f, 17.5f), strokeWidth = 2 * unit)
    }
}
