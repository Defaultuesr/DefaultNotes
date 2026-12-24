package com.defaultnotes.app.model

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sqrt

/**
 * Small, dependency-free spreadsheet formula evaluator for commonMain.
 * Supports: + - * /, parentheses, unary minus, cell refs (A1, $B$2),
 * ranges (A1:C5) inside functions, comparisons (>, >=, <, <=, =, <>, !=),
 * and SUM / AVERAGE / MIN / MAX / COUNT / COUNTA / IF / MEDIAN / PRODUCT / ABS / ROUND / SQRT / POWER.
 */
class FormulaException(val code: String) : Exception(code)

private sealed class Expr {
    data class Num(val value: Double) : Expr()
    data class Ref(val col: Int, val row: Int) : Expr()
    data class RangeRef(val c1: Int, val r1: Int, val c2: Int, val r2: Int) : Expr()
    data class Unary(val op: Char, val child: Expr) : Expr()
    data class Binary(val op: String, val left: Expr, val right: Expr) : Expr()
    data class Func(val name: String, val args: List<Expr>) : Expr()
}

private class Parser(private val input: String) {
    private var pos = 0

    fun parse(): Expr {
        val expr = parseComparison()
        skipSpaces()
        if (pos < input.length) throw FormulaException("#ERR!")
        return expr
    }

    private fun skipSpaces() {
        while (pos < input.length && input[pos].isWhitespace()) pos++
    }

    private fun peek(): Char? {
        skipSpaces()
        return input.getOrNull(pos)
    }

    private fun parseComparison(): Expr {
        var left = parseAddSub()
        while (true) {
            val ch = peek() ?: break
            if (ch != '>' && ch != '<' && ch != '=' && ch != '!') break
            pos++
            val op = when {
                ch == '!' && peek() == '=' -> { pos++; "!=" }
                ch == '<' && peek() == '>' -> { pos++; "<>" }
                (ch == '>' || ch == '<') && peek() == '=' -> { pos++; "${ch}=" }
                ch == '!' -> throw FormulaException("#ERR!")
                else -> ch.toString()
            }
            left = Expr.Binary(op, left, parseAddSub())
        }
        return left
    }

    private fun parseAddSub(): Expr {
        var left = parseMulDiv()
        while (true) {
            val ch = peek() ?: break
            if (ch != '+' && ch != '-') break
            pos++
            left = Expr.Binary(ch.toString(), left, parseMulDiv())
        }
        return left
    }

    private fun parseMulDiv(): Expr {
        var left = parseUnary()
        while (true) {
            val ch = peek() ?: break
            if (ch != '*' && ch != '/') break
            pos++
            left = Expr.Binary(ch.toString(), left, parseUnary())
        }
        return left
    }

    private fun parseUnary(): Expr {
        val ch = peek()
        if (ch == '-' || ch == '+') {
            pos++
            return Expr.Unary(ch, parseUnary())
        }
        return parsePrimary()
    }

    private fun parsePrimary(): Expr {
        val ch = peek() ?: throw FormulaException("#ERR!")
        if (ch == '(') {
            pos++
            val inner = parseAddSub()
            if (peek() != ')') throw FormulaException("#ERR!")
            pos++
            return inner
        }
        if (ch.isDigit() || ch == '.') return parseNumber()
        if (ch.isLetter() || ch == '$') {
            val token = readWordToken()
            val upper = token.uppercase()
            if (peek() == '(') {
                pos++
                val args = mutableListOf<Expr>()
                if (peek() != ')') {
                    while (true) {
                        args += parseComparison()
                        when (peek()) {
                            ',' -> pos++
                            ')' -> {
                                pos++
                                break
                            }
                            else -> throw FormulaException("#ERR!")
                        }
                    }
                } else {
                    pos++
                }
                return Expr.Func(upper, args)
            }
            val ref = parseCellRef(token) ?: throw FormulaException("#NAME?")
            if (peek() == ':') {
                pos++
                val endToken = readWordToken()
                val endRef = parseCellRef(endToken) ?: throw FormulaException("#REF!")
                return Expr.RangeRef(
                    minOf(ref.first, endRef.first),
                    minOf(ref.second, endRef.second),
                    maxOf(ref.first, endRef.first),
                    maxOf(ref.second, endRef.second),
                )
            }
            return Expr.Ref(ref.first, ref.second)
        }
        throw FormulaException("#ERR!")
    }

