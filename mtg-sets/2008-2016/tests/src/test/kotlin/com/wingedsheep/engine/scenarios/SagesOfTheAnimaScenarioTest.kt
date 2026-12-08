package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Sages of the Anima (ARB #103) — "If you would draw a card, instead reveal the top three cards of
 * your library. Put all creature cards revealed this way into your hand and the rest on the bottom
 * of your library in any order."
 *
 * Pins the per-draw replacement: each of Counsel of the Soratami's two draws reveals its own three
 * cards, every creature among them goes to hand, and the rest go to the bottom — even when no
 * creature is revealed (the replacement is mandatory).
 */
class SagesOfTheAnimaScenarioTest : ScenarioTestBase() {

    /** Library is seeded top-down in call order. Counsel of the Soratami draws two. */
    private fun sages(vararg library: String) = scenario()
        .withPlayers("Alice", "Bob")
        .withCardOnBattlefield(1, "Sages of the Anima")
        .withCardInHand(1, "Counsel of the Soratami")
        .withLandsOnBattlefield(1, "Island", 3)
        .apply { library.forEach { withCardInLibrary(1, it) } }
        .withCardInLibrary(2, "Swamp")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun ScenarioTestBase.TestGame.keepOrderWhileAsked() {
        while (getPendingDecision() is ReorderLibraryDecision) keepLibraryOrder()
    }

    private fun ScenarioTestBase.TestGame.libraryNames(): List<String> =
        state.getLibrary(player1Id).map { state.getEntity(it)?.get<CardComponent>()?.name ?: "?" }

    init {
        context("Sages of the Anima") {

            test("each draw reveals three; all creatures go to hand, the rest to the bottom") {
                val game = sages(
                    "Grizzly Bears", "Forest", "Hill Giant",
                    "Island", "Mountain", "Plains",
                    "Swamp",
                )

                game.castSpell(1, "Counsel of the Soratami").error shouldBe null
                game.resolveStack()
                game.keepOrderWhileAsked()

                withClue("both creatures from the first reveal are put into hand") {
                    game.isInHand(1, "Grizzly Bears") shouldBe true
                    game.isInHand(1, "Hill Giant") shouldBe true
                }
                withClue("no noncreature card is put into hand, even on the creatureless second reveal") {
                    listOf("Forest", "Island", "Mountain", "Plains", "Swamp").forEach {
                        game.isInHand(1, it) shouldBe false
                    }
                }
                withClue("the six untaken cards stay in the library: Swamp on top, the revealed rest beneath") {
                    val library = game.libraryNames()
                    library.size shouldBe 5
                    library.first() shouldBe "Swamp"
                    library.drop(1).toSet() shouldBe setOf("Forest", "Island", "Mountain", "Plains")
                }
            }

            test("with fewer than three cards it reveals what is there and the draw is still replaced") {
                val game = sages("Forest", "Grizzly Bears")

                game.castSpell(1, "Counsel of the Soratami").error shouldBe null
                game.resolveStack()
                game.keepOrderWhileAsked()

                game.isInHand(1, "Grizzly Bears") shouldBe true
                game.isInHand(1, "Forest") shouldBe false
                withClue("the Forest is bottomed twice over and never drawn") {
                    game.libraryNames() shouldBe listOf("Forest")
                }
            }
        }
    }
}
