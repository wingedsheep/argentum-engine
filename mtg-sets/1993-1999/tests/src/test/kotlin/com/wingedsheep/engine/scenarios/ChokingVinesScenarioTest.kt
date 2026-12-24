package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class ChokingVinesScenarioTest : ScenarioTestBase() {
    init {
        test("an attacker with no blocker deals no combat damage after becoming blocked") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Choking Vines")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castXSpell(1, "Choking Vines", 1, bears).error shouldNotBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.castXSpell(1, "Choking Vines", 1, bears).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.getLifeTotal(2) shouldBe 20
        }

        test("each of X attackers is dealt 1 damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardInHand(1, "Choking Vines")
                .withLandsOnBattlefield(1, "Forest", 3)
                .build()
            val targets = listOf("Grizzly Bears", "Llanowar Elves").map { game.findPermanent(it)!! }
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Llanowar Elves" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Choking Vines").single(),
                targets.map { ChosenTarget.Permanent(it) }, xValue = 2
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Llanowar Elves") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
