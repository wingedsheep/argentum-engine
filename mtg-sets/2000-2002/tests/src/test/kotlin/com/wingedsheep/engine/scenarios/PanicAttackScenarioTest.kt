package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Panic Attack (PCY) — up to three target creatures can't block this turn. */
class PanicAttackScenarioTest : ScenarioTestBase() {
    init {
        test("the targeted creatures can't block; an untargeted one still can") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Panic Attack")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Giant Spider")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            val spell = game.findCardsInHand(1, "Panic Attack").single()

            game.execute(
                CastSpell(game.player1Id, spell, listOf(ChosenTarget.Permanent(bears), ChosenTarget.Permanent(giant)))
            ).error shouldBe null
            game.resolveStack()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Craw Wurm" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            withClue("the targeted creatures can't block") {
                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Craw Wurm"))).error shouldNotBe null
                game.declareBlockers(mapOf("Hill Giant" to listOf("Craw Wurm"))).error shouldNotBe null
            }
            withClue("the untargeted Giant Spider can") {
                game.declareBlockers(mapOf("Giant Spider" to listOf("Craw Wurm"))).error shouldBe null
            }
        }
    }
}
