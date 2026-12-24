package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class YidrisMaelstromWielderScenarioTest : ScenarioTestBase() {
    init {
        test("combat damage grants a separate cascade trigger to a spell cast from hand") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Yidris, Maelstrom Wielder")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInLibrary(1, "Llanowar Elves")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Yidris, Maelstrom Wielder" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.state.stack.size shouldBe 2
        }

        test("without combat damage a spell has no cascade") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Yidris, Maelstrom Wielder")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInLibrary(1, "Llanowar Elves")
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.state.stack.size shouldBe 1
        }

        test("the cascade exiles down to a cheaper card and casts it free") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Yidris, Maelstrom Wielder")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInLibrary(1, "Llanowar Elves")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Yidris, Maelstrom Wielder" to 2)).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            repeat(6) {
                if (game.state.pendingDecision is YesNoDecision) game.answerYesNo(true).error shouldBe null
                game.resolveStack()
            }
            game.isOnBattlefield("Llanowar Elves") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
