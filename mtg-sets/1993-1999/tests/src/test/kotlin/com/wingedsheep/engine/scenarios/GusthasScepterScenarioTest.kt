package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class GusthasScepterScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(index: Int = 0, targets: List<ChosenTarget> = emptyList(), x: Int? = null) =
        execute(ActivateAbility(
            player1Id, findPermanent("Gustha's Scepter")!!,
            cardRegistry.getCard("Gustha's Scepter")!!.script.activatedAbilities[index].id,
            targets, xValue = x
        ))

    init {
        test("leaving the battlefield puts the linked face-down card into its owner's graveyard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gustha's Scepter").withCardInHand(1, "Forest")
                .withCardInHand(1, "Shatter").withLandsOnBattlefield(1, "Mountain", 2).build()
            val source = game.findPermanent("Gustha's Scepter")!!
            game.activate().error shouldBe null
            game.resolveStack()
            game.selectCards(game.findCardsInHand(1, "Forest")).error shouldBe null
            game.isInExile(1, "Forest") shouldBe true
            game.castSpell(1, "Shatter", source).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Forest") shouldBe true
        }
    }
}
