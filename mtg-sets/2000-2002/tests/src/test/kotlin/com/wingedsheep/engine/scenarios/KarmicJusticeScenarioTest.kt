package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class KarmicJusticeScenarioTest : ScenarioTestBase() {
    init {
        test("destruction by the opposing player lets the enchantment controller retaliate") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Karmic Justice")
                .withCardOnBattlefield(2, "Sol Ring")
                .withCardInHand(1, "Naturalize")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Naturalize", game.findPermanent("Sol Ring")!!).error shouldBe null
            game.resolveStack()
            game.selectTargets(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Sol Ring") shouldBe true
        }

        test("an opponent's spell that destroys everything answers for each noncreature permanent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Karmic Justice")
                .withCardOnBattlefield(2, "Sol Ring")
                .withCardInHand(1, "Planar Cleansing")
                .withLandsOnBattlefield(1, "Plains", 6)
                .build()
            game.castSpell(1, "Planar Cleansing").error shouldBe null
            game.resolveStack()
            // One trigger each for Sol Ring and Karmic Justice itself.
            var triggers = 0
            while (game.hasPendingDecision() || game.state.stack.isNotEmpty()) {
                val decision = game.getPendingDecision()
                when {
                    decision is ChooseTargetsDecision -> {
                        triggers++
                        game.selectTargets(listOf(decision.legalTargets.getValue(0)[triggers - 1])).error shouldBe null
                    }
                    decision is YesNoDecision -> game.answerYesNo(true).error shouldBe null
                    decision != null -> game.keepLibraryOrder()
                    else -> game.resolveStack()
                }
            }
            triggers shouldBe 2
            game.findCardsInGraveyard(1, "Plains").size shouldBe 2
        }

        test("your own spell, or a creature dying, gives no answer") {
            fun board(owner: Int) = scenario().withPlayers()
                .withCardOnBattlefield(2, "Karmic Justice")
                .withCardOnBattlefield(2, "Sol Ring")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(owner, "Naturalize")
                .withCardInHand(owner, "Murder")
                .withLandsOnBattlefield(owner, "Forest", 2)
                .withLandsOnBattlefield(owner, "Swamp", 3)
                .withActivePlayer(owner)
                .build()

            val own = board(owner = 2)
            own.castSpell(2, "Naturalize", own.findPermanent("Sol Ring")).error shouldBe null
            own.resolveStack()
            own.isInGraveyard(2, "Sol Ring") shouldBe true
            own.hasPendingDecision() shouldBe false

            val creature = board(owner = 1)
            creature.castSpell(1, "Murder", creature.findPermanent("Grizzly Bears")).error shouldBe null
            creature.resolveStack()
            creature.isInGraveyard(2, "Grizzly Bears") shouldBe true
            creature.hasPendingDecision() shouldBe false
        }
    }
}
