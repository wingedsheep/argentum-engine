package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MundunguScenarioTest : ScenarioTestBase() {
    init {
        for (pay in listOf(true, false)) {
            test("the spell's controller may pay both mana and life (pay = $pay)") {
                val game = scenario().withPlayers()
                    .withCardInHand(1, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Forest", 3)
                    .withCardOnBattlefield(2, "Mundungu", summoningSickness = false)
                    .build()
                game.castSpell(1, "Grizzly Bears").error shouldBe null
                if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
                val spell = game.state.stack.single()
                game.passPriority()
                game.execute(ActivateAbility(
                    game.player2Id, game.findPermanent("Mundungu")!!,
                    cardRegistry.getCard("Mundungu")!!.activatedAbilities.single().id,
                    listOf(ChosenTarget.Spell(spell))
                )).error shouldBe null
                game.resolveStack()
                game.getPendingDecision()!!.playerId shouldBe game.player1Id
                game.answerYesNo(pay).error shouldBe null
                if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
                game.resolveStack()
                game.getLifeTotal(1) shouldBe if (pay) 19 else 20
                game.getLifeTotal(2) shouldBe 20
                game.isOnBattlefield("Grizzly Bears") shouldBe pay
                game.isInGraveyard(1, "Grizzly Bears") shouldBe !pay
            }
        }

        test("the counter is Mundungu's controller's: their \"you counter a spell\" trigger fires") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(2, "Mundungu", summoningSickness = false)
                .withCardOnBattlefield(2, "Baral, Chief of Compliance")
                .withCardInLibrary(2, "Island")
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            val spell = game.state.stack.single()
            game.passPriority()
            game.execute(ActivateAbility(
                game.player2Id, game.findPermanent("Mundungu")!!,
                cardRegistry.getCard("Mundungu")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Spell(spell))
            )).error shouldBe null
            // No mana for the {1}: the spell is countered, then Baral offers its controller the loot.
            game.resolveStack()
            if (game.getPendingDecision()?.playerId == game.player1Id) {
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()
            }
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
        }
    }
}
