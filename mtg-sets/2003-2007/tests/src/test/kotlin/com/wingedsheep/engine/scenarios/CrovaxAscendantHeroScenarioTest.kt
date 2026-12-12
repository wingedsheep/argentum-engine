package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.plc.cards.CrovaxAscendantHero
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Crovax, Ascendant Hero (PLC #3): pumps other white creatures, shrinks every nonwhite creature, and
 * returns to its owner's hand for 2 life.
 */
class CrovaxAscendantHeroScenarioTest : ScenarioTestBase() {

    private fun board(): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Crovax, Ascendant Hero")
        .withLandsOnBattlefield(1, "Plains", 6)
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardOnBattlefield(2, "Savannah Lions")
        .withCardOnBattlefield(2, "Raging Goblin")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.power(name: String) = state.projectedState.getPower(findPermanent(name)!!)

    init {
        test("both players' creatures are affected, and Crovax himself is not") {
            val game = board()
            val lionsBefore = game.power("Savannah Lions")!!
            game.castSpell(1, "Crovax, Ascendant Hero").error shouldBe null
            game.resolveStack()

            game.power("Crovax, Ascendant Hero") shouldBe 4
            game.power("Grizzly Bears") shouldBe 1
            game.power("Savannah Lions") shouldBe lionsBefore + 1
            withClue("a nonwhite 1/1 dies") { game.isInGraveyard(2, "Raging Goblin") shouldBe true }
        }

        test("pay 2 life to return him to hand, ending both effects") {
            val game = board()
            game.castSpell(1, "Crovax, Ascendant Hero").error shouldBe null
            game.resolveStack()

            val crovax = game.findPermanent("Crovax, Ascendant Hero")!!
            val ability = CrovaxAscendantHero.activatedAbilities.single().id
            game.execute(ActivateAbility(game.player1Id, crovax, ability)).error shouldBe null
            withClue("the life is a cost, paid on activation") { game.getLifeTotal(1) shouldBe 18 }
            game.resolveStack()

            game.isInHand(1, "Crovax, Ascendant Hero") shouldBe true
            game.power("Grizzly Bears") shouldBe 2
        }
    }
}
