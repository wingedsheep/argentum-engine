package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Spirit Loop — enchant creature you control; whenever it deals damage, you gain that much life; the
 * Aura returns to hand when put into a graveyard from the battlefield.
 */
class SpiritLoopScenarioTest : ScenarioTestBase() {
    init {
        test("can only enchant a creature you control") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardInHand(1, "Spirit Loop")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .build()
            val theirs = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Spirit Loop", theirs).error.shouldNotBeNull()
        }

        test("combat damage gains life, and the Aura returns to hand when the creature dies") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Spirit Loop", "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 22
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInHand(1, "Spirit Loop") shouldBe true
        }
    }
}
