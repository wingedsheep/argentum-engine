package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.CantBeSacrificed
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Xathrid Demon (M10 #122) — {3}{B}{B}{B} Creature — Demon 7/7.
 *
 *   Flying, trample
 *   At the beginning of your upkeep, sacrifice a creature other than this creature, then each
 *   opponent loses life equal to the sacrificed creature's power. If you can't sacrifice a
 *   creature, tap this creature and you lose 7 life.
 *
 * Pins the fork (sacrifice is mandatory when possible; the Demon never feeds itself), the drain
 * reading the sacrificed creature's last-known (anthem-boosted) power, and the penalty branch.
 */
class XathridDemonScenarioTest : ScenarioTestBase() {

    init {
        cardRegistry.register(card("Xathrid Test Lock") {
            manaCost = "{3}"
            typeLine = "Enchantment"
            oracleText = "Creatures you control can't be sacrificed."
            staticAbility { ability = CantBeSacrificed(GroupFilter.AllCreaturesYouControl) }
        })

        fun TestGame.isTapped(id: EntityId): Boolean =
            state.getEntity(id)?.has<TappedComponent>() == true

        /** Xathrid Demon on player 1's side, parked at the opponent's end step. */
        fun board(vararg others: String): TestGame {
            var builder = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Xathrid Demon")
            others.forEach { builder = builder.withCardOnBattlefield(1, it) }
            return builder
                .withActivePlayer(2)
                .withPriorityPlayer(2)
                .inPhase(Phase.ENDING, Step.END)
                .build()
        }

        test("sacrifices the chosen creature and drains each opponent for its last-known power") {
            val game = board("Glorious Anthem", "Hill Giant", "Grizzly Bears")
            val demon = game.findPermanent("Xathrid Demon")!!
            val giant = game.findPermanent("Hill Giant")!!

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            val decision = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            withClue("both other creatures are offered; the Demon itself is not") {
                decision.options shouldContain giant
                decision.options shouldContain game.findPermanent("Grizzly Bears")!!
                decision.options.contains(demon) shouldBe false
            }
            game.selectCards(listOf(giant)).error shouldBe null
            game.resolveStack()

            withClue("Hill Giant was sacrificed; Bears and Demon remain") {
                game.isInGraveyard(1, "Hill Giant") shouldBe true
                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.findPermanent("Xathrid Demon") shouldNotBe null
            }
            withClue("opponent loses 4 (Giant was 4/4 with the anthem); no penalty for the controller") {
                game.getLifeTotal(2) shouldBe 16
                game.getLifeTotal(1) shouldBe 20
                game.isTapped(demon) shouldBe false
            }
        }

        test("the only other creature is sacrificed unasked and still drains for its power") {
            val game = board("Hill Giant")
            val demon = game.findPermanent("Xathrid Demon")!!

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.getLifeTotal(2) shouldBe 17
            game.getLifeTotal(1) shouldBe 20
            game.isTapped(demon) shouldBe false
        }

        test("another creature that can't be sacrificed doesn't spare you the penalty") {
            val game = board("Hill Giant", "Xathrid Test Lock")
            val demon = game.findPermanent("Xathrid Demon")!!

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.isOnBattlefield("Hill Giant") shouldBe true
            game.isTapped(demon) shouldBe true
            game.getLifeTotal(1) shouldBe 13
            game.getLifeTotal(2) shouldBe 20
        }

        test("alone, the Demon taps itself and its controller loses 7 life") {
            val game = board()
            val demon = game.findPermanent("Xathrid Demon")!!

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            withClue("'other than this creature' — the Demon is not its own fodder") {
                game.findPermanent("Xathrid Demon") shouldNotBe null
                game.isTapped(demon) shouldBe true
                game.getLifeTotal(1) shouldBe 13
                game.getLifeTotal(2) shouldBe 20
            }
        }
    }
}