    private fun parseNumber(): Expr {
        skipSpaces()
        val start = pos
        while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) pos++
        if (pos < input.length && (input[pos] == 'e' || input[pos] == 'E')) {
            pos++
            if (pos < input.length && (input[pos] == '+' || input[pos] == '-')) pos++
            while (pos < input.length && input[pos].isDigit()) pos++
        }
        val value = input.substring(start, pos).toDoubleOrNull() ?: throw FormulaException("#ERR!")
        return Expr.Num(value)
    }

    private fun readWordToken(): String {
        skipSpaces()
        val builder = StringBuilder()
        while (pos < input.length) {
            val c = input[pos]
            if (c.isLetterOrDigit() || c == '_' || c == '$') {
                builder.append(c)
                pos++
            } else {
                break
            }
        }
        return builder.toString()
    }

    private fun parseCellRef(token: String): Pair<Int, Int>? {
        val clean = token.replace("$", "").uppercase()
        var i = 0
        var col = 0
        while (i < clean.length && clean[i] in 'A'..'Z') {
            col = col * 26 + (clean[i] - 'A' + 1)
            i++
        }
        if (i == 0 || i == clean.length) return null
        val row = clean.substring(i).toIntOrNull() ?: return null
        if (row < 1 || row > 1_048_576 || col < 1) return null
        return col - 1 to row - 1
    }
}

private class Evaluator(private val sheet: SheetData) {
    private val cache = mutableMapOf<Pair<Int, Int>, Double?>()
    private val visiting = mutableSetOf<Pair<Int, Int>>()

    fun evalFormula(formulaBody: String): String {
        return try {
            val value = evalNum(Parser(formulaBody).parse(), 0)
            if (value.isNaN() || value.isInfinite()) "#NUM!" else formatNumber(value)
        } catch (e: FormulaException) {
            e.code
        } catch (_: Throwable) {
            "#ERR!"
        }
    }

    private fun evalCellDouble(col: Int, row: Int, depth: Int): Double {
        if (col < 0 || row < 0) throw FormulaException("#REF!")
        val key = col to row
        if (key in cache) {
            val cached = cache[key]
            return cached ?: throw FormulaException("#VALUE!")
        }
        if (key in visiting || depth > 128) throw FormulaException("#CYCLE!")
        val raw = sheet.rows.getOrNull(row)?.getOrNull(col)?.trim().orEmpty()
        if (raw.isEmpty()) {
            cache[key] = 0.0
            return 0.0
        }
        if (raw.startsWith("=") && raw.length > 1) {
            visiting.add(key)
            try {
                val v = evalNum(Parser(raw.substring(1)).parse(), depth + 1)
                cache[key] = v
                return v
            } catch (e: FormulaException) {
                cache[key] = null
                throw e
            } finally {
                visiting.remove(key)
            }
        }
        val number = raw.toDoubleOrNull()
        if (number != null) {
            cache[key] = number
            return number
        }
        cache[key] = null
        throw FormulaException("#VALUE!")
    }

    private fun evalNum(expr: Expr, depth: Int): Double = when (expr) {
        is Expr.Num -> expr.value
        is Expr.Ref -> evalCellDouble(expr.col, expr.row, depth)
        is Expr.RangeRef -> throw FormulaException("#VALUE!")
        is Expr.Unary -> {
            val v = evalNum(expr.child, depth)
            if (expr.op == '-') -v else v
        }
        is Expr.Binary -> {
            val l = evalNum(expr.left, depth)
            val r = evalNum(expr.right, depth)
            when (expr.op) {
                "+" -> l + r
                "-" -> l - r
                "*" -> l * r
                "/" -> if (r == 0.0) throw FormulaException("#DIV/0!") else l / r
                ">" -> if (l > r) 1.0 else 0.0
                ">=" -> if (l >= r) 1.0 else 0.0
                "<" -> if (l < r) 1.0 else 0.0
                "<=" -> if (l <= r) 1.0 else 0.0
                "=" -> if (l == r) 1.0 else 0.0
                "!=", "<>" -> if (l != r) 1.0 else 0.0
                else -> throw FormulaException("#ERR!")
            }
        }
        is Expr.Func -> evalFunc(expr, depth)
    }

