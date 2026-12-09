package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.KithkinSpellduster
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Kithkin Spellduster (EVE #8) — {4}{W} Creature — Kithkin Wizard 2/3.
 *
 *   Flying
 *   {1}{W}, Sacrifice this creature: Destroy target enchantment.
 *   Persist
 */
class KithkinSpelldusterScenarioTest : ScenarioTestBase() {

    private val abilityId = KithkinSpellduster.activatedAbilities.first().id

    init {
        test("sacrifices to destroy an enchantment, then persists back as a 1/2") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Kithkin Spellduster")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(2, "Glorious Anthem")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val duster = game.findPermanent("Kithkin Spellduster")!!
            fun activate(target: EntityId) = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = duster,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Permanent(target)),
                )
            )

            withClue("Grizzly Bears isn't an enchantment") {
                activate(game.findPermanent("Grizzly Bears")!!).error shouldNotBe null
            }

            activate(game.findPermanent("Glorious Anthem")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Glorious Anthem") shouldBe true
            val returned = game.findPermanent("Kithkin Spellduster")
            withClue("persist returns the Spellduster with a -1/-1 counter") {
                returned shouldNotBe null
                game.state.getEntity(returned!!)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
                game.state.projectedState.getPower(returned) shouldBe 1
                game.state.projectedState.getToughness(returned) shouldBe 2
            }
        }
    }
}
