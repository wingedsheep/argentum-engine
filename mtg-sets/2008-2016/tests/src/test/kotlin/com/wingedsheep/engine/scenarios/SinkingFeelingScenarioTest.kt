package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Sinking Feeling (SHM #51) — Enchanted creature has
 * "{1}, Put a -1/-1 counter on this creature: Untap this creature."
 *
 * Pins that the granted ability's self-counter cost lands on the enchanted creature (not the
 * Aura), and that only the creature's controller — not the Aura's — can activate it
 * (2008-05-01 ruling).
 */
class SinkingFeelingScenarioTest : ScenarioTestBase() {

    private val untapAbilityId by lazy {
        cardRegistry.requireCard("Sinking Feeling").script.staticAbilities
            .filterIsInstance<GrantActivatedAbility>().first().ability.id
    }

    private fun TestGame.minusCounters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0

    private fun boardWithOpposingBears() = scenario()
        .withPlayers("Caster", "Victim")
        .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
        .withCardAttachedTo(1, "Sinking Feeling", "Grizzly Bears")
        .withLandsOnBattlefield(1, "Island", 1)
        .withLandsOnBattlefield(2, "Island", 1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("the enchanted creature's controller pays {1} and a -1/-1 counter on it to untap it") {
            val game = boardWithOpposingBears().withActivePlayer(2).build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.execute(
                ActivateAbility(playerId = game.player2Id, sourceId = bears, abilityId = untapAbilityId)
            ).error shouldBe null
            game.minusCounters(bears) shouldBe 1

            game.resolveStack()
            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe false
            game.state.projectedState.getPower(bears) shouldBe 1
            game.state.projectedState.getToughness(bears) shouldBe 1
        }

        test("the Aura's controller can't activate the ability it granted") {
            val game = boardWithOpposingBears().withActivePlayer(1).build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.execute(
                ActivateAbility(playerId = game.player1Id, sourceId = bears, abilityId = untapAbilityId)
            ).error shouldNotBe null
            game.minusCounters(bears) shouldBe 0
            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
        }
    }
}
