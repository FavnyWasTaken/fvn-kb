package com.fvn.kb

enum class Kind {
    CHAR, TAB, BACKSPACE, CAPS, SHIFT, ENTER, SYM1, SYM2, ALPHA, NUMPAD, LANG, SPACE, LEFT, RIGHT
}

enum class Layer {
    RU, EN, SYM1, SYM2, NUM
}

class Key(
    val kind: Kind,
    val label: String = "",
    val hint: String = "",
    val weight: Float = 1f,
    val flex: Boolean = false,
    val enLabel: String? = null,
    val popup: List<String> = emptyList()
)

object Layouts {
    private fun c(label: String, hint: String = "") = Key(Kind.CHAR, label, hint)

    private fun f(kind: Kind) = Key(kind, flex = true)

    private fun w(kind: Kind, weight: Float) = Key(kind, weight = weight)

    private fun chars(text: String) = text.map { c(it.toString()) }

    private fun numbered(text: String) = text.mapIndexed { i, ch -> c(ch.toString(), ((i + 1) % 10).toString()) }

    private val bottom = listOf(
        w(Kind.SYM1, 1.8f),
        w(Kind.LANG, 1.3f),
        f(Kind.SPACE),
        w(Kind.LEFT, 1f),
        w(Kind.RIGHT, 1f),
        w(Kind.SYM1, 1.8f)
    )

    private val bottomSymbols = listOf(
        w(Kind.ALPHA, 1.8f),
        w(Kind.NUMPAD, 1.3f),
        f(Kind.SPACE),
        w(Kind.LEFT, 1f),
        w(Kind.RIGHT, 1f),
        w(Kind.ALPHA, 1.8f)
    )

    private val ru = listOf(
        listOf(
            f(Kind.TAB),
            c("й", "1"), c("ц", "2"), c("у", "3"), c("к", "4"),
            Key(Kind.CHAR, "е", "5", popup = listOf("ё", "е", "5")),
            c("н", "6"), c("г", "7"), c("ш", "8"), c("щ", "9"), c("з", "0"),
            c("х"), c("ъ"),
            f(Kind.BACKSPACE)
        ),
        listOf(w(Kind.CAPS, 1.6f)) + chars("фывапролджэ") + listOf(f(Kind.ENTER)),
        listOf(f(Kind.SHIFT)) + chars("ячсмитьбю,.") + listOf(f(Kind.SHIFT)),
        bottom
    )

    private val en = listOf(
        listOf(f(Kind.TAB)) + numbered("qwertyuiop") + listOf(f(Kind.BACKSPACE)),
        listOf(w(Kind.CAPS, 2.3f)) + chars("asdfghjkl") + listOf(f(Kind.ENTER)),
        listOf(f(Kind.SHIFT)) + chars("zxcvbnm,.") + listOf(f(Kind.SHIFT)),
        bottom
    )

    private val symbols1 = listOf(
        listOf(f(Kind.TAB)) + chars("1234567890") + listOf(f(Kind.BACKSPACE)),
        listOf(
            w(Kind.CAPS, 2.3f),
            c("@"), c("#"),
            Key(Kind.CHAR, "₽", enLabel = "\$"),
            c("_"), c("&"), c("-"), c("+"), c("("), c(")"),
            f(Kind.ENTER)
        ),
        listOf(w(Kind.SYM2, 1.8f)) + chars("*\"':;!?,./"),
        bottomSymbols
    )

    private val symbols2 = listOf(
        listOf(f(Kind.TAB)) + chars("~`|•√π÷×§∆") + listOf(f(Kind.BACKSPACE)),
        listOf(w(Kind.CAPS, 2.3f)) + chars("£€\$¢^°={}") + listOf(f(Kind.ENTER)),
        listOf(w(Kind.SYM1, 1.8f)) + chars("%©®™✓[]<>\\"),
        bottomSymbols
    )

    private val numpad = listOf(
        listOf(c("1"), c("2"), c("3"), c("+"), c("-")),
        listOf(c("4"), c("5"), c("6"), c("*"), c("/")),
        listOf(c("7"), c("8"), c("9"), c("="), Key(Kind.ALPHA)),
        listOf(c("."), c("0"), Key(Kind.BACKSPACE), Key(Kind.SPACE), Key(Kind.ENTER))
    )

    fun rows(layer: Layer): List<List<Key>> = when (layer) {
        Layer.RU -> ru
        Layer.EN -> en
        Layer.SYM1 -> symbols1
        Layer.SYM2 -> symbols2
        Layer.NUM -> numpad
    }
}
