package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Stonebrow, Krosan Hero (TSP #247) — {3}{R}{G} 4/4 legendary Centaur Warrior with trample.
 *
 * "Whenever a creature you control with trample attacks, it gets +2/+2 until end of turn."
 */
class StonebrowKrosanHeroScenarioTest : ScenarioTestBase() {

    private fun TestGame.stats(name: String): Pair<Int?, Int?> {
        val id = findPermanent(name)!!
        return state.projectedState.getPower(id) to state.projectedState.getToughness(id)
    }

    init {
        test("Stonebrow and other attacking tramplers get +2/+2 until end of turn; others don't") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Stonebrow, Krosan Hero")
                .withCardOnBattlefield(1, "War Mammoth")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(
                mapOf("Stonebrow, Krosan Hero" to 2, "War Mammoth" to 2, "Hill Giant" to 2)
            ).error shouldBe null
            withClue("one trigger per attacking trampler") { game.state.stack.size shouldBe 2 }
            game.resolveStack()

            withClue("Stonebrow pumps itself") { game.stats("Stonebrow, Krosan Hero") shouldBe (6 to 6) }
            withClue("another trampler is pumped") { game.stats("War Mammoth") shouldBe (5 to 5) }
            withClue("no trample, no pump") { game.stats("Hill Giant") shouldBe (3 to 3) }

            game.passUntilPhase(Phase.ENDING, Step.CLEANUP)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            withClue("the pump ends at end of turn") {
                game.stats("Stonebrow, Krosan Hero") shouldBe (4 to 4)
                game.stats("War Mammoth") shouldBe (3 to 3)
            }
        }

        test("a creature with granted trample counts, and a trampler that stays home isn't pumped") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Stonebrow, Krosan Hero")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardAttachedTo(1, "Primal Frenzy", "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.resolveStack()

            game.stats("Hill Giant") shouldBe (5 to 5)
            game.stats("Stonebrow, Krosan Hero") shouldBe (4 to 4)
        }

        test("an opponent's attacking trampler doesn't trigger it") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Stonebrow, Krosan Hero")
                .withCardOnBattlefield(2, "War Mammoth")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("War Mammoth" to 1)).error shouldBe null

            game.state.stack.size shouldBe 0
            game.stats("War Mammoth") shouldBe (3 to 3)
        }

        test("losing trample in response doesn't stop the pump") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Stonebrow, Krosan Hero")
                .withCardOnBattlefield(1, "War Mammoth")
                .withCardInHand(1, "Ovinize")
                .withLandsOnBattlefield(1, "Island", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("War Mammoth" to 2)).error shouldBe null
            val mammoth = game.findPermanent("War Mammoth")!!
            game.castSpell(1, "Ovinize", mammoth).error shouldBe null
            game.resolveStack()

            game.state.projectedState.hasKeyword(mammoth, Keyword.TRAMPLE) shouldBe false
            withClue("0/1 from Ovinize, then +2/+2") { game.stats("War Mammoth") shouldBe (2 to 3) }
        }
    }
}
