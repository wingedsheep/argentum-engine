package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class WhispersteelDaggerScenarioTest : ScenarioTestBase() {

    private fun afterHit(): TestGame {
        val game = scenario()
            .withPlayers("Attacker", "Defender")
            .withCardOnBattlefield(1, "Hill Giant")
            .withCardAttachedTo(1, "Whispersteel Dagger", "Hill Giant")
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withCardInGraveyard(1, "Savannah Lions")
            .withCardInGraveyard(2, "Walking Corpse")
            .withCardInGraveyard(2, "Divination")
            .withCardInHand(1, "Lightning Bolt")
            .withLandsOnBattlefield(1, "Mountain", 5)
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(2, "Island")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        game.declareNoBlockers().error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
        game.getLifeTotal(2) shouldBe 15
        return game
    }

    private fun TestGame.payAndResolve() {
        if (getPendingDecision() is SelectManaSourcesDecision) submitManaSourcesAutoPay().error shouldBe null
        resolveStack()
    }

    init {
        test("a later arrival in the damaged player's graveyard can be cast with off-color mana, once") {
            val game = afterHit()
            val corpse = game.findCardsInGraveyard(2, "Walking Corpse").single()
            val lions = game.findCardsInGraveyard(1, "Savannah Lions").single()
            val spell = game.findCardsInGraveyard(2, "Divination").single()
            val bears = game.findPermanent("Grizzly Bears")!!
            // The permission follows normal timing.
            game.getLegalActions(1).any { (it.action as? CastSpell)?.cardId == corpse } shouldBe false
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
            game.payAndResolve()

            val offers = game.getLegalActions(1).mapNotNull { offer ->
                (offer.action as? CastSpell)?.let { it.cardId to offer }
            }.toMap()
            offers[lions] shouldBe null
            offers[spell] shouldBe null
            offers[corpse]?.isAffordable shouldBe true
            val cast = offers.getValue(bears)
            cast.isAffordable shouldBe true
            game.execute(cast.action).error shouldBe null
            game.payAndResolve()

            game.state.projectedState.getController(bears) shouldBe game.player1Id
            game.getLegalActions(1).any { (it.action as? CastSpell)?.cardId == corpse } shouldBe false
            game.execute(CastSpell(game.player1Id, corpse)).error shouldNotBe null
        }

        test("an unused permission expires at the end of the turn") {
            val game = afterHit()
            val corpse = game.findCardsInGraveyard(2, "Walking Corpse").single()
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.getLegalActions(1).any { (it.action as? CastSpell)?.cardId == corpse } shouldBe true
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.getLegalActions(1).any { (it.action as? CastSpell)?.cardId == corpse } shouldBe false
            game.execute(CastSpell(game.player1Id, corpse)).error shouldNotBe null
        }
    }
}
