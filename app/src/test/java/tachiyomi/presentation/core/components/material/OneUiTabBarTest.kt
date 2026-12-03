package tachiyomi.presentation.core.components.material

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class OneUiTabBarTest {

    @Test
    fun `centres the capsule on the screen when the button leaves room`() {
        oneUiTabBarX(width = 344, capsule = 204, button = 56, gap = 8) shouldBe 70
    }

    @Test
    fun `centres the capsule beside the button when centring on the screen would crowd it`() {
        oneUiTabBarX(width = 300, capsule = 204, button = 56, gap = 8) shouldBe 16
    }
}