    private fun collectNumericValues(arg: Expr, depth: Int, skipText: Boolean): List<Double> = when (arg) {
        is Expr.RangeRef -> {
            val list = mutableListOf<Double>()
            for (r in arg.r1..arg.r2) {
                for (c in arg.c1..arg.c2) {
                    try {
                        list += evalCellDouble(c, r, depth + 1)
                    } catch (e: FormulaException) {
                        if (!skipText || e.code != "#VALUE!") throw e
                    }
                }
            }
            list
        }
        else -> listOf(evalNum(arg, depth))
    }

    private fun countNonEmpty(arg: Expr, depth: Int): Int = when (arg) {
        is Expr.RangeRef -> {
            var n = 0
            for (r in arg.r1..arg.r2) {
                for (c in arg.c1..arg.c2) {
                    val raw = sheet.rows.getOrNull(r)?.getOrNull(c).orEmpty()
                    if (raw.isNotBlank()) n++
                }
            }
            n
        }
        else -> { evalNum(arg, depth); 1 }
    }

    private fun evalFunc(func: Expr.Func, depth: Int): Double {
        if (depth > 64) throw FormulaException("#ERR!")
        if (func.name == "IF") {
            if (func.args.size !in 2..3) throw FormulaException("#ERR!")
            val cond = evalNum(func.args[0], depth)
            return when {
                cond != 0.0 -> evalNum(func.args[1], depth)
                func.args.size == 3 -> evalNum(func.args[2], depth)
                else -> 0.0
            }
        }
        val values = func.args.flatMap { collectNumericValues(it, depth, true) }
        return when (func.name) {
            "SUM" -> values.sum()
            "AVERAGE" -> if (values.isEmpty()) throw FormulaException("#DIV/0!") else values.sum() / values.size
            "MIN" -> if (values.isEmpty()) 0.0 else values.minOrNull()!!
            "MAX" -> if (values.isEmpty()) 0.0 else values.maxOrNull()!!
            "COUNT" -> values.size.toDouble()
            "COUNTA" -> func.args.sumOf { countNonEmpty(it, depth) }.toDouble()
            "PRODUCT" -> if (values.isEmpty()) 0.0 else values.fold(1.0) { acc, v -> acc * v }
            "MEDIAN" -> {
                if (values.isEmpty()) throw FormulaException("#NUM!")
                val sorted = values.sorted()
                val mid = sorted.size / 2
                if (sorted.size % 2 == 1) sorted[mid] else (sorted[mid - 1] + sorted[mid]) / 2.0
            }
            "ABS" -> abs(values.firstOrNull() ?: throw FormulaException("#ERR!"))
            "SQRT" -> {
                val v = values.firstOrNull() ?: throw FormulaException("#ERR!")
                if (v < 0.0) throw FormulaException("#NUM!") else sqrt(v)
            }
            "ROUND" -> {
                val v = values.firstOrNull() ?: throw FormulaException("#ERR!")
                val digits = values.getOrElse(1) { 0.0 }.toInt().coerceIn(-12, 12)
                val factor = 10.0.pow(digits)
                round(v * factor) / factor
            }
            "POWER", "POW" -> {
                if (values.size < 2) throw FormulaException("#ERR!")
                values[0].pow(values[1])
            }
            else -> throw FormulaException("#NAME?")
        }
    }
}

fun formatNumber(value: Double): String {
    val rounded = round(value * 1_000_000_000.0) / 1_000_000_000.0
    val clean = if (abs(rounded) < 1e-12) 0.0 else rounded
    if (abs(clean - floor(clean)) < 1e-9 && abs(clean) < 1e15) {
        return clean.toLong().toString()
    }
    return clean.toString()
}

