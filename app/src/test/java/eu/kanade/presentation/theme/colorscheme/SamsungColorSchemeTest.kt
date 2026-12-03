package eu.kanade.presentation.theme.colorscheme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class SamsungColorSchemeTest {

    @Test
    fun `reads five hues of thirteen tones and mixes the tones between`() {
        // Tones 100 to 95 are white and 90 down to 0 black, in every hue.
        val hue = listOf(-1, -1, -1, 0xFF000000.toInt()) + List(9) { 0xFF000000.toInt() }
        val palette = SamsungColorScheme.parsePalette(
            List(5) {
                hue
            }.flatten().joinToString(prefix = "[", postfix = "]"),
        )!!

        palette.size shouldBe 5
        palette[0][100] shouldBe Color.White
        palette[0][90] shouldBe Color.Black
        palette[4][92] shouldBe lerp(Color.Black, Color.White, 0.4f)
    }

    @Test
    fun `rejects anything that isn't 65 colors`() {
        SamsungColorScheme.parsePalette(null) shouldBe null
        SamsungColorScheme.parsePalette("[1, 2, 3]") shouldBe null
        SamsungColorScheme.parsePalette(List(65) { "x" }.joinToString()) shouldBe null
    }
}
