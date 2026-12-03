package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Phyrexian Rebirth (MBS #15) — "Destroy all creatures, then create an X/X colorless Phyrexian
 * Horror artifact creature token, where X is the number of creatures destroyed this way."
 *
 * X counts only creatures actually destroyed: an indestructible creature survives and isn't counted.
 */
class PhyrexianRebirthScenarioTest : ScenarioTestBase() {
    init {
        test("the Horror's size is the number of creatures actually destroyed") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Memnite")
                .withCardOnBattlefield(2, "Darksteel Myr")
                .withCardInHand(1, "Phyrexian Rebirth")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Phyrexian Rebirth").error shouldBe null
            game.resolveStack()

            withClue("every destructible creature died") {
                game.isOnBattlefield("Hill Giant") shouldBe false
                game.isOnBattlefield("Grizzly Bears") shouldBe false
                game.isOnBattlefield("Memnite") shouldBe false
            }
            withClue("the indestructible Darksteel Myr survives") {
                game.isOnBattlefield("Darksteel Myr") shouldBe true
            }

            val horror = game.findPermanent("Phyrexian Horror Token").shouldNotBeNull()
            withClue("X = 3: Darksteel Myr wasn't destroyed, so it isn't counted") {
                game.state.projectedState.getPower(horror) shouldBe 3
                game.state.projectedState.getToughness(horror) shouldBe 3
            }
            withClue("the token is a colorless artifact creature") {
                game.state.projectedState.isCreature(horror) shouldBe true
                game.state.projectedState.hasType(horror, "ARTIFACT") shouldBe true
                game.state.projectedState.getColors(horror) shouldBe emptySet()
            }
        }

        test("with no creatures destroyed, the 0/0 Horror dies to state-based actions") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(2, "Darksteel Myr")
                .withCardInHand(1, "Phyrexian Rebirth")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Phyrexian Rebirth").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Darksteel Myr") shouldBe true
            game.findPermanent("Phyrexian Horror Token") shouldBe null
        }
    }
}
