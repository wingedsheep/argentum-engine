package com.wingedsheep.engine.scenarios

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Phase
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

        // One takes control as it resolves, the other through an Aura's static ability.
        for ((thief, land) in listOf("Hijack" to "Mountain", "Steal Artifact" to "Island")) {
            test("losing control to $thief puts the linked card into its owner's graveyard") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Gustha's Scepter").withCardInHand(1, "Forest")
                    .withCardInHand(1, "Shatter") // a second card, so the exile is a real choice
                    .withCardInHand(2, thief).withLandsOnBattlefield(2, land, 4)
                    .withCardInLibrary(1, "Forest").withCardInLibrary(2, "Island").build()
                val scepter = game.findPermanent("Gustha's Scepter")!!
                game.activate().error shouldBe null
                game.resolveStack()
                game.selectCards(game.findCardsInHand(1, "Forest")).error shouldBe null
                game.passUntilPhase(Phase.ENDING, Step.END)
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                game.castSpell(2, thief, scepter).error shouldBe null
                game.resolveStack()
                game.state.projectedState.getController(scepter) shouldBe game.player2Id
                game.isInGraveyard(1, "Forest") shouldBe true
            }
        }
    }
}
