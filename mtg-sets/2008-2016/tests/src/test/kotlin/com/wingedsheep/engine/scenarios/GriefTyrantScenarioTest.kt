package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Grief Tyrant (SHM #189) — {5}{B/R} Creature — Horror 8/8.
 *
 *   This creature enters with four -1/-1 counters on it.
 *   When this creature dies, put a -1/-1 counter on target creature for each -1/-1 counter on this
 *   creature.
 *
 * The dies trigger resolves with the Tyrant in the graveyard, so the count is last-known
 * information: every -1/-1 counter it had, including extra ones that killed it.
 */
class GriefTyrantScenarioTest : ScenarioTestBase() {

    private val wither = card("Grief Tyrant Test Wither") {
        manaCost = "{B}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 4, creature)
        }
    }

    private val murder = card("Grief Tyrant Test Murder") {
        manaCost = "{B}"
        typeLine = "Instant"
        spell { effect = Effects.Destroy(target(TargetFilter.Creature)) }
    }

    private val colossus = card("Grief Tyrant Test Colossus") {
        manaCost = "{8}"
        typeLine = "Creature — Giant"
        power = 10
        toughness = 10
    }

    init {
        cardRegistry.register(wither)
        cardRegistry.register(murder)
        cardRegistry.register(colossus)

        fun TestGame.minusCounters(id: EntityId): Int =
            state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0

        fun TestGame.castTyrant() {
            castSpell(1, "Grief Tyrant").error shouldBe null
            resolveStack()
        }

        fun baseGame(killSpell: String) = scenario()
            .withPlayers("P1", "P2")
            .withCardInHand(1, "Grief Tyrant")
            .withCardInHand(1, killSpell)
            .withLandsOnBattlefield(1, "Swamp", 6)
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardOnBattlefield(2, "Grief Tyrant Test Colossus")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("enters with four -1/-1 counters, a 4/4") {
            val game = baseGame("Grief Tyrant Test Murder")
            game.castTyrant()

            val tyrant = game.findPermanent("Grief Tyrant")!!
            game.minusCounters(tyrant) shouldBe 4
            game.state.projectedState.getPower(tyrant) shouldBe 4
            game.state.projectedState.getToughness(tyrant) shouldBe 4
        }

        test("destroyed with four counters: four -1/-1 counters on the chosen target") {
            val game = baseGame("Grief Tyrant Test Murder")
            game.castTyrant()
            val tyrant = game.findPermanent("Grief Tyrant")!!
            val colossus = game.findPermanent("Grief Tyrant Test Colossus")!!

            game.castSpell(1, "Grief Tyrant Test Murder", tyrant).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grief Tyrant") shouldBe true

            withClue("two legal targets (Bears and Colossus), so the controller chooses") {
                game.hasPendingDecision() shouldBe true
            }
            game.selectTargets(listOf(colossus)).error shouldBe null
            game.resolveStack()

            game.minusCounters(colossus) shouldBe 4
            game.state.projectedState.getPower(colossus) shouldBe 6
            game.isInGraveyard(1, "Grizzly Bears") shouldBe false
        }

        test("counters that kill it still count: eight last-known counters land on the target") {
            val game = baseGame("Grief Tyrant Test Wither")
            game.castTyrant()
            val tyrant = game.findPermanent("Grief Tyrant")!!
            val colossus = game.findPermanent("Grief Tyrant Test Colossus")!!

            game.castSpell(1, "Grief Tyrant Test Wither", tyrant).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grief Tyrant") shouldBe true

            game.selectTargets(listOf(colossus)).error shouldBe null
            game.resolveStack()

            withClue("4 from entering + 4 from the wither, read after it left the battlefield") {
                game.minusCounters(colossus) shouldBe 8
            }
            game.state.projectedState.getToughness(colossus) shouldBe 2
        }
    }
}
