package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class UrborgPantherScenarioTest : ScenarioTestBase() {
    init {
        test("sacrificing Urborg Panther still lets its ability destroy the opposing creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Urborg Panther")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(1, "Swamp")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Urborg Panther" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Urborg Panther"))).error shouldBe null
            if (game.state.priorityPlayerId != game.player1Id) game.passPriority()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Urborg Panther")!!,
                cardRegistry.getCard("Urborg Panther")!!.activatedAbilities.first().id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!))
            )).error shouldBe null
            game.isInGraveyard(1, "Urborg Panther") shouldBe true
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }

        test("sacrifices all three creatures and finds Spirit of the Night") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Urborg Panther")
                .withCardOnBattlefield(1, "Feral Shadow")
                .withCardOnBattlefield(1, "Breathstealer")
                .withCardInLibrary(1, "Spirit of the Night")
                .withCardInLibrary(1, "Swamp")
                .build()
            val payment = AdditionalCostPayment(sacrificedPermanents = listOf(
                game.findPermanent("Feral Shadow")!!,
                game.findPermanent("Breathstealer")!!
            ))
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Urborg Panther")!!,
                cardRegistry.getCard("Urborg Panther")!!.activatedAbilities.last().id,
                costPayment = payment
            )).error shouldBe null
            for (name in listOf("Feral Shadow", "Breathstealer", "Urborg Panther")) {
                game.isInGraveyard(1, name) shouldBe true
            }
            game.resolveStack()
            game.selectCards(game.findCardsInLibrary(1, "Spirit of the Night")).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Spirit of the Night") shouldBe true
        }
    }
}
