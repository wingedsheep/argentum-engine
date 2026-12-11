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
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

/**
 * Kinsbaile Borderguard (MOR #14) — {1}{W}{W} Creature — Kithkin Soldier 1/1.
 *
 *   This creature enters with a +1/+1 counter on it for each other Kithkin you control.
 *   When this creature dies, create a 1/1 white Kithkin Soldier creature token for each counter on it.
 *
 * The entry count sees only your *other* Kithkin; the dies trigger reads the last-known counter
 * total across every counter kind (2008-04-01 ruling), since the Borderguard is already gone when
 * the trigger resolves.
 */
class KinsbaileBorderguardScenarioTest : ScenarioTestBase() {

    private val kithkin = card("Borderguard Test Kithkin") {
        manaCost = "{W}"
        typeLine = "Creature — Kithkin"
        power = 1
        toughness = 1
    }

    private val chargeUp = card("Borderguard Test Charge") {
        manaCost = "{W}"
        typeLine = "Instant"
        spell {
            val permanent = target(TargetFilter.Creature)
            effect = Effects.AddCounters(CounterType.CHARGE, 1, permanent)
        }
    }

    private val kill = card("Borderguard Test Kill") {
        manaCost = "{W}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.Destroy(creature)
        }
    }

    init {
        cardRegistry.register(kithkin)
        cardRegistry.register(chargeUp)
        cardRegistry.register(kill)

        fun TestGame.counters(type: CounterType): Int {
            val id = findPermanent("Kinsbaile Borderguard")!!
            return state.getEntity(id)?.get<CountersComponent>()?.getCount(type) ?: 0
        }

        test("enters with one +1/+1 counter per other Kithkin you control, ignoring opponents' and non-Kithkin") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Borderguard Test Kithkin")
                .withCardOnBattlefield(1, "Borderguard Test Kithkin")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Borderguard Test Kithkin")
                .withCardInHand(1, "Kinsbaile Borderguard")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Kinsbaile Borderguard").error shouldBe null
            game.resolveStack()

            game.counters(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
            game.state.projectedState.getPower(game.findPermanent("Kinsbaile Borderguard")!!) shouldBe 3
        }

        test("with no other Kithkin it enters as a bare 1/1 and dies without making tokens") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Kinsbaile Borderguard")
                .withCardInHand(1, "Borderguard Test Kill")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Kinsbaile Borderguard").error shouldBe null
            game.resolveStack()
            game.counters(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 0

            game.castSpell(1, "Borderguard Test Kill", game.findPermanent("Kinsbaile Borderguard")).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Kinsbaile Borderguard") shouldBe true
            game.findPermanents("Kithkin Soldier Token").shouldBeEmpty()
        }

        test("dying makes one token per last-known counter of any kind, not just +1/+1") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Borderguard Test Kithkin")
                .withCardOnBattlefield(1, "Borderguard Test Kithkin")
                .withCardInHand(1, "Kinsbaile Borderguard")
                .withCardInHand(1, "Borderguard Test Charge")
                .withCardInHand(1, "Borderguard Test Kill")
                .withLandsOnBattlefield(1, "Plains", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Kinsbaile Borderguard").error shouldBe null
            game.resolveStack()
            val borderguard = game.findPermanent("Kinsbaile Borderguard")!!

            game.castSpell(1, "Borderguard Test Charge", borderguard).error shouldBe null
            game.resolveStack()
            game.counters(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
            game.counters(CounterType.CHARGE) shouldBe 1

            game.castSpell(1, "Borderguard Test Kill", borderguard).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Kinsbaile Borderguard") shouldBe true
            withClue("two +1/+1 counters plus one charge counter make three tokens") {
                game.findPermanents("Kithkin Soldier Token").size shouldBe 3
            }
        }
    }
}
