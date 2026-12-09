package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Ward of Bones (EVE #174) — {6} Artifact.
 *
 *   Each opponent who controls more creatures than you can't cast creature spells. The same is
 *   true for artifacts and enchantments.
 *   Each opponent who controls more lands than you can't play lands.
 *
 * Each lock compares the restricted opponent's own count against Ward's controller's.
 */
class WardOfBonesScenarioTest : ScenarioTestBase() {

    private fun ScenarioTestBase.TestGame.canCast(player: Int, name: String): Boolean {
        val card = findCardsInHand(player, name).single()
        return getLegalActions(player).any { (it.action as? CastSpell)?.cardId == card }
    }

    private fun ScenarioTestBase.TestGame.canPlayLand(player: Int, name: String): Boolean {
        val card = findCardsInHand(player, name).single()
        return getLegalActions(player).any { (it.action as? PlayLand)?.cardId == card }
    }

    init {
        test("an opponent with more creatures can't cast a creature spell, but other spells are fine") {
            val game = scenario()
                .withPlayers("Warden", "Opponent")
                .withCardOnBattlefield(1, "Ward of Bones")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withLandsOnBattlefield(2, "Forest", 4)
                .withCardInHand(2, "Grizzly Bears")
                .withCardInHand(2, "Giant Growth")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.canCast(2, "Grizzly Bears") shouldBe false
            game.castSpell(2, "Grizzly Bears").error shouldNotBe null
            withClue("a noncreature, nonartifact, nonenchantment spell is unaffected") {
                game.canCast(2, "Giant Growth") shouldBe true
            }
        }

        test("an opponent with the same number of creatures casts creature spells normally") {
            val game = scenario()
                .withPlayers("Warden", "Opponent")
                .withCardOnBattlefield(1, "Ward of Bones")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(2, "Forest", 2)
                .withCardInHand(2, "Grizzly Bears")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.canCast(2, "Grizzly Bears") shouldBe true
        }

        test("Ward's controller is never restricted, whatever the counts") {
            val game = scenario()
                .withPlayers("Warden", "Opponent")
                .withCardOnBattlefield(1, "Ward of Bones")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.canCast(1, "Grizzly Bears") shouldBe true
            game.canPlayLand(1, "Forest") shouldBe true
        }

        test("an opponent with more lands can't play a land; with as many, they can") {
            val locked = scenario()
                .withPlayers("Warden", "Opponent")
                .withCardOnBattlefield(1, "Ward of Bones")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withLandsOnBattlefield(2, "Forest", 4)
                .withCardInHand(2, "Forest")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            locked.canPlayLand(2, "Forest") shouldBe false
            val forest = locked.findCardsInHand(2, "Forest").single()
            locked.execute(PlayLand(locked.player2Id, forest)).error shouldNotBe null

            val open = scenario()
                .withPlayers("Warden", "Opponent")
                .withCardOnBattlefield(1, "Ward of Bones")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withLandsOnBattlefield(2, "Forest", 4)
                .withCardInHand(2, "Forest")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            open.canPlayLand(2, "Forest") shouldBe true
        }
    }
}
