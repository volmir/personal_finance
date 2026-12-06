package com.example.util

import com.example.util.localization.AppLanguage
import com.example.data.model.FireStatus
import com.example.data.model.CalculatedMetrics
import com.example.domain.model.AuditIndicatorStatus
import com.example.domain.FinancialMetricEvaluator
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.FormatStyle

sealed interface FireHeroDisplay {
    data class Numeric(
        val formattedYears: String,
        val suffix: String
    ) : FireHeroDisplay

    data class Message(
        val text: String,
        val isPositive: Boolean,
        val testTag: String
    ) : FireHeroDisplay
}

data class FireSimulationSummaryDisplay(
    val years: String,
    val age: String,
    val delta: String,
    val status: AuditIndicatorStatus
)

object Formatters {
    const val MAX_INPUT_VALUE: Double = 1e12

    // ¥ в списке валют означает только JPY
    fun currencyFractionDigits(symbol: String): Int = if (symbol == "¥") 0 else 2

    private fun decimalFormat(lang: AppLanguage, fractionDigits: Int): DecimalFormat {
        val symbols = DecimalFormatSymbols.getInstance(lang.locale).apply {
            // Keep the existing Russian display separator while taking decimal/grouping
            // conventions from the language locale.
            if (groupingSeparator.isWhitespace() || groupingSeparator == '\u00A0' || groupingSeparator == '\u202F') {
                groupingSeparator = ' '
            }
        }
        val pattern = if (fractionDigits == 0) "#,##0" else "#,##0.${"0".repeat(fractionDigits)}"
        return DecimalFormat(pattern, symbols).apply {
            minimumFractionDigits = fractionDigits
            maximumFractionDigits = fractionDigits
        }
    }

    fun formatMoney(amount: Double, currency: String = "$", lang: AppLanguage): String =
        formatMoney(amount, currency, lang, currencyFractionDigits(currency))

    fun formatMoneyEstimate(amount: Double, currency: String = "$", lang: AppLanguage): String =
        formatMoney(amount, currency, lang, 0)

    private fun formatMoney(amount: Double, currency: String, lang: AppLanguage, digits: Int): String {
        if (!amount.isFinite()) return com.example.util.localization.getAppStrings(lang).metricUnavailableValue
        val strings = com.example.util.localization.getAppStrings(lang)
        val bd = BigDecimal.valueOf(amount).setScale(digits, RoundingMode.HALF_UP)
        val isNegative = bd.signum() < 0
        val minusBeforeCurrency = lang != AppLanguage.RU && isNegative
        val df = decimalFormat(lang, digits).apply {
            roundingMode = RoundingMode.HALF_UP
        }
        val absAmount = bd.abs()
        // Keep the existing Double rendering at the currency's usual precision, including JPY.
        val number = if (digits == currencyFractionDigits(currency)) {
            df.format(absAmount.toDouble())
        } else {
            df.format(absAmount)
        }
        val formattedAmount = if (lang == AppLanguage.RU && isNegative) "-$number" else number
        // Preserve the existing suffix currency for positive DE/FR/IT/ES amounts.
        val currencyAtEnd = lang != AppLanguage.RU && lang != AppLanguage.EN && !minusBeforeCurrency
        return String.format(
            java.util.Locale.ROOT,
            strings.moneyFormat,
            if (currencyAtEnd) "" else currency,
            formattedAmount,
            if (minusBeforeCurrency) "-" else "",
            if (currencyAtEnd) "\u00A0$currency" else ""
        )
    }

    fun formatNumber(
        amount: Double,
        lang: AppLanguage,
        fractionDigits: Int = 2,
        roundingMode: RoundingMode = RoundingMode.HALF_EVEN
    ): String {
        if (!amount.isFinite()) return com.example.util.localization.getAppStrings(lang).metricUnavailableValue
        val clamped = amount.coerceIn(-MAX_INPUT_VALUE, MAX_INPUT_VALUE)
        val df = decimalFormat(lang, fractionDigits).apply { this.roundingMode = roundingMode }
        val bd = BigDecimal.valueOf(clamped).setScale(fractionDigits, roundingMode)
        return if (bd.signum() == 0) df.format(0.0) else df.format(clamped)
    }

