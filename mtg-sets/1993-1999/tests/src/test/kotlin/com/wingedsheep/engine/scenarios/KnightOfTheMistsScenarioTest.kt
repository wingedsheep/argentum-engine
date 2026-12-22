package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.dsl.card
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class KnightOfTheMistsScenarioTest : ScenarioTestBase() {
    init {
        cardRegistry.register(card("Knight Oath") {
            manaCost = "{W}"
            colorIdentity = "W"
            typeLine = "Kindred Enchantment — Knight"
        })

        test("the entering Knight can destroy a noncreature Knight permanent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Knight Oath")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Knight of the Mists")
                .withLandsOnBattlefield(1, "Island", 3)
                .build()
            val oath = game.findPermanent("Knight Oath")!!
            game.castSpell(1, "Knight of the Mists").error shouldBe null
            game.resolveStack()
            val targets = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            targets.legalTargets.getValue(0).toSet() shouldBe setOf(oath, game.findPermanent("Knight of the Mists")!!)
            game.selectTargets(listOf(oath)).error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is YesNoDecision) {
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()
            }
            game.isInGraveyard(2, "Knight Oath") shouldBe true
            game.isOnBattlefield("Knight of the Mists") shouldBe true
        }

        test("paying {U} spares the Knight that would have been destroyed") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Knight Oath")
                .withCardInHand(1, "Knight of the Mists")
                .withLandsOnBattlefield(1, "Island", 4)
                .build()
            game.castSpell(1, "Knight of the Mists").error shouldBe null
            game.resolveStack()
            game.selectTargets(listOf(game.findPermanent("Knight Oath")!!)).error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()
            game.isOnBattlefield("Knight Oath") shouldBe true
            game.isOnBattlefield("Knight of the Mists") shouldBe true
        }
    }
}