/** Evaluates a single cell; non-formula text/numbers are returned unchanged. */
fun evaluateCellValue(sheet: SheetData, row: Int, col: Int): String {
    val raw = sheet.rows.getOrNull(row)?.getOrNull(col).orEmpty()
    if (!raw.trim().startsWith("=") || raw.trim().length < 2) return raw
    return Evaluator(sheet).evalFormula(raw.trim().substring(1))
}

/** Pre-evaluates every formula cell in a sheet; returns a sheet with display values only. */
fun evaluatedSheetValues(sheet: SheetData): SheetData {
    val evaluator = Evaluator(sheet)
    val rows = sheet.rows.mapIndexed { r, row ->
        row.mapIndexed { c, value ->
            if (value.trim().startsWith("=") && value.trim().length > 1) {
                try {
                    val result = evaluator.evalFormula(value.trim().substring(1))
                    result
                } catch (_: Throwable) {
                    "#ERR!"
                }
            } else {
                value
            }
        }
    }
    return sheet.copy(rows = rows)
}

/** Converts spreadsheet column index (0-based) to A, B, ..., AA. */
fun spreadsheetColumnName(index: Int): String {
    var value = index + 1
    val builder = StringBuilder()
    while (value > 0) {
        val remainder = (value - 1) % 26
        builder.append('A' + remainder)
        value = (value - 1) / 26
    }
    return builder.reverse().toString()
}

/** Standard RFC-4180 style CSV parser supporting quoted fields and embedded newlines. */
fun parseCsvText(text: String): List<List<String>> {
    val rows = mutableListOf<MutableList<String>>()
    var currentRow = mutableListOf<String>()
    val field = StringBuilder()
    var inQuotes = false
    var i = 0
    var sawAnyField = false

    fun endField() {
        currentRow.add(field.toString())
        field.setLength(0)
        sawAnyField = true
    }

    fun endRow() {
        endField()
        rows.add(currentRow)
        currentRow = mutableListOf()
        sawAnyField = false
    }

    while (i < text.length) {
        val ch = text[i]
        when {
            inQuotes -> {
                if (ch == '"') {
                    if (i + 1 < text.length && text[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    field.append(ch)
                }
            }
            ch == '"' && field.isEmpty() -> inQuotes = true
            ch == ',' -> endField()
            ch == '\n' -> endRow()
            ch == '\r' -> {
                if (i + 1 < text.length && text[i + 1] == '\n') i++
                endRow()
            }
            else -> {
                field.append(ch)
                sawAnyField = true
            }
        }
        i++
    }
    if (inQuotes || field.isNotEmpty() || currentRow.isNotEmpty() || sawAnyField) {
        endRow()
    }
    // Drop trailing completely blank rows
    return rows.dropLastWhile { row -> row.all { it.isBlank() } }
}


/** Aggregated numeric statistics across all non-empty cells (evaluates formulas). */
data class SheetSummary(
    val sum: String,
    val average: String,
    val count: Int,
    val min: String,
    val max: String,
)

fun summarizeSheetNumbers(sheet: SheetData): SheetSummary {
    val numbers = mutableListOf<Double>()
    for (r in sheet.rows.indices) {
        val row = sheet.rows[r]
        for (c in row.indices) {
            val raw = row[c]
            if (raw.isBlank()) continue
            val v = if (raw.trim().startsWith("=")) {
                evaluateCellValue(sheet, r, c).toDoubleOrNull()
            } else {
                raw.trim().toDoubleOrNull()
            }
            if (v != null && !v.isNaN() && !v.isInfinite()) numbers.add(v)
        }
    }
    if (numbers.isEmpty()) return SheetSummary("0", "0", 0, "0", "0")
    val sum = numbers.sum()
    return SheetSummary(
        sum = formatNumber(sum),
        average = formatNumber(sum / numbers.size),
        count = numbers.size,
        min = formatNumber(numbers.min()),
        max = formatNumber(numbers.max()),
    )
}
