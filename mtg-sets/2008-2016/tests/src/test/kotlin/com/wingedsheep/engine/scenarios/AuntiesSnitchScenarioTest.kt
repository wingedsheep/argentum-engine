package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Auntie's Snitch (MOR #57, {2}{B}, 3/1 Goblin Rogue).
 *
 *   This creature can't block.
 *   Prowl {1}{B}
 *   Whenever a Goblin or Rogue you control deals combat damage to a player, if this card is in your
 *   graveyard, you may return this card to your hand.
 *
 * The recursion trigger works from the graveyard, watches each Goblin *or* Rogue you control
 * (Latchkey Faerie is a non-Goblin Rogue), ignores other creatures, and is optional.
 */
class AuntiesSnitchScenarioTest : ScenarioTestBase() {

    private fun board(attacker: String) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInGraveyard(1, "Auntie's Snitch")
        .withCardOnBattlefield(1, attacker)
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Swamp")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun ScenarioTestBase.TestGame.connectWith(attacker: String) {
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(mapOf(attacker to 2)).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        declareNoBlockers().error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
    }

    private fun ScenarioTestBase.TestGame.resolveUntilYesNo() {
        var guard = 0
        while (state.pendingDecision !is YesNoDecision && guard++ < 20) resolveStack()
    }

    init {
        test("a Rogue you control connecting lets you return it from the graveyard to your hand") {
            val game = board("Latchkey Faerie")
            game.connectWith("Latchkey Faerie")
            game.resolveUntilYesNo()

            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 17
            game.isInHand(1, "Auntie's Snitch") shouldBe true
            game.isInGraveyard(1, "Auntie's Snitch") shouldBe false
        }

        test("a Goblin you control connecting triggers it too, and declining leaves it in the graveyard") {
            val game = board("Adder-Staff Boggart")
            game.connectWith("Adder-Staff Boggart")
            game.resolveUntilYesNo()

            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Auntie's Snitch") shouldBe true
        }

        test("a creature that is neither Goblin nor Rogue does not trigger it") {
            val game = board("Grizzly Bears")
            game.connectWith("Grizzly Bears")
            game.resolveStack()

            game.getPendingDecision().shouldBeNull()
            game.getLifeTotal(2) shouldBe 18
            game.isInGraveyard(1, "Auntie's Snitch") shouldBe true
        }

        test("can't block") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Auntie's Snitch")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Auntie's Snitch" to listOf("Grizzly Bears"))).error shouldNotBe null
        }
    }
}
