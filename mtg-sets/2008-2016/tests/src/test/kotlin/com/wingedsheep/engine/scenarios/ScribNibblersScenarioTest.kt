package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Scrib Nibblers (WWK #66) — {T}: exile the top card of target player's library; if it's a land
 * card, you gain 1 life. The land check must read the exiled card.
 */
class ScribNibblersScenarioTest : ScenarioTestBase() {
    init {
        // Library cards are added top-down: the first one added is the top card.
        fun nibbleGame(top: String, next: String) = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Scrib Nibblers")
            .withCardInLibrary(2, top)
            .withCardInLibrary(2, next)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.nibble() {
            val nibblers = findPermanent("Scrib Nibblers")!!
            val abilityId = cardRegistry.getCard("Scrib Nibblers")!!.activatedAbilities.single().id
            execute(
                ActivateAbility(
                    playerId = player1Id,
                    sourceId = nibblers,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Player(player2Id)),
                )
            ).error shouldBe null
            resolveStack()
        }

        test("exiling a land card from the top gains you 1 life") {
            val game = nibbleGame(top = "Swamp", next = "Grizzly Bears")
            game.nibble()

            game.isInExile(2, "Swamp") shouldBe true
            game.isInExile(2, "Grizzly Bears") shouldBe false
            game.getLifeTotal(1) shouldBe 21
            game.getLifeTotal(2) shouldBe 20
        }

        test("exiling a nonland card gains no life, even with a land under it") {
            val game = nibbleGame(top = "Grizzly Bears", next = "Swamp")
            game.nibble()

            game.isInExile(2, "Grizzly Bears") shouldBe true
            game.isInExile(2, "Swamp") shouldBe false
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
