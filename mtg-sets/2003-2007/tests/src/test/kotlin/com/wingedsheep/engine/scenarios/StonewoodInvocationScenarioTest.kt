package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Stonewood Invocation — split second; target creature gets +5/+5 and gains shroud until end of turn.
 */
class StonewoodInvocationScenarioTest : ScenarioTestBase() {

    private fun build() = scenario()
        .withPlayers("Caster", "Opponent")
        .withCardInHand(1, "Stonewood Invocation")
        .withLandsOnBattlefield(1, "Forest", 4)
        .withCardOnBattlefield(1, "Hill Giant")
        .withCardInHand(2, "Lightning Bolt")
        .withLandsOnBattlefield(2, "Mountain", 1)
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("+5/+5 and shroud, both gone next turn") {
            val game = build()
            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Stonewood Invocation", giant).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(giant) shouldBe 8
            game.state.projectedState.getToughness(giant) shouldBe 8
            game.state.projectedState.hasKeyword(giant, Keyword.SHROUD) shouldBe true

            // The stack is empty, so only shroud stops the Bolt.
            game.passPriority()
            game.state.stack.isEmpty() shouldBe true
            game.state.priorityPlayerId shouldBe game.player2Id
            game.castSpell(2, "Lightning Bolt", giant).error shouldNotBe null

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.getPower(giant) shouldBe 3
            game.state.projectedState.getToughness(giant) shouldBe 3
            game.state.projectedState.hasKeyword(giant, Keyword.SHROUD) shouldBe false
            game.castSpell(2, "Lightning Bolt", giant).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Hill Giant") shouldBe true
        }

        test("split second: the opponent can't kill the creature in response") {
            val game = build()
            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Stonewood Invocation", giant).error shouldBe null
            game.passPriority()
            game.state.priorityPlayerId shouldBe game.player2Id
            game.castSpell(2, "Lightning Bolt", giant).error shouldNotBe null
            game.resolveStack()
            game.state.projectedState.getToughness(giant) shouldBe 8
        }
    }
}
