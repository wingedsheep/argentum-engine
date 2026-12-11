package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Pack's Disdain — "Choose a creature type. Target creature gets -1/-1 until end of turn for each
 * permanent of the chosen type you control."
 *
 * The type is chosen on resolution and the count (negated into -N/-N) covers only the caster's
 * permanents of that type — changelings included, the opponent's ignored.
 */
class PacksDisdainScenarioTest : ScenarioTestBase() {
    init {
        test("shrinks the target by the number of permanents you control of the chosen type") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Pack's Disdain")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardOnBattlefield(1, "Raging Goblin")
                .withCardOnBattlefield(1, "Raging Goblin")
                .withCardOnBattlefield(1, "Grizzly Bears")
                // The opponent's Goblin must not count.
                .withCardOnBattlefield(2, "Raging Goblin")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()

            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Pack's Disdain", giant).error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision()
            decision.shouldBeInstanceOf<ChooseOptionDecision>()
            game.submitDecision(OptionChosenResponse(decision.id, decision.options.indexOf("Goblin")))

            withClue("two Goblins you control make the 3/3 Hill Giant a 1/1") {
                game.state.projectedState.getPower(giant) shouldBe 1
                game.state.projectedState.getToughness(giant) shouldBe 1
            }
        }

        test("a changeling counts toward the chosen type and the shrink can kill") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Pack's Disdain")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardOnBattlefield(1, "Raging Goblin")
                .withCardOnBattlefield(1, "Raging Goblin")
                .withCardOnBattlefield(1, "Changeling Berserker")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()

            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Pack's Disdain", giant).error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision()
            decision.shouldBeInstanceOf<ChooseOptionDecision>()
            game.submitDecision(OptionChosenResponse(decision.id, decision.options.indexOf("Goblin")))

            withClue("two Goblins + a changeling give -3/-3 to the 3/3 Hill Giant") {
                game.isOnBattlefield("Hill Giant") shouldBe false
                game.isInGraveyard(2, "Hill Giant") shouldBe true
            }
        }
    }
}
