package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Aura Gnarlid (ROE #175).
 *
 * "Creatures with power less than this creature's power can't block it. / This creature gets +1/+1
 *  for each Aura on the battlefield."
 *
 * Pins the strict "less than" comparison (an equal-power creature may block) and that the bonus
 * counts an opponent's Aura, raising the blocking bar with it.
 */
class AuraGnarlidScenarioTest : ScenarioTestBase() {

    private val gnarlid = "Aura Gnarlid"

    init {
        test("with no Auras a 1-power creature can't block the 2/2 Gnarlid, a 2-power one can") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, gnarlid, summoningSickness = false)
                .withCardOnBattlefield(2, "Raging Goblin", summoningSickness = false)
                .withCardOnBattlefield(2, "Gray Ogre", summoningSickness = false)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val g = game.findPermanent(gnarlid)!!
            game.state.projectedState.getPower(g) shouldBe 2
            game.state.projectedState.getToughness(g) shouldBe 2

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf(gnarlid to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

            withClue("power 1 is less than the Gnarlid's power 2") {
                game.declareBlockers(mapOf("Raging Goblin" to listOf(gnarlid))).error shouldNotBe null
            }
            withClue("power 2 equals the Gnarlid's power, so it may block") {
                game.declareBlockers(mapOf("Gray Ogre" to listOf(gnarlid))).error shouldBe null
            }
        }

        test("an opponent's Aura grows the Gnarlid and raises the blocking bar") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, gnarlid, summoningSickness = false)
                .withCardOnBattlefield(2, "Raging Goblin", summoningSickness = false)
                .withCardAttachedTo(2, "Holy Strength", "Raging Goblin")
                .withCardOnBattlefield(2, "Gray Ogre", summoningSickness = false)
                .withCardOnBattlefield(2, "Hill Giant", summoningSickness = false)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val g = game.findPermanent(gnarlid)!!
            withClue("+1/+1 for the opponent's Holy Strength") {
                game.state.projectedState.getPower(g) shouldBe 3
                game.state.projectedState.getToughness(g) shouldBe 3
            }

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf(gnarlid to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

            withClue("a 2-power Gray Ogre can no longer block the 3-power Gnarlid") {
                game.declareBlockers(mapOf("Gray Ogre" to listOf(gnarlid))).error shouldNotBe null
            }
            withClue("the enchanted 2/3 Raging Goblin can't block either") {
                game.declareBlockers(mapOf("Raging Goblin" to listOf(gnarlid))).error shouldNotBe null
            }
            withClue("a 3-power Hill Giant may block") {
                game.declareBlockers(mapOf("Hill Giant" to listOf(gnarlid))).error shouldBe null
            }
        }
    }
}
