package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.wth.cards.MindStone
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class AshnodTheUncaringScenarioTest : ScenarioTestBase() {
    init {
        test("a self-sacrificed artifact still qualifies and the copy draws a second card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ashnod the Uncaring")
                .withCardOnBattlefield(1, "Mind Stone")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val stone = game.findPermanent("Mind Stone")!!
            game.execute(ActivateAbility(game.player1Id, stone, MindStone.activatedAbilities.last().id)).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 2
        }

        test("a sacrifice to generate mana does not qualify the ability it pays for") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ashnod the Uncaring")
                .withCardOnBattlefield(1, "Skirk Prospector")
                .withCardOnBattlefield(1, "Jayemdae Tome")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val prospector = game.findPermanent("Skirk Prospector")!!
            val sacrifice = AdditionalCostPayment(sacrificedPermanents = listOf(prospector))
            val mana = cardRegistry.getCard("Skirk Prospector")!!.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, prospector, mana.id, costPayment = sacrifice)).error shouldBe null
            game.state.stack.isEmpty() shouldBe true
            val tome = game.findPermanent("Jayemdae Tome")!!
            val draw = cardRegistry.getCard("Jayemdae Tome")!!.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, tome, draw.id)).error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.handSize(1) shouldBe 1
        }
    }
}
