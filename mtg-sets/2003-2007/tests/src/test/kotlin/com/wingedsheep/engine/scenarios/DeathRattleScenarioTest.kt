package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AlternativePaymentChoice
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Death Rattle — Delve pays the generic part; the destruction ignores regeneration. */
class DeathRattleScenarioTest : ScenarioTestBase() {

    private fun TestGame.delve() = AlternativePaymentChoice(delvedCards = state.getGraveyard(player1Id))

    init {
        test("delving five cards leaves only {B} to pay, and a regeneration shield doesn't help") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Drudge Skeletons")
                .withLandsOnBattlefield(2, "Swamp", 1)
                .withCardInHand(1, "Death Rattle")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val skeletons = game.findPermanent("Drudge Skeletons")!!
            game.passPriority()
            game.execute(
                ActivateAbility(game.player2Id, skeletons, cardRegistry.getCard("Drudge Skeletons")!!.activatedAbilities[0].id)
            ).error shouldBe null
            game.resolveStack()
            game.execute(
                CastSpell(
                    game.player1Id, game.findCardsInHand(1, "Death Rattle").single(),
                    listOf(ChosenTarget.Permanent(skeletons)), alternativePayment = game.delve()
                )
            ).error shouldBe null
            withClue("the delved cards are exiled") { game.graveyardSize(1) shouldBe 0 }
            game.resolveStack()
            game.isInGraveyard(2, "Drudge Skeletons") shouldBe true
        }

        test("a green creature is not a legal target") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Death Rattle")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Death Rattle", game.findPermanent("Grizzly Bears")!!).error shouldNotBe null
        }
    }
}
