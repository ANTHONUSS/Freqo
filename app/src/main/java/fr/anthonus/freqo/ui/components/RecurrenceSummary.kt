package fr.anthonus.freqo.ui.components

import fr.anthonus.freqo.data.model.Frequency
import fr.anthonus.freqo.data.model.RecurrenceRule

private val weekdayCodes = listOf("MO", "TU", "WE", "TH", "FR", "SA", "SU")
private val weekdayNames = listOf("lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche")
private val monthNames = listOf(
    "janvier", "février", "mars", "avril", "mai", "juin",
    "juillet", "août", "septembre", "octobre", "novembre", "décembre"
)

fun weekdayName(code: String): String = weekdayNames[weekdayCodes.indexOf(code)]

fun monthName(month: Int): String = monthNames[month - 1]

// Readable French sentence for a rule, e.g. "Tous les mois le 2e jeudi"
fun describeRecurrence(rule: RecurrenceRule): String {
    val n = rule.interval
    val every = when (rule.frequency) {
        Frequency.HOURLY -> if (n == 1) "Toutes les heures" else "Toutes les $n heures"
        Frequency.DAILY -> if (n == 1) "Tous les jours" else "Tous les $n jours"
        Frequency.WEEKLY -> if (n == 1) "Toutes les semaines" else "Toutes les $n semaines"
        Frequency.MONTHLY -> if (n == 1) "Tous les mois" else "Tous les $n mois"
        Frequency.YEARLY -> if (n == 1) "Tous les ans" else "Tous les $n ans"
    }

    val details = when (rule.frequency) {
        Frequency.WEEKLY -> rule.byDays
            .sortedBy { weekdayCodes.indexOf(it) }
            .map { weekdayName(it) }
            .takeIf { it.isNotEmpty() }
            ?.let { " le " + joinFrench(it) }

        Frequency.MONTHLY -> dayOfMonthText(rule)?.let { " $it" }

        // "le 11 décembre" but "le 2e jeudi de décembre"
        Frequency.YEARLY -> {
            val day = dayOfMonthText(rule)
            val month = rule.byMonth?.let { monthName(it) }
            if (day == null || month == null) null
            else if (rule.byMonthDay != null && rule.byMonthDay > 0) " $day $month"
            else " $day de $month"
        }

        Frequency.HOURLY, Frequency.DAILY -> null
    }

    return every + (details ?: "")
}

private fun dayOfMonthText(rule: RecurrenceRule): String? {
    rule.byMonthDay?.let { day ->
        return when (day) {
            -1 -> "le dernier jour"
            1 -> "le 1er"
            else -> "le $day"
        }
    }
    val code = rule.byDays.firstOrNull() ?: return null
    val ordinal = when (val n = code.dropLast(2).toInt()) {
        -1 -> "dernier"
        1 -> "1er"
        else -> "${n}e"
    }
    return "le $ordinal ${weekdayName(code.takeLast(2))}"
}

private fun joinFrench(items: List<String>): String =
    if (items.size < 2) items.joinToString("")
    else items.dropLast(1).joinToString(", ") + " et " + items.last()