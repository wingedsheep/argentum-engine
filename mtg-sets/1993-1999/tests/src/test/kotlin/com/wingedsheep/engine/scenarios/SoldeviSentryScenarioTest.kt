package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SoldeviSentryScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(index: Int = 0, targets: List<ChosenTarget> = emptyList(), x: Int? = null) =
        execute(ActivateAbility(
            player1Id, findPermanent("Soldevi Sentry")!!,
            cardRegistry.getCard("Soldevi Sentry")!!.script.activatedAbilities[index].id,
            targets, xValue = x
        ))

    init {
        test("the chosen opponent is offered a card only after the shield is used") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Soldevi Sentry").withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInHand(1, "Lightning Bolt").withCardInLibrary(2, "Forest").build()
            val sentry = game.findPermanent("Soldevi Sentry")!!
            game.activate(targets = listOf(ChosenTarget.Player(game.player2Id))).error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.castSpell(1, "Lightning Bolt", sentry).error shouldBe null
            game.resolveStack()
            game.getPendingDecision()?.playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            game.isInHand(2, "Forest") shouldBe true
            game.isOnBattlefield("Soldevi Sentry") shouldBe true
        }
    }
}
