package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class GiantAlbatrossScenarioTest : ScenarioTestBase() {
    init {
        for (pay in listOf(false, true)) {
            test("only the damaging creature's controller decides whether to pay two life (pay = $pay)") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Prodigal Sorcerer")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Giant Albatross")
                    .withLandsOnBattlefield(2, "Island", 2)
                    .build()
                val wizard = game.findPermanent("Prodigal Sorcerer")!!
                val bird = game.findPermanent("Giant Albatross")!!
                game.execute(ActivateAbility(
                    game.player1Id, wizard,
                    cardRegistry.getCard("Prodigal Sorcerer")!!.script.activatedAbilities.single().id,
                    targets = listOf(ChosenTarget.Permanent(bird))
                )).error shouldBe null
                game.resolveStack()
                (game.getPendingDecision() as YesNoDecision).playerId shouldBe game.player2Id
                game.answerYesNo(true).error shouldBe null
                if (game.getPendingDecision() is SelectManaSourcesDecision) {
                    game.submitManaSourcesAutoPay().error shouldBe null
                }
                game.resolveStack()
                (game.getPendingDecision() as YesNoDecision).playerId shouldBe game.player1Id
                game.answerYesNo(pay).error shouldBe null
                game.resolveStack()
                game.isOnBattlefield("Prodigal Sorcerer") shouldBe pay
                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.getLifeTotal(1) shouldBe if (pay) 18 else 20
                game.getLifeTotal(2) shouldBe 20
            }
        }
    }
}
