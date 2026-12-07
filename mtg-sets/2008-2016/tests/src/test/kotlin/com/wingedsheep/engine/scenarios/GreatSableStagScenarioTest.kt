package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Great Sable Stag (M10) — can't be countered; protection from blue and from black. */
class GreatSableStagScenarioTest : ScenarioTestBase() {
    init {
        test("Cancel can't counter it") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Great Sable Stag")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInHand(2, "Cancel")
                .withLandsOnBattlefield(2, "Island", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Great Sable Stag").error shouldBe null
            game.passPriority()
            game.castSpellTargetingStackSpell(2, "Cancel", "Great Sable Stag").error shouldBe null
            game.resolveStack()

            withClue("the Stag resolved despite Cancel") {
                game.findPermanent("Great Sable Stag") shouldNotBe null
            }
            game.isInGraveyard(2, "Cancel") shouldBe true
        }

        test("protection from black: Doom Blade can't target it") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Great Sable Stag")
                .withCardInHand(2, "Doom Blade")
                .withLandsOnBattlefield(2, "Swamp", 2)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val stag = game.findPermanent("Great Sable Stag")!!

            game.castSpell(2, "Doom Blade", stag).error shouldNotBe null
            game.findPermanent("Great Sable Stag") shouldNotBe null
        }
    }
}
