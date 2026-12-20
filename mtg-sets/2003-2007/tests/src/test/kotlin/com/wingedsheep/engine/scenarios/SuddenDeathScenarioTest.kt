package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Sudden Death — split second; target creature gets -4/-4 until end of turn.
 */
class SuddenDeathScenarioTest : ScenarioTestBase() {

    private fun build(creature: String) = scenario()
        .withPlayers("Caster", "Opponent")
        .withCardInHand(1, "Sudden Death")
        .withLandsOnBattlefield(1, "Swamp", 3)
        .withCardOnBattlefield(2, creature)
        .withCardInHand(2, "Giant Growth")
        .withLandsOnBattlefield(2, "Forest", 1)
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("a 5/5 is 1/1 until end of turn") {
            val game = build("Gurmag Angler")
            val angler = game.findPermanent("Gurmag Angler")!!
            game.castSpell(1, "Sudden Death", angler).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(angler) shouldBe 1
            game.state.projectedState.getToughness(angler) shouldBe 1

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.getPower(angler) shouldBe 5
            game.state.projectedState.getToughness(angler) shouldBe 5
        }

        test("split second: the opponent can't save the creature in response") {
            val game = build("Hill Giant")
            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Sudden Death", giant).error shouldBe null
            game.passPriority()
            game.castSpell(2, "Giant Growth", giant).error shouldNotBe null
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
    }
}
