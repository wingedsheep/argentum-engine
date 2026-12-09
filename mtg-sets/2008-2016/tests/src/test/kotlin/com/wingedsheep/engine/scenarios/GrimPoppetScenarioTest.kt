package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.shm.cards.GrimPoppet
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Grim Poppet (SHM #252) — {7} Artifact Creature — Scarecrow 4/4.
 *
 *   This creature enters with three -1/-1 counters on it.
 *   Remove a -1/-1 counter from this creature: Put a -1/-1 counter on another target creature.
 */
class GrimPoppetScenarioTest : ScenarioTestBase() {

    private val abilityId = GrimPoppet.activatedAbilities.first().id

    init {
        test("enters as a 1/1 and moves its -1/-1 counters onto another creature") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Grim Poppet")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Grim Poppet").error shouldBe null
            game.resolveStack()

            val poppet = game.findPermanent("Grim Poppet")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            fun counters(id: EntityId) = game.state.getEntity(id)?.get<CountersComponent>()
                ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0
            fun move(target: EntityId) = game.execute(
                ActivateAbility(game.player1Id, poppet, abilityId, targets = listOf(ChosenTarget.Permanent(target)))
            )

            withClue("enters with three -1/-1 counters: a 1/1") {
                counters(poppet) shouldBe 3
                game.state.projectedState.getPower(poppet) shouldBe 1
            }

            move(bears).error shouldBe null
            game.resolveStack()
            counters(poppet) shouldBe 2
            counters(bears) shouldBe 1
            game.state.projectedState.getPower(poppet) shouldBe 2

            move(bears).error shouldBe null
            game.resolveStack()
            withClue("two -1/-1 counters kill the 2/2 Bears") {
                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            }
            counters(poppet) shouldBe 1
        }

        test("it can't target itself") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Grim Poppet")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Grim Poppet").error shouldBe null
            game.resolveStack()
            val poppet = game.findPermanent("Grim Poppet")!!

            game.execute(
                ActivateAbility(game.player1Id, poppet, abilityId, targets = listOf(ChosenTarget.Permanent(poppet)))
            ).error shouldNotBe null
        }
    }
}
