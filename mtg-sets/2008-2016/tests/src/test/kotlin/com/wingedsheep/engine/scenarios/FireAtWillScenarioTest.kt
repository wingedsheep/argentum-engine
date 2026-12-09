package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Fire at Will (EVE #140) — {R/W}{R/W}{R/W} Instant.
 *
 *   Fire at Will deals 3 damage divided as you choose among one, two, or three target attacking
 *   or blocking creatures.
 */
class FireAtWillScenarioTest : ScenarioTestBase() {

    init {
        test("divides 3 damage among a blocker and an attacker, and can't target a creature out of combat") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInHand(1, "Fire at Will")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val wurm = game.findPermanent("Craw Wurm")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            val fireAtWill = game.findCardsInHand(1, "Fire at Will").single()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Craw Wurm" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Craw Wurm"))).error shouldBe null
            game.passPriority() // the defender passes; the attacker gets priority in the same step

            withClue("Hill Giant is neither attacking nor blocking") {
                game.execute(
                    CastSpell(
                        game.player1Id, fireAtWill,
                        listOf(ChosenTarget.Permanent(giant)),
                        damageDistribution = mapOf(giant to 3),
                    )
                ).error shouldNotBe null
            }

            game.execute(
                CastSpell(
                    game.player1Id, fireAtWill,
                    listOf(ChosenTarget.Permanent(bears), ChosenTarget.Permanent(wurm)),
                    damageDistribution = mapOf(bears to 2, wurm to 1),
                )
            ).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Craw Wurm") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
        }
    }
}
