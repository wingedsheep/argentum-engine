package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario test for Protean Hydra (M10 #200, reprinted M11 #194) — {X}{G} Creature — Hydra, 0/0.
 *
 *   This creature enters with X +1/+1 counters on it.
 *   If damage would be dealt to this creature, prevent that damage and remove that many +1/+1
 *   counters from it.
 *   Whenever a +1/+1 counter is removed from this creature, put two +1/+1 counters on it at the
 *   beginning of the next end step.
 *
 * The case the per-counter trigger exists for: Shock removes two counters at once, which is two
 * triggers and so four counters back at the end step — a "one or more" reading would give two.
 */
class ProteanHydraScenarioTest : ScenarioTestBase() {

    init {
        fun counters(game: TestGame, id: EntityId): Int =
            game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

        context("Protean Hydra") {

            test("each removed counter comes back as two at the next end step") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Protean Hydra")
                    .withCardInHand(1, "Shock")
                    .withLandsOnBattlefield(1, "Forest", 4)
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castXSpell(1, "Protean Hydra", 3).error shouldBe null
                game.resolveStack()
                val hydra = game.findPermanent("Protean Hydra")!!
                withClue("X=3 means three +1/+1 counters") { counters(game, hydra) shouldBe 3 }

                game.castSpell(1, "Shock", hydra).error shouldBe null
                game.resolveStack()

                withClue("Shock's 2 damage is prevented and removes two counters") {
                    counters(game, hydra) shouldBe 1
                    game.isOnBattlefield("Protean Hydra") shouldBe true
                }

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()

                withClue("two counters removed = two triggers = four counters back") {
                    counters(game, hydra) shouldBe 5
                }
            }

            test("damage at least its counter count kills it, with no counters coming back") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Protean Hydra")
                    .withCardInHand(1, "Lightning Bolt")
                    .withLandsOnBattlefield(1, "Forest", 3)
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castXSpell(1, "Protean Hydra", 2).error shouldBe null
                game.resolveStack()
                val hydra = game.findPermanent("Protean Hydra")!!

                game.castSpell(1, "Lightning Bolt", hydra).error shouldBe null
                game.resolveStack()

                withClue("both counters go, leaving a 0/0 that dies to the state-based action") {
                    game.isOnBattlefield("Protean Hydra") shouldBe false
                    game.isInGraveyard(1, "Protean Hydra") shouldBe true
                }
            }
        }
    }
}
