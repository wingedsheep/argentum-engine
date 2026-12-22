package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Deepchannel Mentor (SHM #35) — {5}{U} Creature — Merfolk Rogue 2/2.
 * "Blue creatures you control can't be blocked."
 */
class DeepchannelMentorScenarioTest : ScenarioTestBase() {

    init {
        test("your blue creatures can't be blocked; your nonblue creatures can") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Deepchannel Mentor", summoningSickness = false)
                .withCardOnBattlefield(1, "Coral Merfolk", summoningSickness = false)
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                .withCardOnBattlefield(2, "Wall of Air", summoningSickness = false)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(
                mapOf("Deepchannel Mentor" to 2, "Coral Merfolk" to 2, "Grizzly Bears" to 2)
            ).error shouldBe null
            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

            withClue("the blue Merfolk can't be blocked") {
                game.declareBlockers(mapOf("Wall of Air" to listOf("Coral Merfolk"))).error shouldNotBe null
            }
            withClue("the Mentor itself is blue") {
                game.declareBlockers(mapOf("Wall of Air" to listOf("Deepchannel Mentor"))).error shouldNotBe null
            }
            withClue("the green Bears can be blocked") {
                game.declareBlockers(mapOf("Wall of Air" to listOf("Grizzly Bears"))).error shouldBe null
            }
        }

        test("an opponent's blue creature can still be blocked") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Deepchannel Mentor", summoningSickness = false)
                .withCardOnBattlefield(1, "Wall of Air", summoningSickness = false)
                .withCardOnBattlefield(2, "Coral Merfolk", summoningSickness = false)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Coral Merfolk" to 1)).error shouldBe null
            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

            game.declareBlockers(mapOf("Wall of Air" to listOf("Coral Merfolk"))).error shouldBe null
        }

        test("a creature turned blue can't be blocked, and a blue one turned another colour can") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Deepchannel Mentor", summoningSickness = false)
                .withCardOnBattlefield(1, "Coral Merfolk", summoningSickness = false)
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                .withCardOnBattlefield(2, "Wall of Air", summoningSickness = false)
                .withCardInHand(1, "Cerulean Wisps")
                .withCardInHand(1, "Crimson Wisps")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Cerulean Wisps", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Crimson Wisps", game.findPermanent("Coral Merfolk")!!).error shouldBe null
            game.resolveStack()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Coral Merfolk" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

            withClue("the Bears are blue this turn") {
                game.declareBlockers(mapOf("Wall of Air" to listOf("Grizzly Bears"))).error shouldNotBe null
            }
            withClue("the Merfolk is red this turn") {
                game.declareBlockers(mapOf("Wall of Air" to listOf("Coral Merfolk"))).error shouldBe null
            }
        }
    }
}
