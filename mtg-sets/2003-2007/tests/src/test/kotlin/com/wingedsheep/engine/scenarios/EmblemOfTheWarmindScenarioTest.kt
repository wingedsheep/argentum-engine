package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Emblem of the Warmind — It enchants one creature but gives haste to your whole side. */
class EmblemOfTheWarmindScenarioTest : ScenarioTestBase() {

    init {
        test("every creature you control has haste, and no one else's") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant", summoningSickness = true)
                .withCardOnBattlefield(2, "Wind Drake")
                .withCardInHand(1, "Emblem of the Warmind")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Emblem of the Warmind", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            val projected = game.state.projectedState
            projected.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.HASTE) shouldBe true
            projected.hasKeyword(game.findPermanent("Wind Drake")!!, Keyword.HASTE) shouldBe false
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
        }

        test("it can't enchant an opponent's creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Emblem of the Warmind")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Emblem of the Warmind", game.findPermanent("Grizzly Bears")!!).error shouldNotBe null
        }
    }
}
