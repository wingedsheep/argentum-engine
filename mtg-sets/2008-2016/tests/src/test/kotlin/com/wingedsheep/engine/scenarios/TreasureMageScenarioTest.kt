package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Treasure Mage (MBS #34) — {2}{U} Creature — Human Wizard, 2/2.
 *
 * "When this creature enters, you may search your library for an artifact card with mana value 6 or
 * greater, reveal it, put it into your hand, then shuffle."
 */
class TreasureMageScenarioTest : ScenarioTestBase() {
    init {
        test("fetches an artifact with mana value 6 or greater into hand") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Treasure Mage")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Darksteel Colossus")
                .withCardInLibrary(1, "Ornithopter")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val cast = game.castSpell(1, "Treasure Mage")
            withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
            game.resolveStack()

            if (game.getPendingDecision() is YesNoDecision) game.answerYesNo(true)
            val colossus = game.findCardsInLibrary(1, "Darksteel Colossus").single()
            val ornithopter = game.findCardsInLibrary(1, "Ornithopter").single()
            val search = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            withClue("only artifacts with mana value 6 or greater are offered") {
                search.options shouldContain colossus
                search.options shouldNotContain ornithopter
            }
            game.selectCards(listOf(colossus)).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Darksteel Colossus") shouldBe true
            game.findCardsInLibrary(1, "Ornithopter").size shouldBe 1
        }
    }
}
