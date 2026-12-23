package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Traitor's Clutch — +1/+0, becomes black, and gains shadow until end of turn; flashback {1}{B}. */
class TraitorsClutchScenarioTest : ScenarioTestBase() {

    private fun board(swamps: Int) = scenario()
        .withPlayers("P1", "P2")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardOnBattlefield(2, "Hill Giant")
        .withLandsOnBattlefield(1, "Swamp", swamps)
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Swamp")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("the creature is a black 3/2 with shadow, until end of turn") {
            val game = board(swamps = 5).withCardInHand(1, "Traitor's Clutch").build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(1, "Traitor's Clutch", bears).error shouldBe null
            game.resolveStack()

            val boosted = game.state.projectedState
            boosted.getPower(bears) shouldBe 3
            boosted.getToughness(bears) shouldBe 2
            withClue("black replaces green") { boosted.getColors(bears) shouldBe setOf("BLACK") }
            boosted.hasKeyword(bears, Keyword.SHADOW) shouldBe true
            game.isInGraveyard(1, "Traitor's Clutch") shouldBe true

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            val expired = game.state.projectedState
            expired.getPower(bears) shouldBe 2
            expired.getColors(bears) shouldBe setOf("GREEN")
            expired.hasKeyword(bears, Keyword.SHADOW) shouldBe false
        }

        test("a creature without shadow can't block it, but one with shadow can") {
            val game = board(swamps = 5)
                .withCardInHand(1, "Traitor's Clutch")
                .withCardOnBattlefield(2, "Looter il-Kor")
                .build()
            game.castSpell(1, "Traitor's Clutch", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldNotBe null
            game.declareBlockers(mapOf("Looter il-Kor" to listOf("Grizzly Bears"))).error shouldBe null
        }

        test("cast after blocks, the creature stays blocked and the bonus counts in combat") {
            val game = board(swamps = 5).withCardInHand(1, "Traitor's Clutch").build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldBe null

            game.castSpell(1, "Traitor's Clutch", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            game.getLifeTotal(2) shouldBe 20
            withClue("3 power kills the 3/3 blocker") { game.isInGraveyard(2, "Hill Giant") shouldBe true }
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }

        test("flashback {1}{B} casts it from the graveyard, then exiles it") {
            val game = board(swamps = 2).withCardInGraveyard(1, "Traitor's Clutch").build()
            val bears = game.findPermanent("Grizzly Bears")!!

            // Two Swamps can't pay {4}{B}, so a legal cast proves the flashback cost was used.
            game.execute(
                CastSpell(
                    playerId = game.player1Id,
                    cardId = game.findCardsInGraveyard(1, "Traitor's Clutch").single(),
                    targets = listOf(ChosenTarget.Permanent(bears)),
                    useAlternativeCost = true,
                    alternativeCostType = AlternativeCostType.FLASHBACK,
                ),
            ).error shouldBe null
            game.resolveStack()

            game.state.projectedState.hasKeyword(bears, Keyword.SHADOW) shouldBe true
            game.isInGraveyard(1, "Traitor's Clutch") shouldBe false
            game.isInExile(1, "Traitor's Clutch") shouldBe true
        }
    }
}
