package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Rage Forger (MOR #97) — {2}{R} Creature — Elemental Shaman 2/2.
 *
 *   When this creature enters, put a +1/+1 counter on each other Shaman creature you control.
 *   Whenever a creature you control with a +1/+1 counter on it attacks, you may have that
 *   creature deal 1 damage to target player or planeswalker.
 *
 * Pins that the ETB grows only your other Shamans, that the attack trigger fires only for
 * attackers carrying a +1/+1 counter, and that the optional ping can be taken or declined.
 */
class RageForgerScenarioTest : ScenarioTestBase() {

    private fun plusOneCounters(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    private fun seedCounters(game: TestGame, id: EntityId, amount: Int) {
        game.state = game.state.updateEntity(id) { c ->
            c.with(CountersComponent().withAdded(CounterType.PLUS_ONE_PLUS_ONE, amount))
        }
    }

    /** Answer prompts until the stack is empty; counts the attack triggers that asked for a target. */
    private fun TestGame.drive(target: EntityId, ping: Boolean): Int {
        var targetPrompts = 0
        var guard = 0
        while (guard++ < 40) {
            when (val decision = getPendingDecision()) {
                is ChooseTargetsDecision -> { targetPrompts++; selectTargets(listOf(target)) }
                is YesNoDecision -> answerYesNo(ping)
                null -> if (state.stack.isNotEmpty()) resolveStack() else return targetPrompts
                else -> error("Unexpected decision: $decision")
            }
        }
        error("drive did not settle")
    }

    private fun attackBoard() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Rage Forger", summoningSickness = false)
        .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
        .withActivePlayer(1)
        .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        .build()

    init {
        test("ETB puts a +1/+1 counter on each other Shaman creature you control only") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Rage Forger")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardOnBattlefield(1, "Eternal Witness")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Eternal Witness")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Rage Forger").error shouldBe null
            game.drive(target = game.player2Id, ping = false)

            val myWitness = game.findPermanents("Eternal Witness").first { game.state.projectedState.getController(it) == game.player1Id }
            val theirWitness = game.findPermanents("Eternal Witness").first { game.state.projectedState.getController(it) == game.player2Id }
            withClue("your other Shaman grows") { plusOneCounters(game, myWitness) shouldBe 1 }
            withClue("a non-Shaman doesn't") { plusOneCounters(game, game.findPermanent("Grizzly Bears")!!) shouldBe 0 }
            withClue("an opponent's Shaman doesn't") { plusOneCounters(game, theirWitness) shouldBe 0 }
            withClue("Rage Forger itself doesn't") { plusOneCounters(game, game.findPermanent("Rage Forger")!!) shouldBe 0 }
        }

        test("an attacker with a +1/+1 counter may ping the target player; one without doesn't trigger") {
            val game = attackBoard()
            seedCounters(game, game.findPermanent("Grizzly Bears")!!, 1)

            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Rage Forger" to 2)).error shouldBe null
            val triggers = game.drive(target = game.player2Id, ping = true)

            withClue("only the countered Bears triggers") { triggers shouldBe 1 }
            game.getLifeTotal(2) shouldBe 19
            game.getLifeTotal(1) shouldBe 20
        }

        test("declining the may deals no damage") {
            val game = attackBoard()
            seedCounters(game, game.findPermanent("Grizzly Bears")!!, 1)

            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.drive(target = game.player2Id, ping = false)

            game.getLifeTotal(2) shouldBe 20
        }
    }
}
