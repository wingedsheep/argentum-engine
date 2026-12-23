package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Phantom Wurm (TSP #211) — "This creature enters with four +1/+1 counters on it. If damage would be
 * dealt to this creature, prevent that damage. Remove a +1/+1 counter from this creature."
 */
class PhantomWurmScenarioTest : ScenarioTestBase() {

    init {
        fun board() = scenario().withPlayers("Player1", "Player2")
            .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        fun TestGame.wurm() = findPermanent("Phantom Wurm")!!

        fun TestGame.counters() =
            state.getEntity(wurm())?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

        fun TestGame.damage() = state.getEntity(wurm())?.get<DamageComponent>()?.amount ?: 0

        /** A Wurm placed straight onto the battlefield skips its enters-with clause. */
        fun TestGame.seedCounters(amount: Int) {
            state = state.updateEntity(wurm()) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to amount)))
            }
        }

        fun TestGame.attackIntoDoubleBlock() {
            passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            declareAttackers(mapOf("Phantom Wurm" to 2)).error shouldBe null
            passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            declareBlockers(
                mapOf(
                    "Grizzly Bears" to listOf("Phantom Wurm"),
                    "Raging Goblin" to listOf("Phantom Wurm"),
                )
            ).error shouldBe null
            passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
        }

        test("enters as a 6/4, then a burn spell is prevented at the cost of one counter") {
            val game = board()
                .withCardInHand(1, "Phantom Wurm")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()

            game.castSpell(1, "Phantom Wurm").error shouldBe null
            game.resolveStack()
            game.counters() shouldBe 4
            game.state.projectedState.getPower(game.wurm()) shouldBe 6
            game.state.projectedState.getToughness(game.wurm()) shouldBe 4

            game.castSpell(1, "Lightning Bolt", game.wurm()).error shouldBe null
            game.resolveStack()
            withClue("one counter, not one per point of damage") { game.counters() shouldBe 3 }
            game.damage() shouldBe 0
        }

        test("simultaneous damage from two blockers is all prevented and removes only one counter") {
            val game = board()
                .withCardOnBattlefield(1, "Phantom Wurm")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Raging Goblin")
                .build()
            game.seedCounters(4)

            game.attackIntoDoubleBlock()

            game.counters() shouldBe 3
            game.damage() shouldBe 0
        }

        test("unpreventable damage is dealt and a counter is still removed") {
            val game = board()
                .withCardOnBattlefield(1, "Phantom Wurm")
                .withCardOnBattlefield(2, "Leyline of Punishment")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            game.seedCounters(4)

            game.castSpell(1, "Shock", game.wurm()).error shouldBe null
            game.resolveStack()

            game.counters() shouldBe 3
            withClue("a 5/3 with 2 damage survives") { game.damage() shouldBe 2 }
        }

        test("unpreventable damage from two blockers is all dealt but still removes only one counter") {
            val game = board()
                .withCardOnBattlefield(1, "Phantom Wurm")
                .withCardOnBattlefield(2, "Leyline of Punishment")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Raging Goblin")
                .build()
            game.seedCounters(5)

            game.attackIntoDoubleBlock()

            game.counters() shouldBe 4
            withClue("2 from the Bears and 1 from the Goblin") { game.damage() shouldBe 3 }
        }

        test("with no counters left, damage is still prevented") {
            val game = board()
                .withCardOnBattlefield(1, "Phantom Wurm")
                .withCardOnBattlefield(1, "Glorious Anthem")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()

            game.counters() shouldBe 0
            game.castSpell(1, "Lightning Bolt", game.wurm()).error shouldBe null
            game.resolveStack()

            withClue("the 3/1 survives the Bolt") { game.isOnBattlefield("Phantom Wurm") shouldBe true }
            game.damage() shouldBe 0
        }

        test("losing its last counter kills it") {
            val game = board()
                .withCardOnBattlefield(1, "Phantom Wurm")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            game.seedCounters(1)

            game.castSpell(1, "Shock", game.wurm()).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Phantom Wurm") shouldBe true
        }
    }
}
