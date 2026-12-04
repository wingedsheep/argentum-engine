package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Cyclops Gladiator (M11 #131) — {1}{R}{R}{R} 4/4 Cyclops Warrior.
 * "Whenever this creature attacks, you may have it deal damage equal to its power to target creature
 * defending player controls. If you do, that creature deals damage equal to its power to this creature."
 *
 * Proves the "may" gates both halves of the exchange, and that each half reads its own dealer's power.
 */
class CyclopsGladiatorScenarioTest : ScenarioTestBase() {

    private fun TestGame.damageOn(id: EntityId): Int = state.getEntity(id)?.get<DamageComponent>()?.amount ?: 0

    private fun TestGame.drive(target: EntityId, accept: Boolean) {
        var guard = 0
        while (guard++ < 40) {
            when (val decision = getPendingDecision()) {
                is ChooseTargetsDecision -> selectTargets(listOf(target))
                is YesNoDecision -> answerYesNo(accept)
                null -> if (state.stack.isNotEmpty()) resolveStack() else return
                else -> error("Unexpected decision: $decision")
            }
        }
    }

    private fun board(opposing: String) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Cyclops Gladiator", summoningSickness = false)
        .withCardOnBattlefield(2, opposing)
        .withCardInLibrary(1, "Mountain")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.attack() {
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(mapOf("Cyclops Gladiator" to 2)).error shouldBe null
    }

    init {
        test("accepting: the Gladiator kills a 3/3 and takes 3 back") {
            val game = board("Hill Giant")
            val gladiator = game.findPermanent("Cyclops Gladiator")!!
            val giant = game.findPermanent("Hill Giant")!!

            game.attack()
            game.drive(target = giant, accept = true)

            withClue("4 damage kills the 3/3 Hill Giant") { game.isInGraveyard(2, "Hill Giant") shouldBe true }
            withClue("the Giant deals its 3 power back") { game.damageOn(gladiator) shouldBe 3 }
            game.isOnBattlefield("Cyclops Gladiator") shouldBe true
        }

        test("declining: neither creature is dealt damage") {
            val game = board("Hill Giant")
            val gladiator = game.findPermanent("Cyclops Gladiator")!!
            val giant = game.findPermanent("Hill Giant")!!

            game.attack()
            game.drive(target = giant, accept = false)

            game.damageOn(giant) shouldBe 0
            game.damageOn(gladiator) shouldBe 0
        }

        test("a bigger target trades: Craw Wurm's 6 power kills the Gladiator") {
            val game = board("Craw Wurm")
            val wurm = game.findPermanent("Craw Wurm")!!

            game.attack()
            game.drive(target = wurm, accept = true)

            withClue("4 damage kills the 6/4 Craw Wurm") { game.isInGraveyard(2, "Craw Wurm") shouldBe true }
            withClue("the Wurm still deals its 6 power back") { game.isInGraveyard(1, "Cyclops Gladiator") shouldBe true }
        }
    }
}
