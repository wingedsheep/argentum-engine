package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class AbjureScenarioTest : ScenarioTestBase() {
    init {
        test("a blue permanent must be sacrificed before the counterspell resolves") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Abjure")
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(1, "Prodigal Sorcerer")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(2, "Lightning Bolt")
                .withCardOnBattlefield(2, "Mountain")
                .withActivePlayer(2).withPriorityPlayer(2)
                .build()
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            game.passPriority()
            fun counter(sacrifice: String) = game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Abjure").single(),
                targets = listOf(ChosenTarget.Spell(game.state.stack.last())),
                additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(game.findPermanent(sacrifice)!!))
            ))
            counter("Grizzly Bears").error shouldNotBe null
            counter("Prodigal Sorcerer").error shouldBe null
            game.isInGraveyard(1, "Prodigal Sorcerer") shouldBe true
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            game.isInGraveyard(2, "Lightning Bolt") shouldBe true
        }
    }
}
