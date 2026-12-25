package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class HulksThunderclapScenarioTest : ScenarioTestBase() {

    init {
        test("another creature must be selected for the damage") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Hulk's Thunderclap")
                .withCardOnBattlefield(1, "Hulk, Bruce Banner")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val hulk = ChosenTarget.Permanent(game.findPermanent("Hulk, Bruce Banner")!!)
            val spell = game.findCardsInHand(1, "Hulk's Thunderclap").single()
            val invalid = CastSpell(game.player1Id, spell, listOf(hulk, hulk))
            (game.execute(invalid).error != null) shouldBe true
            val giant = ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!)
            game.execute(CastSpell(game.player1Id, spell, listOf(hulk, giant))).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Hulk, Bruce Banner") shouldBe true
        }

        test("beholding the source adds a separate noncreature permanent target") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Hulk's Thunderclap")
                .withCardOnBattlefield(1, "Hulk, Bruce Banner")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Sol Ring")
                .withLandsOnBattlefield(1, "Forest", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val hulk = game.findPermanent("Hulk, Bruce Banner")!!
            val spell = game.findCardsInHand(1, "Hulk's Thunderclap").single()
            game.execute(CastSpell(
                game.player1Id, spell,
                targets = listOf(
                    ChosenTarget.Permanent(hulk),
                    ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!),
                    ChosenTarget.Permanent(game.findPermanent("Sol Ring")!!)
                ),
                declaredCostSlot = ChoiceSlot.ADDITIONAL_COST_PAID,
                additionalCostPayment = AdditionalCostPayment(beheldCards = listOf(hulk))
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isInGraveyard(2, "Sol Ring") shouldBe true
        }
    }
}
