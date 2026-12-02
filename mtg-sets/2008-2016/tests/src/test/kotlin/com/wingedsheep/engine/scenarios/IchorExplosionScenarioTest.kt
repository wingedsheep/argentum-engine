package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Ichor Explosion (NPH #64) — "As an additional cost to cast this spell, sacrifice a creature. All
 * creatures get -X/-X until end of turn, where X is the sacrificed creature's power."
 *
 * X comes from the creature's last-known power, and only creatures on the battlefield as the spell
 * resolves shrink.
 */
class IchorExplosionScenarioTest : ScenarioTestBase() {

    private fun TestGame.castExplosion(sacrificed: EntityId?) = execute(
        CastSpell(
            playerId = player1Id,
            cardId = findCardsInHand(1, "Ichor Explosion").single(),
            targets = emptyList(),
            additionalCostPayment = sacrificed?.let { AdditionalCostPayment(sacrificedPermanents = listOf(it)) },
        )
    )

    private fun TestGame.addCounter(creature: EntityId, type: CounterType) {
        state = state.updateEntity(creature) { it.with(CountersComponent().withAdded(type, 1)) }
    }

    private fun board(fodder: String? = "Hill Giant") = scenario()
        .withPlayers("Alice", "Bob")
        .withCardInHand(1, "Ichor Explosion")
        .withCardInHand(1, "Ornithopter")
        .withLandsOnBattlefield(1, "Swamp", 7)
        .apply { if (fodder != null) withCardOnBattlefield(1, fodder) }
        .withCardOnBattlefield(2, "Craw Wurm")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        context("Ichor Explosion") {

            test("creatures shrink by the sacrificed creature's power; later arrivals don't") {
                val game = board()
                game.castExplosion(game.findPermanent("Hill Giant")!!).error shouldBe null
                game.isInGraveyard(1, "Hill Giant") shouldBe true
                game.resolveStack()

                val wurm = game.findPermanent("Craw Wurm")!!
                game.state.projectedState.getPower(wurm) shouldBe 3
                game.state.projectedState.getToughness(wurm) shouldBe 1

                // A 0/2 that enters after resolution keeps its printed size (X = 3 would kill it).
                game.castSpell(1, "Ornithopter").error shouldBe null
                game.resolveStack()
                val ornithopter = game.findPermanent("Ornithopter")!!
                game.state.projectedState.getToughness(ornithopter) shouldBe 2
            }

            test("X includes a +1/+1 counter on the sacrificed creature") {
                val game = board()
                val giant = game.findPermanent("Hill Giant")!!
                game.addCounter(giant, CounterType.PLUS_ONE_PLUS_ONE)
                game.state.projectedState.getPower(giant) shouldBe 4

                game.castExplosion(giant).error shouldBe null
                game.resolveStack()

                // X = 4 kills the 6/4 that X = 3 would leave at 3/1.
                game.isInGraveyard(2, "Craw Wurm") shouldBe true
            }

            test("a sacrificed creature with negative power gives X = 0, not a bonus") {
                val game = board(fodder = "Ornithopter")
                val fodder = game.findPermanent("Ornithopter")!!
                game.addCounter(fodder, CounterType.MINUS_ONE_MINUS_ONE)
                game.state.projectedState.getPower(fodder) shouldBe -1

                game.castExplosion(fodder).error shouldBe null
                game.resolveStack()

                val wurm = game.findPermanent("Craw Wurm")!!
                game.state.projectedState.getPower(wurm) shouldBe 6
                game.state.projectedState.getToughness(wurm) shouldBe 4
            }

            test("can't be cast without sacrificing a creature") {
                val game = board(fodder = null)
                game.castExplosion(null).error shouldNotBe null
                game.isInHand(1, "Ichor Explosion") shouldBe true
            }
        }
    }
}
