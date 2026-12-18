package com.fvn.kb

enum class Kind {
    CHAR, TAB, BACKSPACE, CAPS, SHIFT, ENTER, SYM1, SYM2, ALPHA, NUMPAD, LANG, SPACE, LEFT, RIGHT, SPACER
}

enum class Layer {
    RU, EN, SYM1, SYM2, NUM
}

class Key(
    val kind: Kind,
    val label: String = "",
    val hint: String = "",
    val weight: Float = 1f,
    val enLabel: String? = null,
    val popup: List<String> = emptyList()
)

object Layouts {
    private const val KR = 0.06944f
    private const val KE = 0.08065f

    private fun c(label: String, weight: Float, hint: String = "") = Key(Kind.CHAR, label, hint, weight)

    private fun k(kind: Kind, weight: Float) = Key(kind, weight = weight)

    private fun chars(text: String, weight: Float) = text.map { c(it.toString(), weight) }

    private fun numbered(text: String, weight: Float) =
        text.mapIndexed { i, ch -> c(ch.toString(), weight, ((i + 1) % 10).toString()) }

    private val bottom = listOf(
        k(Kind.SYM1, 0.1561f),
        k(Kind.LANG, 0.0808f),
        k(Kind.SPACE, 0.5259f),
        k(Kind.LEFT, 0.0780f),
        k(Kind.RIGHT, 0.0784f),
        k(Kind.SYM1, 0.0808f)
    )

    private val bottomSymbols = listOf(
        k(Kind.ALPHA, 0.1184f),
        k(Kind.NUMPAD, 0.1185f),
        k(Kind.SPACE, 0.5259f),
        k(Kind.LEFT, 0.0780f),
        k(Kind.RIGHT, 0.0784f),
        k(Kind.ALPHA, 0.0808f)
    )

    private val ru = listOf(
        listOf(
            k(Kind.TAB, 0.0833f),
            c("й", KR, "1"), c("ц", KR, "2"), c("у", KR, "3"), c("к", KR, "4"),
            Key(Kind.CHAR, "е", "5", KR, popup = listOf("ё", "е", "5")),
            c("н", KR, "6"), c("г", KR, "7"), c("ш", KR, "8"), c("щ", KR, "9"), c("з", KR, "0"),
            c("х", KR), c("ъ", KR),
            k(Kind.BACKSPACE, 0.0833f)
        ),
        listOf(k(Kind.CAPS, 0.1007f)) + chars("фывапролджэ", KR) + listOf(k(Kind.ENTER, 0.1354f)),
        listOf(k(Kind.SHIFT, 0.1354f)) + chars("ячсмитьбю,.", KR) + listOf(k(Kind.SHIFT, 0.1007f)),
        bottom
    )

    private val en = listOf(
        listOf(k(Kind.TAB, 0.0968f)) + numbered("qwertyuiop", KE) + listOf(k(Kind.BACKSPACE, 0.0968f)),
        listOf(k(Kind.CAPS, 0.1169f)) + chars("asdfghjkl", KE) + listOf(k(Kind.ENTER, 0.1573f)),
        listOf(k(Kind.SHIFT, 0.1573f)) + chars("zxcvbnm,.", KE) + listOf(k(Kind.SHIFT, 0.1169f)),
        bottom
    )

    private val symbols1 = listOf(
        listOf(k(Kind.TAB, 0.0968f)) + chars("1234567890", KE) + listOf(k(Kind.BACKSPACE, 0.0968f)),
        listOf(
            k(Kind.CAPS, 0.1169f),
            c("@", KE), c("#", KE),
            Key(Kind.CHAR, "₽", weight = KE, enLabel = "\$"),
            c("_", KE), c("&", KE), c("-", KE), c("+", KE), c("(", KE), c(")", KE),
            k(Kind.ENTER, 0.1573f)
        ),
        listOf(k(Kind.SYM2, 0.1573f)) + chars("*\"':;!?,./", KE) + listOf(k(Kind.SPACER, 0.0362f)),
        bottomSymbols
    )

    private val symbols2 = listOf(
        listOf(k(Kind.TAB, 0.0968f)) + chars("~`|•√π÷×§∆", KE) + listOf(k(Kind.BACKSPACE, 0.0968f)),
        listOf(k(Kind.CAPS, 0.1169f)) + chars("£€\$¢^°={}", KE) + listOf(k(Kind.ENTER, 0.1573f)),
        listOf(k(Kind.SYM1, 0.1573f)) + chars("%©®™✓[]<>\\", KE) + listOf(k(Kind.SPACER, 0.0362f)),
        bottomSymbols
    )

    private val numpad = listOf(
        listOf(c("1", 0.2f), c("2", 0.2f), c("3", 0.2f), c("+", 0.2f), c("-", 0.2f)),
        listOf(c("4", 0.2f), c("5", 0.2f), c("6", 0.2f), c("*", 0.2f), c("/", 0.2f)),
        listOf(c("7", 0.2f), c("8", 0.2f), c("9", 0.2f), c("=", 0.2f), k(Kind.ALPHA, 0.2f)),
        listOf(c(".", 0.2f), c("0", 0.2f), k(Kind.BACKSPACE, 0.2f), k(Kind.SPACE, 0.2f), k(Kind.ENTER, 0.2f))
    )

    fun rows(layer: Layer): List<List<Key>> = when (layer) {
        Layer.RU -> ru
        Layer.EN -> en
        Layer.SYM1 -> symbols1
        Layer.SYM2 -> symbols2
        Layer.NUM -> numpad
    }
}
