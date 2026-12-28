package com.haku.app.data

/**
 * Normalized stroke-order guide paths in a 0f..1f coordinate square for every Hiragana and Katakana.
 * Used to display numbered start indicators and animated stroke-order demonstrations on the S Pen canvas.
 */
object KanaStrokeGuides {

    private fun s(vararg coords: Pair<Float, Float>): GuideStroke =
        GuideStroke(coords.map { (x, y) -> StrokePoint(x, y) })

    private val dakutenStrokes: List<GuideStroke> = listOf(
        s(0.75f to 0.16f, 0.81f to 0.25f),
        s(0.84f to 0.13f, 0.90f to 0.22f)
    )

    private val handakutenStrokes: List<GuideStroke> = listOf(
        s(
            0.84f to 0.13f,
            0.90f to 0.17f,
            0.89f to 0.24f,
            0.82f to 0.26f,
            0.77f to 0.21f,
            0.79f to 0.14f,
            0.84f to 0.13f
        )
    )

    fun withDakuten(baseSymbol: String): List<GuideStroke> =
        strokesFor(baseSymbol) + dakutenStrokes

    fun withHandakuten(baseSymbol: String): List<GuideStroke> =
        strokesFor(baseSymbol) + handakutenStrokes

    fun strokesFor(symbol: String): List<GuideStroke> =
        hiraganaStrokes[symbol]
            ?: katakanaStrokes[symbol]
            ?: listOf(s(0.25f to 0.5f, 0.75f to 0.5f))

