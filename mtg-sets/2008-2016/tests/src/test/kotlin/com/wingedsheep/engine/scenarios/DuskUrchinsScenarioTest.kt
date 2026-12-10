package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Dusk Urchins (SHM #65) — {2}{B} Creature — Ouphe 4/3.
 *
 *   Whenever this creature attacks or blocks, put a -1/-1 counter on it.
 *   When this creature dies, draw a card for each -1/-1 counter on it.
 *
 * The attack/block counter lands before combat damage (so it hits as a 3/2), and the dies trigger
 * resolves with the Urchins in the graveyard, so its draw count is last-known information: every
 * -1/-1 counter it had, including the ones that killed it.
 */
class DuskUrchinsScenarioTest : ScenarioTestBase() {

    private val shot = card("Dusk Urchins Test Shot") {
        manaCost = "{G}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 3, creature)
        }
    }

    init {
        cardRegistry.register(shot)

        fun TestGame.urchinCounters(): Int {
            val id = findPermanent("Dusk Urchins")!!
            return state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0
        }

        test("attacking puts the counter on before damage, so it hits as a 3/2") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Dusk Urchins")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Dusk Urchins" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            withClue("the attack trigger already resolved") { game.urchinCounters() shouldBe 1 }
            game.declareNoBlockers().error shouldBe null

            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            game.getLifeTotal(2) shouldBe 17
        }

        test("dying in combat after blocking draws one card for its one counter") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Dusk Urchins")
                .withCardInLibrary(2, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Dusk Urchins" to listOf("Grizzly Bears"))).error shouldBe null
            val handBefore = game.handSize(2)

            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            withClue("a 3/2 after its block counter, the Urchins dies to the Bears' 2 damage") {
                game.isInGraveyard(2, "Dusk Urchins") shouldBe true
            }
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.handSize(2) shouldBe handBefore + 1
        }

        test("counters that kill it still count: three counters draw three cards (last-known information)") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Dusk Urchins")
                .withCardInHand(1, "Dusk Urchins Test Shot")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val urchins = game.findPermanent("Dusk Urchins")!!
            val handBefore = game.handSize(1)
            game.castSpell(1, "Dusk Urchins Test Shot", urchins).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Dusk Urchins") shouldBe true
            withClue("the shot left hand (-1), then the dies trigger drew one per last-known counter (+3)") {
                game.handSize(1) shouldBe handBefore - 1 + 3
            }
        }
    }
}