    /** Дата хранится и редактируется в ISO, отображается на выбранном языке приложения. */
    fun formatDate(isoDate: String, lang: AppLanguage): String = try {
        LocalDate.parse(isoDate.trim()).format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(lang.locale)
        )
    } catch (_: DateTimeParseException) {
        com.example.util.localization.getAppStrings(lang).metricUnavailableValue
    }

    /** Округляет годы до десятых (HALF_EVEN), убирая незначащие нули и отрицательный ноль. */
    fun formatYears(years: Double, lang: AppLanguage): String {
        if (!years.isFinite()) return com.example.util.localization.getAppStrings(lang).metricUnavailableValue
        val rounded = roundYearsToTenth(years)
        return decimalFormat(lang, 1).apply {
            minimumFractionDigits = 0
            roundingMode = RoundingMode.HALF_EVEN
        }.format(
            if (rounded.signum() == 0) BigDecimal.ZERO else rounded
        )
    }

    private fun roundYearsToTenth(years: Double): BigDecimal =
        BigDecimal.valueOf(years).setScale(1, RoundingMode.HALF_EVEN)

    fun formatRawNumber(
        amount: Double,
        lang: AppLanguage = AppLanguage.RU,
        fractionDigits: Int = 2,
        roundingMode: RoundingMode = RoundingMode.HALF_EVEN
    ): String {
        if (amount == 0.0) return ""
        val clamped = amount.coerceIn(-MAX_INPUT_VALUE, MAX_INPUT_VALUE)
        val isInteger = clamped % 1.0 == 0.0 || Math.abs(clamped - Math.round(clamped)) < 1e-9
        if (isInteger) {
            return Math.round(clamped).toLong().toString()
        }
        val symbols = DecimalFormatSymbols.getInstance(lang.locale)
        val df = DecimalFormat("#.##", symbols).apply {
            isGroupingUsed = false
            minimumFractionDigits = 0
            maximumFractionDigits = fractionDigits
            this.roundingMode = roundingMode
        }
        return df.format(clamped)
    }

    fun formatPercent(value: Double, lang: AppLanguage): String {
        if (!value.isFinite()) return com.example.util.localization.getAppStrings(lang).metricUnavailableValue
        val df = decimalFormat(lang, 2)
        val bd = BigDecimal.valueOf(value).setScale(2, df.roundingMode)
        val formatted = if (bd.signum() == 0) df.format(0.0) else df.format(value)
        return "$formatted%"
    }

    fun formatRatio(value: Double, lang: AppLanguage): String {
        if (value.isInfinite()) return "—"
        if (!value.isFinite()) return com.example.util.localization.getAppStrings(lang).metricUnavailableValue
        val df = decimalFormat(lang, 2)
        val bd = BigDecimal.valueOf(value).setScale(2, df.roundingMode)
        return if (bd.signum() == 0) df.format(0.0) else df.format(value)
    }

    fun formatScore(value: Double, lang: AppLanguage): String {
        if (!value.isFinite()) return com.example.util.localization.getAppStrings(lang).metricUnavailableValue
        val df = decimalFormat(lang, 1)
        val bd = BigDecimal.valueOf(value).setScale(1, df.roundingMode)
        return if (bd.signum() == 0) df.format(0.0) else df.format(value)
    }

    /** В редакторе без группировки оба разделителя означают десятичную часть. */
    fun parseDecimalInput(input: String): Double =
        parseDouble(input.replace(',', '.'), AppLanguage.EN)

    fun parseDouble(input: String, lang: AppLanguage = AppLanguage.RU): Double {
        val trimmed = input.trim()
        if (trimmed.isEmpty() || trimmed == "-" || trimmed == "." || trimmed == "," || trimmed == "-." || trimmed == "-,") {
            return 0.0
        }

        val isNegative = trimmed.startsWith("-")
        val localDecimal = DecimalFormatSymbols.getInstance(lang.locale).decimalSeparator

        val hasLocalDecimal = trimmed.contains(localDecimal)
        val hasDot = trimmed.contains('.')

        val decimalChar: Char? = when {
            hasLocalDecimal -> localDecimal
            hasDot -> '.'
            else -> null
        }

        val parsed = if (decimalChar != null) {
            val parts = trimmed.split(decimalChar, limit = 2)
            val integerDigits = parts[0].filter { it.isDigit() }
            val fractionDigits = parts.getOrNull(1)?.filter { it.isDigit() } ?: ""
            val intPart = if (integerDigits.isEmpty()) "0" else integerDigits
            val raw = "${if (isNegative) "-" else ""}$intPart.$fractionDigits"
            raw.toDoubleOrNull() ?: 0.0
        } else {
            val digits = trimmed.filter { it.isDigit() }
            if (digits.isEmpty()) 0.0
            else {
                val raw = "${if (isNegative) "-" else ""}$digits"
                raw.toDoubleOrNull() ?: 0.0
            }
        }

        if (parsed.isNaN() || parsed.isInfinite()) return 0.0
        return parsed.coerceIn(-MAX_INPUT_VALUE, MAX_INPUT_VALUE)
    }

    /**
     * Возвращает грамматически корректную форму с неразрывным пробелом:
     * RU: 1 чекбокс, 2 чекбокса, 5 чекбоксов
     * EN: 1 checkbox, 2 checkboxes
     */
    fun formatCheckboxesCount(count: Int, lang: AppLanguage): String {
        val strings = com.example.util.localization.getAppStrings(lang)
        return strings.formatCount(count, strings.checkboxPluralForms)
    }

    /**
     * Формирует бейдж активных параметров симуляции в одну строку с неразрывными пробелами.
     */
    fun formatSimulationBadge(activeCount: Int, hasSliders: Boolean, lang: AppLanguage): String {
        val strings = com.example.util.localization.getAppStrings(lang)
        return when {
            activeCount > 0 && hasSliders -> "${formatCheckboxesCount(activeCount, lang)}\u00A0+\u00A0${strings.simulationBadgeSlidersSuffix}"
            activeCount > 0 -> formatCheckboxesCount(activeCount, lang)
            else -> strings.simulationBadgeOnlySliders
        }
    }

    fun isFireUnreachable(status: FireStatus): Boolean = status == FireStatus.UNREACHABLE

    fun formatFireTargetCapital(
        amount: Double,
        currency: String,
        status: FireStatus,
        lang: AppLanguage
    ): String {
        return when (status) {
            FireStatus.REACHED_NOW, FireStatus.REACHABLE -> formatMoneyEstimate(amount, currency, lang)
            else -> com.example.util.localization.getAppStrings(lang).metricUnavailableValue
        }
    }

    /**
     * Форматирует срок до пенсии в годах:
     * Если недостижимо -> «Недостижимо при текущих параметрах»
     * Иначе -> число лет без незначащих нулей
     */
    fun formatFireYearsToRetirement(
        yearsToRetirement: Double,
        status: FireStatus,
        lang: AppLanguage
    ): String {
        val strings = com.example.util.localization.getAppStrings(lang)
        return when (status) {
            FireStatus.INVALID_AGE -> strings.invalidBirthDateError
            FireStatus.UNREACHABLE -> strings.fireUnreachableText
            FireStatus.HORIZON_EXHAUSTED -> strings.fireHorizonExhaustedText
            FireStatus.REACHED_NOW -> strings.fireReachedBaseText
            FireStatus.REACHABLE -> if (isSubTenthPositiveYears(yearsToRetirement)) {
                strings.fireLessThanTenthYearText
            } else formatYears(yearsToRetirement, lang)
        }
    }

    /**
     * Проверяет, что положительный срок до FIRE округляется к 0,0 при точности 1 знак (HALF_EVEN).
     * Такие значения нельзя показывать как «0 лет» или как достигнутую цель.
     */
    fun isSubTenthPositiveYears(yearsToRetirement: Double): Boolean {
        if (!yearsToRetirement.isFinite() || yearsToRetirement <= 0.0) return false
        return roundYearsToTenth(yearsToRetirement).signum() == 0
    }

    /**
     * Форматирует отображение срока до FIRE в hero-карточке для подвкладок «FIRE» и «Симуляция».
     */
    fun formatFireHeroDisplay(
        yearsToRetirement: Double,
        status: FireStatus,
        isSimulationSubtab: Boolean,
        lang: AppLanguage
    ): FireHeroDisplay {
        val strings = com.example.util.localization.getAppStrings(lang)
        return when (status) {
            FireStatus.REACHED_NOW -> FireHeroDisplay.Message(
                text = if (isSimulationSubtab) strings.fireReachedSimulationText else strings.fireReachedBaseText,
                isPositive = true,
                testTag = "fire_reached_title"
            )
            FireStatus.UNREACHABLE -> FireHeroDisplay.Message(
                text = if (isSimulationSubtab) strings.fireUnreachableSimulationText else strings.fireUnreachableText,
                isPositive = false,
                testTag = "fire_unreachable_title"
            )
            FireStatus.HORIZON_EXHAUSTED -> FireHeroDisplay.Message(
                text = strings.fireHorizonExhaustedText,
                isPositive = false,
                testTag = "fire_unreachable_title"
            )
            FireStatus.INVALID_AGE -> FireHeroDisplay.Message(
                text = strings.invalidBirthDateError,
                isPositive = false,
                testTag = "fire_unreachable_title"
            )
            FireStatus.REACHABLE -> {
                if (isSubTenthPositiveYears(yearsToRetirement)) {
                    FireHeroDisplay.Message(
                        text = strings.fireLessThanTenthYearText,
                        isPositive = true,
                        testTag = "fire_sub_hundredth_title"
                    )
                } else {
                    FireHeroDisplay.Numeric(
                        formattedYears = formatFireYearsToRetirement(yearsToRetirement, status, lang),
                        suffix = strings.fireYearsSuffix(yearsToRetirement)
                    )
                }
            }
        }
    }

    /**
     * Форматирует возраст выхода на пенсию:
     * Если недостижимо -> «Недостижимо» (при compactUnreachable = true) или полное сообщение
     * Иначе -> возраст с суффиксом лет/yrs
     */
    fun formatFireRetirementAge(
        retirementAge: Double,
        status: FireStatus,
        lang: AppLanguage,
        compactUnreachable: Boolean = false
    ): String {
        val strings = com.example.util.localization.getAppStrings(lang)
        return when (status) {
            FireStatus.INVALID_AGE -> strings.invalidBirthDateError
            FireStatus.UNREACHABLE -> if (compactUnreachable) strings.fireUnreachableShortText else strings.fireUnreachableText
            FireStatus.HORIZON_EXHAUSTED -> strings.fireHorizonExhaustedText
            FireStatus.REACHED_NOW, FireStatus.REACHABLE -> strings.fireRetirementAgeValue(formatYears(retirementAge, lang))
        }
    }

    /** Сравнение для закреплённой панели; знак разницы — симуляция минус база. */
    fun formatFireSimulationComparison(
        base: CalculatedMetrics,
        simulated: CalculatedMetrics,
        activeChanges: Int,
        lang: AppLanguage
    ): FireSimulationSummaryDisplay {
        val strings = com.example.util.localization.getAppStrings(lang)
        val current = if (activeChanges > 0) simulated else base
        fun compact(value: Double): String = formatYears(value, lang)
        fun years(metrics: CalculatedMetrics): String = when (
            val display = formatFireHeroDisplay(metrics.yearsToRetirement, metrics.fireStatus, true, lang)
        ) {
            is FireHeroDisplay.Message -> display.text
            is FireHeroDisplay.Numeric -> if (metrics.yearsToRetirement.isFinite()) {
                "${compact(metrics.yearsToRetirement)} ${strings.fireYearsSuffix(metrics.yearsToRetirement)}"
            } else strings.metricUnavailableValue
        }
        fun age(metrics: CalculatedMetrics): String = when (metrics.fireStatus) {
            FireStatus.REACHABLE -> compact(metrics.retirementAge)
            else -> formatFireRetirementAge(metrics.retirementAge, metrics.fireStatus, lang, compactUnreachable = true)
        }
        val bothReachable = base.fireStatus == FireStatus.REACHABLE && current.fireStatus == FireStatus.REACHABLE
        val yearsText = if (activeChanges > 0 && (bothReachable || years(base) != years(current))) {
            // Единица срока нужна только после правого числового значения.
            val baseText = if (base.fireStatus == FireStatus.REACHABLE &&
                base.yearsToRetirement.isFinite() && !isSubTenthPositiveYears(base.yearsToRetirement)
            ) compact(base.yearsToRetirement) else years(base)
            "$baseText → ${years(current)}"
        } else years(current)
        val ageText = if (activeChanges > 0 && (bothReachable || age(base) != age(current))) {
            "${age(base)} → ${age(current)}"
        } else age(current)
        var status = FinancialMetricEvaluator.getFireTimeChangeStatus(null)
        val delta = when {
            activeChanges == 0 -> strings.fireSimNoChanges
            base.fireStatus != FireStatus.REACHABLE || current.fireStatus != FireStatus.REACHABLE ||
                !base.yearsToRetirement.isFinite() || !current.yearsToRetirement.isFinite() -> strings.metricUnavailableValue
            else -> {
                // Сравниваем округлённые до 0,1 года сроки, чтобы разница совпадала с колонкой сравнения и округлённый ноль не получал похвалу/критику.
                val difference = roundYearsToTenth(current.yearsToRetirement)
                    .subtract(roundYearsToTenth(base.yearsToRetirement))
                status = FinancialMetricEvaluator.getFireTimeChangeStatus(difference.toDouble())
                val sign = when (difference.signum()) {
                    -1 -> "↓ −"
                    1 -> "↑ +"
                    else -> ""
                }
                val magnitude = difference.abs().toDouble()
                "$sign${compact(magnitude)} ${strings.fireYearsSuffix(magnitude)}"
            }
        }
        return FireSimulationSummaryDisplay(yearsText, ageText, delta, status)
    }

    /**
     * Форматирует сводный текст симуляции:
     * Если симуляция недостижима -> «Недостижимо при текущих параметрах» (скрывая разницу в годах с базой)
     * Если база недостижима, но симуляция достижима -> скрывает разницу в годах с базой
     * Иначе -> показывает стандартную разницу в годах с базой
     */
    fun formatFireSimulationSummary(
        baseYearsToRetirement: Double,
        baseRetirementAge: Double,
        baseStatus: FireStatus,
        simulatedYearsToRetirement: Double,
        simulatedRetirementAge: Double,
        simulatedStatus: FireStatus,
        lang: AppLanguage
    ): String {
        val strings = com.example.util.localization.getAppStrings(lang)
        val isSimUnreachable = simulatedStatus == FireStatus.UNREACHABLE || simulatedStatus == FireStatus.HORIZON_EXHAUSTED
        val isBaseUnreachable = baseStatus == FireStatus.UNREACHABLE || baseStatus == FireStatus.HORIZON_EXHAUSTED

        return when {
            simulatedStatus == FireStatus.INVALID_AGE -> strings.invalidBirthDateError
            baseStatus == FireStatus.INVALID_AGE -> strings.invalidBirthDateError
            simulatedStatus == FireStatus.HORIZON_EXHAUSTED -> strings.fireHorizonExhaustedText
            isSimUnreachable -> strings.fireUnreachableText
            simulatedStatus == FireStatus.REACHED_NOW -> strings.fireReachedSimulationText
            isSubTenthPositiveYears(simulatedYearsToRetirement) -> strings.fireLessThanTenthYearText
            isBaseUnreachable -> strings.fireSimWithoutBase(
                formatYears(simulatedYearsToRetirement, lang),
                formatYears(simulatedRetirementAge, lang)
            )
            else -> {
                val yearsDiff = roundYearsToTenth(baseYearsToRetirement)
                    .subtract(roundYearsToTenth(simulatedYearsToRetirement))
                val diffMagnitude = yearsDiff.abs().toDouble()
                when {
                    yearsDiff.signum() > 0 -> strings.fireSimEarlier(
                        formatYears(diffMagnitude, lang),
                        formatYears(simulatedYearsToRetirement, lang),
                        formatYears(simulatedRetirementAge, lang)
                    )
                    yearsDiff.signum() < 0 -> strings.fireSimLater(
                        formatYears(diffMagnitude, lang),
                        formatYears(simulatedYearsToRetirement, lang),
                        formatYears(simulatedRetirementAge, lang)
                    )
                    else -> strings.fireSimSame(
                        formatYears(simulatedYearsToRetirement, lang)
                    )
                }
            }
        }
    }

    fun formatFireSimulationSummary(
        baseMetrics: com.example.data.model.CalculatedMetrics,
        simulatedMetrics: com.example.data.model.CalculatedMetrics,
        lang: AppLanguage
    ): String {
        return formatFireSimulationSummary(
            baseYearsToRetirement = baseMetrics.yearsToRetirement,
            baseRetirementAge = baseMetrics.retirementAge,
            baseStatus = baseMetrics.fireStatus,
            simulatedYearsToRetirement = simulatedMetrics.yearsToRetirement,
            simulatedRetirementAge = simulatedMetrics.retirementAge,
            simulatedStatus = simulatedMetrics.fireStatus,
            lang = lang
        )
    }
}