    val hiraganaStrokes: Map<String, List<GuideStroke>> = mapOf(
        // あ행
        "あ" to listOf(
            s(0.24f to 0.30f, 0.50f to 0.28f, 0.74f to 0.25f),
            s(0.49f to 0.16f, 0.45f to 0.46f, 0.47f to 0.78f),
            s(0.66f to 0.42f, 0.55f to 0.64f, 0.35f to 0.76f, 0.23f to 0.68f, 0.30f to 0.51f, 0.52f to 0.44f, 0.74f to 0.52f, 0.76f to 0.71f, 0.56f to 0.84f)
        ),
        "い" to listOf(
            s(0.27f to 0.24f, 0.25f to 0.52f, 0.31f to 0.74f, 0.42f to 0.65f),
            s(0.64f to 0.28f, 0.74f to 0.46f, 0.77f to 0.68f)
        ),
        "う" to listOf(
            s(0.41f to 0.18f, 0.58f to 0.25f),
            s(0.32f to 0.46f, 0.54f to 0.38f, 0.71f to 0.48f, 0.68f to 0.69f, 0.46f to 0.84f)
        ),
        "え" to listOf(
            s(0.40f to 0.18f, 0.58f to 0.25f),
            s(0.27f to 0.44f, 0.66f to 0.39f, 0.46f to 0.58f, 0.26f to 0.78f, 0.48f to 0.63f, 0.58f to 0.78f, 0.77f to 0.77f)
        ),
        "お" to listOf(
            s(0.23f to 0.34f, 0.55f to 0.31f),
            s(0.42f to 0.17f, 0.42f to 0.75f, 0.28f to 0.79f, 0.25f to 0.66f, 0.45f to 0.54f, 0.68f to 0.56f, 0.74f to 0.72f, 0.59f to 0.83f),
            s(0.68f to 0.25f, 0.79f to 0.35f)
        ),

        // か행
        "か" to listOf(
            s(0.22f to 0.43f, 0.50f to 0.38f, 0.55f to 0.58f, 0.47f to 0.79f, 0.39f to 0.72f),
            s(0.42f to 0.19f, 0.35f to 0.52f, 0.25f to 0.79f),
            s(0.67f to 0.33f, 0.78f to 0.48f, 0.80f to 0.58f)
        ),
        "き" to listOf(
            s(0.27f to 0.31f, 0.68f to 0.25f),
            s(0.25f to 0.48f, 0.72f to 0.41f),
            s(0.44f to 0.16f, 0.54f to 0.45f, 0.64f to 0.65f),
            s(0.32f to 0.68f, 0.42f to 0.81f, 0.63f to 0.81f)
        ),
        "く" to listOf(
            s(0.62f to 0.18f, 0.34f to 0.48f, 0.64f to 0.83f)
        ),
        "け" to listOf(
            s(0.28f to 0.21f, 0.24f to 0.52f, 0.28f to 0.78f, 0.36f to 0.68f),
            s(0.48f to 0.38f, 0.78f to 0.35f),
            s(0.65f to 0.19f, 0.65f to 0.56f, 0.54f to 0.82f)
        ),
        "こ" to listOf(
            s(0.30f to 0.29f, 0.52f to 0.27f, 0.68f to 0.32f),
            s(0.27f to 0.64f, 0.35f to 0.76f, 0.56f to 0.78f, 0.74f to 0.75f)
        ),

        // さ행
        "さ" to listOf(
            s(0.25f to 0.36f, 0.72f to 0.29f),
            s(0.45f to 0.17f, 0.55f to 0.44f, 0.66f to 0.63f),
            s(0.31f to 0.66f, 0.40f to 0.80f, 0.64f to 0.81f)
        ),
        "し" to listOf(
            s(0.35f to 0.18f, 0.34f to 0.62f, 0.43f to 0.79f, 0.64f to 0.77f, 0.76f to 0.64f)
        ),
        "す" to listOf(
            s(0.21f to 0.32f, 0.78f to 0.28f),
            s(0.57f to 0.16f, 0.57f to 0.54f, 0.45f to 0.62f, 0.38f to 0.52f, 0.48f to 0.42f, 0.58f to 0.52f, 0.56f to 0.72f, 0.42f to 0.85f)
        ),
        "せ" to listOf(
            s(0.20f to 0.46f, 0.80f to 0.40f),
            s(0.64f to 0.20f, 0.63f to 0.52f, 0.55f to 0.59f),
            s(0.38f to 0.24f, 0.38f to 0.68f, 0.48f to 0.79f, 0.72f to 0.78f)
        ),
        "そ" to listOf(
            s(0.33f to 0.22f, 0.64f to 0.20f, 0.30f to 0.49f, 0.72f to 0.44f, 0.49f to 0.58f, 0.44f to 0.72f, 0.56f to 0.82f, 0.70f to 0.81f)
        ),

        // た행
        "た" to listOf(
            s(0.22f to 0.32f, 0.56f to 0.28f),
            s(0.41f to 0.17f, 0.33f to 0.54f, 0.25f to 0.81f),
            s(0.54f to 0.48f, 0.75f to 0.45f),
            s(0.52f to 0.71f, 0.62f to 0.79f, 0.78f to 0.78f)
        ),
        "ち" to listOf(
            s(0.26f to 0.32f, 0.71f to 0.27f),
            s(0.46f to 0.17f, 0.38f to 0.55f, 0.57f to 0.48f, 0.74f to 0.58f, 0.70f to 0.74f, 0.45f to 0.84f)
        ),
        "つ" to listOf(
            s(0.22f to 0.44f, 0.48f to 0.32f, 0.74f to 0.39f, 0.76f to 0.61f, 0.56f to 0.77f, 0.36f to 0.81f)
        ),
        "て" to listOf(
            s(0.22f to 0.30f, 0.74f to 0.25f, 0.50f to 0.45f, 0.44f to 0.64f, 0.54f to 0.79f, 0.71f to 0.81f)
        ),
        "と" to listOf(
            s(0.38f to 0.19f, 0.44f to 0.48f),
            s(0.71f to 0.36f, 0.42f to 0.53f, 0.34f to 0.69f, 0.45f to 0.80f, 0.73f to 0.79f)
        ),

        // な행
        "な" to listOf(
            s(0.22f to 0.32f, 0.54f to 0.28f),
            s(0.40f to 0.17f, 0.32f to 0.50f, 0.23f to 0.68f),
            s(0.64f to 0.30f, 0.78f to 0.40f),
            s(0.60f to 0.48f, 0.60f to 0.76f, 0.44f to 0.82f, 0.36f to 0.73f, 0.47f to 0.65f, 0.67f to 0.72f, 0.78f to 0.78f)
        ),
        "に" to listOf(
            s(0.28f to 0.21f, 0.24f to 0.54f, 0.28f to 0.79f, 0.35f to 0.68f),
            s(0.49f to 0.35f, 0.75f to 0.33f),
            s(0.48f to 0.66f, 0.57f to 0.77f, 0.77f to 0.76f)
        ),
        "ぬ" to listOf(
            s(0.32f to 0.24f, 0.36f to 0.52f, 0.46f to 0.72f),
            s(0.59f to 0.22f, 0.47f to 0.56f, 0.30f to 0.75f, 0.21f to 0.65f, 0.33f to 0.44f, 0.58f to 0.37f, 0.77f to 0.48f, 0.76f to 0.72f, 0.62f to 0.78f, 0.56f to 0.69f, 0.68f to 0.65f, 0.82f to 0.76f)
        ),
        "ね" to listOf(
            s(0.33f to 0.17f, 0.33f to 0.83f),
            s(0.21f to 0.38f, 0.41f to 0.34f, 0.22f to 0.64f, 0.52f to 0.37f, 0.74f to 0.45f, 0.76f to 0.70f, 0.62f to 0.79f, 0.55f to 0.70f, 0.66f to 0.65f, 0.81f to 0.76f)
        ),
        "の" to listOf(
            s(0.52f to 0.27f, 0.45f to 0.56f, 0.31f to 0.72f, 0.22f to 0.60f, 0.31f to 0.36f, 0.55f to 0.27f, 0.76f to 0.40f, 0.77f to 0.66f, 0.56f to 0.82f)
        ),

        // は행
        "は" to listOf(
            s(0.26f to 0.21f, 0.23f to 0.54f, 0.27f to 0.79f, 0.34f to 0.68f),
            s(0.47f to 0.36f, 0.77f to 0.33f),
            s(0.65f to 0.19f, 0.65f to 0.75f, 0.51f to 0.81f, 0.45f to 0.71f, 0.56f to 0.65f, 0.74f to 0.73f, 0.80f to 0.77f)
        ),
        "ひ" to listOf(
            s(0.22f to 0.32f, 0.39f to 0.26f, 0.29f to 0.54f, 0.33f to 0.76f, 0.52f to 0.80f, 0.68f to 0.66f, 0.69f to 0.32f, 0.79f to 0.48f)
        ),
        "ふ" to listOf(
            s(0.44f to 0.18f, 0.56f to 0.25f),
            s(0.45f to 0.40f, 0.58f to 0.55f, 0.55f to 0.76f, 0.42f to 0.74f),
            s(0.24f to 0.58f, 0.23f to 0.74f),
            s(0.70f to 0.52f, 0.80f to 0.65f)
        ),
        "へ" to listOf(
            s(0.18f to 0.58f, 0.37f to 0.36f, 0.58f to 0.58f, 0.83f to 0.74f)
        ),
        "ほ" to listOf(
            s(0.25f to 0.21f, 0.22f to 0.54f, 0.26f to 0.79f, 0.33f to 0.68f),
            s(0.46f to 0.28f, 0.76f to 0.25f),
            s(0.46f to 0.45f, 0.76f to 0.42f),
            s(0.63f to 0.28f, 0.63f to 0.76f, 0.49f to 0.81f, 0.44f to 0.71f, 0.55f to 0.65f, 0.74f to 0.73f, 0.80f to 0.77f)
        ),

        // ま행
        "ま" to listOf(
            s(0.26f to 0.30f, 0.74f to 0.27f),
            s(0.28f to 0.49f, 0.71f to 0.46f),
            s(0.52f to 0.16f, 0.52f to 0.76f, 0.36f to 0.82f, 0.31f to 0.72f, 0.44f to 0.66f, 0.66f to 0.72f, 0.76f to 0.78f)
        ),
        "み" to listOf(
            s(0.28f to 0.27f, 0.51f to 0.24f, 0.39f to 0.58f, 0.27f to 0.74f, 0.21f to 0.63f, 0.37f to 0.54f, 0.64f to 0.56f, 0.81f to 0.66f),
            s(0.72f to 0.42f, 0.67f to 0.66f, 0.56f to 0.84f)
        ),
        "む" to listOf(
            s(0.23f to 0.34f, 0.54f to 0.31f),
            s(0.40f to 0.18f, 0.39f to 0.61f, 0.27f to 0.66f, 0.25f to 0.55f, 0.38f to 0.50f, 0.37f to 0.77f, 0.54f to 0.82f, 0.75f to 0.78f, 0.77f to 0.64f),
            s(0.68f to 0.28f, 0.80f to 0.40f)
        ),
        "め" to listOf(
            s(0.32f to 0.25f, 0.36f to 0.53f, 0.47f to 0.73f),
            s(0.60f to 0.22f, 0.48f to 0.56f, 0.30f to 0.75f, 0.22f to 0.65f, 0.35f to 0.43f, 0.60f to 0.38f, 0.78f to 0.52f, 0.75f to 0.74f, 0.56f to 0.83f)
        ),
        "も" to listOf(
            s(0.49f to 0.17f, 0.41f to 0.60f, 0.45f to 0.79f, 0.64f to 0.81f, 0.74f to 0.66f),
            s(0.26f to 0.35f, 0.64f to 0.33f),
            s(0.24f to 0.53f, 0.63f to 0.51f)
        ),

        // や행
        "や" to listOf(
            s(0.22f to 0.48f, 0.52f to 0.33f, 0.75f to 0.37f, 0.77f to 0.55f, 0.62f to 0.64f),
            s(0.51f to 0.18f, 0.61f to 0.29f),
            s(0.34f to 0.24f, 0.45f to 0.56f, 0.56f to 0.83f)
        ),
        "ゆ" to listOf(
            s(0.26f to 0.26f, 0.25f to 0.74f, 0.39f to 0.46f, 0.62f to 0.37f, 0.79f to 0.49f, 0.75f to 0.70f, 0.56f to 0.77f),
            s(0.58f to 0.19f, 0.59f to 0.62f, 0.50f to 0.85f)
        ),
        "よ" to listOf(
            s(0.52f to 0.35f, 0.75f to 0.33f),
            s(0.51f to 0.18f, 0.52f to 0.75f, 0.36f to 0.81f, 0.28f to 0.71f, 0.42f to 0.63f, 0.66f to 0.70f, 0.77f to 0.78f)
        ),

        // ら행
        "ら" to listOf(
            s(0.41f to 0.18f, 0.59f to 0.26f),
            s(0.35f to 0.34f, 0.32f to 0.58f, 0.53f to 0.47f, 0.73f to 0.56f, 0.70f to 0.74f, 0.45f to 0.84f)
        ),
        "り" to listOf(
            s(0.34f to 0.21f, 0.31f to 0.52f, 0.38f to 0.63f),
            s(0.65f to 0.20f, 0.67f to 0.56f, 0.55f to 0.83f)
        ),
        "る" to listOf(
            s(0.31f to 0.22f, 0.63f to 0.20f, 0.31f to 0.54f, 0.55f to 0.47f, 0.76f to 0.59f, 0.72f to 0.78f, 0.52f to 0.83f, 0.44f to 0.74f, 0.54f to 0.67f, 0.64f to 0.76f)
        ),
        "れ" to listOf(
            s(0.34f to 0.17f, 0.34f to 0.83f),
            s(0.21f to 0.37f, 0.42f to 0.33f, 0.22f to 0.64f, 0.55f to 0.36f, 0.72f to 0.41f, 0.69f to 0.74f, 0.76f to 0.80f, 0.83f to 0.74f)
        ),
        "ろ" to listOf(
            s(0.31f to 0.22f, 0.64f to 0.20f, 0.31f to 0.55f, 0.56f to 0.47f, 0.76f to 0.60f, 0.70f to 0.78f, 0.45f to 0.84f)
        ),

        // わ행 + ん
        "わ" to listOf(
            s(0.34f to 0.17f, 0.34f to 0.83f),
            s(0.21f to 0.38f, 0.42f to 0.34f, 0.22f to 0.64f, 0.54f to 0.37f, 0.76f to 0.48f, 0.76f to 0.70f, 0.56f to 0.82f)
        ),
        "を" to listOf(
            s(0.24f to 0.28f, 0.68f to 0.25f),
            s(0.45f to 0.16f, 0.34f to 0.48f, 0.52f to 0.42f, 0.58f to 0.58f, 0.58f to 0.68f),
            s(0.75f to 0.47f, 0.44f to 0.58f, 0.34f to 0.72f, 0.47f to 0.82f, 0.75f to 0.81f)
        ),
        "ん" to listOf(
            s(0.53f to 0.18f, 0.38f to 0.52f, 0.24f to 0.80f, 0.45f to 0.55f, 0.56f to 0.58f, 0.60f to 0.76f, 0.72f to 0.81f, 0.81f to 0.68f)
        )
    )

