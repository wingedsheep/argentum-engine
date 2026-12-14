package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

/**
 * Vigorous Charge — {G} Instant, kicker {W}: target creature gains trample until end of turn, and
 * whenever it deals combat damage this turn, if the spell was kicked, you gain that much life.
 */
class VigorousChargeScenarioTest : ScenarioTestBase() {

    /** Attacks with a charged Hill Giant and returns your life total afterwards. */
    private fun lifeAfterAttack(kicked: Boolean, frog: Boolean = false): Int {
        val game = scenario().withPlayers()
            .withCardOnBattlefield(1, "Hill Giant")
            .withCardInHand(1, "Vigorous Charge")
            .withCardInHand(1, "Turn to Frog")
            .withLandsOnBattlefield(1, "Forest", 1)
            .withLandsOnBattlefield(1, "Plains", 1)
            .withLandsOnBattlefield(1, "Island", 2)
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(2, "Island")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        val giant = game.findPermanent("Hill Giant")!!
        game.execute(
            CastSpell(
                game.player1Id, game.findCardsInHand(1, "Vigorous Charge").single(),
                targets = listOf(ChosenTarget.Permanent(giant)), declaredCostSlot = if (kicked) ChoiceSlot.KICKED else null,
            )
        ).error shouldBe null
        game.resolveStack()
        game.state.projectedState.hasKeyword(giant, Keyword.TRAMPLE) shouldBe true
        if (frog) {
            game.castSpell(1, "Turn to Frog", giant).error shouldBe null
            game.resolveStack()
        }
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
        game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
        return game.getLifeTotal(1)
    }

    init {
        test("kicked, the creature's combat damage gains that much life") {
            lifeAfterAttack(kicked = true) shouldBe 23
        }

        test("unkicked, it only gives trample") {
            lifeAfterAttack(kicked = false) shouldBe 20
        }

        test("the life gain isn't an ability of the creature, so losing all abilities doesn't stop it") {
            lifeAfterAttack(kicked = true, frog = true) shouldBe 21
        }

        for ((attacker, outcome) in listOf("Grizzly Bears" to "survives", "Centaur Courser" to "dies too")) {
            test("a creature that left and came back is a new object, so its damage gains nothing ($outcome)") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardOnBattlefield(2, attacker)
                    .withCardInHand(1, "Vigorous Charge")
                    .withCardInHand(1, "Cloudshift")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withLandsOnBattlefield(1, "Plains", 2)
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(2, "Island")
                    .withActivePlayer(2)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val giant = game.findPermanent("Hill Giant")!!
                game.execute(
                    CastSpell(
                        game.player1Id, game.findCardsInHand(1, "Vigorous Charge").single(),
                        targets = listOf(ChosenTarget.Permanent(giant)), declaredCostSlot = ChoiceSlot.KICKED,
                    )
                ).error shouldBe null
                game.resolveStack()
                if (game.state.priorityPlayerId != game.player1Id) game.passPriority()
                game.castSpell(1, "Cloudshift", giant).error shouldBe null
                game.resolveStack()
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf(attacker to 1)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Hill Giant" to listOf(attacker))).error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                game.isInGraveyard(2, attacker) shouldBe true
                game.getLifeTotal(1) shouldBe 20
            }
        }
    }
}
