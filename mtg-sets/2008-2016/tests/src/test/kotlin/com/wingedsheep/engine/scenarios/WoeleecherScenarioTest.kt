package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Woeleecher (SHM #27) — "{W}, {T}: Remove a -1/-1 counter from target creature. If you do, you
 * gain 2 life."
 *
 * The life gain is gated on a counter actually coming off: a target without a -1/-1 counter is
 * legal, but resolving against it gains nothing.
 */
class WoeleecherScenarioTest : ScenarioTestBase() {
    init {
        val abilityId = cardRegistry.getCard("Woeleecher")!!.script.activatedAbilities.single().id

        fun TestGame.minusCounters(id: EntityId) =
            state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0

        fun setup() = scenario()
            .withPlayers("P1", "P2")
            .withCardOnBattlefield(1, "Woeleecher")
            .withLandsOnBattlefield(1, "Plains", 1)
            .withCardOnBattlefield(2, "Hill Giant")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("removes a -1/-1 counter from the target and gains 2 life") {
            val game = setup()
            val giant = game.findPermanent("Hill Giant")!!
            game.state = game.state.updateEntity(giant) { c ->
                c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(CounterType.MINUS_ONE_MINUS_ONE, 2))
            }

            game.execute(
                ActivateAbility(game.player1Id, game.findPermanent("Woeleecher")!!, abilityId, listOf(ChosenTarget.Permanent(giant)))
            ).error shouldBe null
            game.resolveStack()

            withClue("exactly one -1/-1 counter comes off") { game.minusCounters(giant) shouldBe 1 }
            withClue("the controller gains 2 life") { game.getLifeTotal(1) shouldBe 22 }
        }

        test("a target with no -1/-1 counter gains no life") {
            val game = setup()
            val giant = game.findPermanent("Hill Giant")!!

            game.execute(
                ActivateAbility(game.player1Id, game.findPermanent("Woeleecher")!!, abilityId, listOf(ChosenTarget.Permanent(giant)))
            ).error shouldBe null
            game.resolveStack()

            withClue("no counter was removed, so no life is gained") { game.getLifeTotal(1) shouldBe 20 }
        }
    }
}