    val katakanaStrokes: Map<String, List<GuideStroke>> = mapOf(
        // ア행
        "ア" to listOf(
            s(0.21f to 0.27f, 0.78f to 0.24f, 0.57f to 0.46f),
            s(0.50f to 0.40f, 0.48f to 0.64f, 0.33f to 0.84f)
        ),
        "イ" to listOf(
            s(0.68f to 0.19f, 0.48f to 0.42f, 0.23f to 0.59f),
            s(0.53f to 0.41f, 0.53f to 0.84f)
        ),
        "ウ" to listOf(
            s(0.50f to 0.16f, 0.50f to 0.31f),
            s(0.26f to 0.32f, 0.26f to 0.51f),
            s(0.26f to 0.33f, 0.75f to 0.31f, 0.67f to 0.62f, 0.43f to 0.84f)
        ),
        "エ" to listOf(
            s(0.26f to 0.28f, 0.74f to 0.28f),
            s(0.50f to 0.28f, 0.50f to 0.75f),
            s(0.20f to 0.75f, 0.80f to 0.75f)
        ),
        "オ" to listOf(
            s(0.22f to 0.35f, 0.79f to 0.33f),
            s(0.58f to 0.17f, 0.58f to 0.83f, 0.46f to 0.76f),
            s(0.58f to 0.35f, 0.40f to 0.58f, 0.22f to 0.74f)
        ),

        // カ행
        "カ" to listOf(
            s(0.22f to 0.38f, 0.75f to 0.35f, 0.70f to 0.77f, 0.58f to 0.82f, 0.50f to 0.74f),
            s(0.49f to 0.18f, 0.44f to 0.54f, 0.24f to 0.82f)
        ),
        "キ" to listOf(
            s(0.26f to 0.34f, 0.73f to 0.28f),
            s(0.20f to 0.57f, 0.80f to 0.50f),
            s(0.44f to 0.17f, 0.54f to 0.83f)
        ),
        "ク" to listOf(
            s(0.46f to 0.18f, 0.36f to 0.38f, 0.23f to 0.52f),
            s(0.42f to 0.30f, 0.73f to 0.28f, 0.60f to 0.62f, 0.34f to 0.84f)
        ),
        "ケ" to listOf(
            s(0.42f to 0.18f, 0.33f to 0.40f, 0.22f to 0.56f),
            s(0.36f to 0.36f, 0.79f to 0.33f),
            s(0.58f to 0.36f, 0.54f to 0.64f, 0.38f to 0.84f)
        ),
        "コ" to listOf(
            s(0.26f to 0.28f, 0.74f to 0.28f, 0.74f to 0.75f),
            s(0.25f to 0.74f, 0.74f to 0.74f)
        ),

        // サ행
        "サ" to listOf(
            s(0.20f to 0.38f, 0.80f to 0.36f),
            s(0.36f to 0.22f, 0.36f to 0.58f),
            s(0.64f to 0.18f, 0.64f to 0.56f, 0.48f to 0.84f)
        ),
        "シ" to listOf(
            s(0.26f to 0.25f, 0.40f to 0.33f),
            s(0.21f to 0.45f, 0.36f to 0.53f),
            s(0.29f to 0.78f, 0.57f to 0.62f, 0.79f to 0.35f)
        ),
        "ス" to listOf(
            s(0.25f to 0.26f, 0.73f to 0.24f, 0.52f to 0.58f, 0.23f to 0.82f),
            s(0.54f to 0.55f, 0.79f to 0.81f)
        ),
        "セ" to listOf(
            s(0.20f to 0.45f, 0.78f to 0.35f, 0.62f to 0.56f),
            s(0.37f to 0.21f, 0.37f to 0.74f, 0.48f to 0.80f, 0.77f to 0.79f)
        ),
        "ソ" to listOf(
            s(0.27f to 0.24f, 0.37f to 0.42f),
            s(0.75f to 0.23f, 0.61f to 0.58f, 0.36f to 0.83f)
        ),

        // タ행
        "タ" to listOf(
            s(0.47f to 0.18f, 0.36f to 0.38f, 0.23f to 0.52f),
            s(0.43f to 0.29f, 0.73f to 0.27f, 0.58f to 0.62f, 0.32f to 0.84f),
            s(0.39f to 0.44f, 0.58f to 0.56f)
        ),
        "チ" to listOf(
            s(0.68f to 0.20f, 0.48f to 0.26f, 0.28f to 0.29f),
            s(0.20f to 0.50f, 0.80f to 0.47f),
            s(0.52f to 0.26f, 0.52f to 0.60f, 0.38f to 0.84f)
        ),
        "ツ" to listOf(
            s(0.23f to 0.25f, 0.31f to 0.43f),
            s(0.45f to 0.21f, 0.52f to 0.39f),
            s(0.77f to 0.25f, 0.63f to 0.60f, 0.37f to 0.83f)
        ),
        "テ" to listOf(
            s(0.28f to 0.25f, 0.72f to 0.25f),
            s(0.20f to 0.46f, 0.80f to 0.46f),
            s(0.52f to 0.46f, 0.50f to 0.68f, 0.38f to 0.84f)
        ),
        "ト" to listOf(
            s(0.41f to 0.17f, 0.41f to 0.84f),
            s(0.41f to 0.43f, 0.73f to 0.58f)
        ),

        // ナ행
        "ナ" to listOf(
            s(0.20f to 0.39f, 0.80f to 0.37f),
            s(0.53f to 0.18f, 0.52f to 0.58f, 0.36f to 0.84f)
        ),
        "ニ" to listOf(
            s(0.30f to 0.32f, 0.70f to 0.32f),
            s(0.20f to 0.72f, 0.80f to 0.72f)
        ),
        "ヌ" to listOf(
            s(0.26f to 0.26f, 0.74f to 0.24f, 0.54f to 0.60f, 0.26f to 0.83f),
            s(0.37f to 0.44f, 0.73f to 0.73f)
        ),
        "ネ" to listOf(
            s(0.46f to 0.17f, 0.55f to 0.25f),
            s(0.25f to 0.36f, 0.73f to 0.34f, 0.49f to 0.55f, 0.22f to 0.68f),
            s(0.50f to 0.54f, 0.50f to 0.84f),
            s(0.56f to 0.55f, 0.77f to 0.71f)
        ),
        "ノ" to listOf(
            s(0.68f to 0.21f, 0.54f to 0.56f, 0.30f to 0.83f)
        ),

        // ハ행
        "ハ" to listOf(
            s(0.39f to 0.26f, 0.29f to 0.56f, 0.19f to 0.78f),
            s(0.61f to 0.26f, 0.72f to 0.56f, 0.82f to 0.78f)
        ),
        "ヒ" to listOf(
            s(0.32f to 0.45f, 0.74f to 0.34f),
            s(0.31f to 0.21f, 0.31f to 0.73f, 0.43f to 0.80f, 0.76f to 0.79f)
        ),
        "フ" to listOf(
            s(0.24f to 0.28f, 0.75f to 0.26f, 0.62f to 0.60f, 0.35f to 0.83f)
        ),
        "ヘ" to listOf(
            s(0.18f to 0.58f, 0.38f to 0.36f, 0.58f to 0.58f, 0.83f to 0.74f)
        ),
        "ホ" to listOf(
            s(0.21f to 0.36f, 0.79f to 0.35f),
            s(0.50f to 0.18f, 0.50f to 0.83f, 0.41f to 0.76f),
            s(0.33f to 0.51f, 0.22f to 0.74f),
            s(0.67f to 0.51f, 0.79f to 0.74f)
        ),

        // マ행
        "マ" to listOf(
            s(0.21f to 0.30f, 0.79f to 0.28f, 0.54f to 0.61f),
            s(0.41f to 0.51f, 0.63f to 0.75f)
        ),
        "ミ" to listOf(
            s(0.30f to 0.22f, 0.68f to 0.32f),
            s(0.28f to 0.46f, 0.67f to 0.55f),
            s(0.25f to 0.70f, 0.74f to 0.82f)
        ),
        "ム" to listOf(
            s(0.51f to 0.21f, 0.24f to 0.76f, 0.74f to 0.72f),
            s(0.64f to 0.56f, 0.79f to 0.81f)
        ),
        "メ" to listOf(
            s(0.68f to 0.20f, 0.52f to 0.55f, 0.28f to 0.83f),
            s(0.33f to 0.40f, 0.68f to 0.66f)
        ),
        "モ" to listOf(
            s(0.26f to 0.28f, 0.74f to 0.28f),
            s(0.20f to 0.51f, 0.80f to 0.51f),
            s(0.46f to 0.28f, 0.46f to 0.74f, 0.56f to 0.80f, 0.76f to 0.79f)
        ),

        // ヤ행
        "ヤ" to listOf(
            s(0.20f to 0.44f, 0.79f to 0.34f, 0.62f to 0.56f),
            s(0.37f to 0.20f, 0.53f to 0.83f)
        ),
        "ユ" to listOf(
            s(0.28f to 0.31f, 0.68f to 0.31f, 0.64f to 0.75f),
            s(0.20f to 0.75f, 0.80f to 0.75f)
        ),
        "ヨ" to listOf(
            s(0.26f to 0.25f, 0.73f to 0.25f, 0.73f to 0.78f),
            s(0.27f to 0.50f, 0.72f to 0.50f),
            s(0.25f to 0.76f, 0.73f to 0.76f)
        ),

        // ラ행
        "ラ" to listOf(
            s(0.30f to 0.23f, 0.70f to 0.23f),
            s(0.23f to 0.43f, 0.77f to 0.41f, 0.64f to 0.68f, 0.38f to 0.84f)
        ),
        "リ" to listOf(
            s(0.33f to 0.22f, 0.33f to 0.58f),
            s(0.67f to 0.20f, 0.67f to 0.57f, 0.52f to 0.84f)
        ),
        "ル" to listOf(
            s(0.36f to 0.23f, 0.35f to 0.58f, 0.22f to 0.81f),
            s(0.57f to 0.20f, 0.57f to 0.78f, 0.72f to 0.66f, 0.82f to 0.52f)
        ),
        "レ" to listOf(
            s(0.33f to 0.21f, 0.33f to 0.79f, 0.58f to 0.67f, 0.79f to 0.48f)
        ),
        "ロ" to listOf(
            s(0.26f to 0.26f, 0.26f to 0.77f),
            s(0.26f to 0.26f, 0.74f to 0.26f, 0.74f to 0.77f),
            s(0.26f to 0.75f, 0.74f to 0.75f)
        ),

        // ワ행 + ン
        "ワ" to listOf(
            s(0.26f to 0.26f, 0.26f to 0.52f),
            s(0.26f to 0.28f, 0.75f to 0.26f, 0.66f to 0.60f, 0.42f to 0.84f)
        ),
        "ヲ" to listOf(
            s(0.25f to 0.26f, 0.75f to 0.26f),
            s(0.26f to 0.48f, 0.69f to 0.48f),
            s(0.75f to 0.26f, 0.64f to 0.62f, 0.38f to 0.84f)
        ),
        "ン" to listOf(
            s(0.25f to 0.28f, 0.41f to 0.38f),
            s(0.28f to 0.79f, 0.57f to 0.63f, 0.79f to 0.35f)
        )
    )
}
