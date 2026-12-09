package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Hobgoblin Dragoon (EVE #142) — {2}{R/W} Creature — Goblin Knight 1/2.
 *
 *   Flying, first strike
 */
class HobgoblinDragoonScenarioTest : ScenarioTestBase() {

    init {
        test("a ground creature can't block it") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Hobgoblin Dragoon")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hobgoblin Dragoon" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            withClue("Grizzly Bears has neither flying nor reach") {
                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Hobgoblin Dragoon"))).error shouldNotBe null
            }
        }

        test("blocking a 1/1, it strikes first and takes no damage") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Hobgoblin Dragoon")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val dragoon = game.findPermanent("Hobgoblin Dragoon")!!

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Llanowar Elves" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hobgoblin Dragoon" to listOf("Llanowar Elves"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            game.isInGraveyard(2, "Llanowar Elves") shouldBe true
            withClue("the Elves died in the first-strike step and never dealt damage") {
                (game.state.getEntity(dragoon)?.get<DamageComponent>()?.amount ?: 0) shouldBe 0
            }
        }
    }
}
