package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Doubling Cube — {2} Artifact.
 *  - {3}, {T}: Double the amount of each type of unspent mana you have.
 *
 * Pinned (rulings): it is a mana ability (resolves at once, no stack); colorless is a type of its
 * own (CR 106.1b); restricted mana is counted but the added mana carries no restriction.
 */
class DoublingCubeScenarioTest : ScenarioTestBase() {

    private val abilityId by lazy { cardRegistry.getCard("Doubling Cube")!!.activatedAbilities[0].id }

    private fun game(pool: ManaPoolComponent): TestGame {
        val game = scenario()
            .withPlayers("Cube", "Opponent")
            .withCardOnBattlefield(1, "Doubling Cube")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        game.state = game.state.updateEntity(game.player1Id) { it.with(pool) }
        return game
    }

    private fun TestGame.activateCube() {
        execute(
            ActivateAbility(
                player1Id, findPermanent("Doubling Cube")!!, abilityId,
                paymentStrategy = PaymentStrategy.FromPool,
            )
        ).error shouldBe null
    }

    private val TestGame.pool get() = state.getEntity(player1Id)!!.get<ManaPoolComponent>()!!

    init {
        context("Doubling Cube") {
            test("doubles what is left of a colour after paying {3}, as a mana ability") {
                val game = game(ManaPoolComponent(white = 5))
                game.activateCube()
                withClue("5 white, 3 paid, 2 doubled to 4") { game.pool.white shouldBe 4 }
                withClue("a mana ability never uses the stack") { game.state.stack.isEmpty() shouldBe true }
            }

            test("colorless mana is a type of its own and is doubled too") {
                val game = game(ManaPoolComponent(colorless = 5))
                game.activateCube()
                game.pool.colorless shouldBe 4
                withClue("no coloured mana appears from colorless") { game.pool.total shouldBe 4 }
            }

            test("restricted mana is counted, but the extra mana is unrestricted") {
                val game = game(
                    ManaPoolComponent(white = 3)
                        .addRestricted(Color.BLUE, 2, ManaRestriction.CreatureSpellsOnly)
                )
                game.activateCube()
                withClue("the restricted blue still sits in the pool, restricted") {
                    game.pool.restrictedMana.count { it.color == Color.BLUE } shouldBe 2
                }
                withClue("two unrestricted blue were added") { game.pool.blue shouldBe 2 }
            }

            test("each type doubles independently of the others") {
                val game = game(ManaPoolComponent(white = 3, blue = 1, red = 2, green = 1, colorless = 1))
                val before = game.pool
                game.activateCube()
                val after = game.pool
                withClue("the pool held 8, 3 paid, the remaining 5 doubled to 10") { after.total shouldBe 10 }
                listOf(after.white, after.blue, after.black, after.red, after.green, after.colorless)
                    .zip(listOf(before.white, before.blue, before.black, before.red, before.green, before.colorless))
                    .forEach { (now, was) ->
                        withClue("every type ends even and never above double its start") {
                            (now % 2) shouldBe 0
                            (now <= was * 2) shouldBe true
                        }
                    }
                after.black shouldBe 0
            }

            test("can't be activated without {3} to pay") {
                val game = game(ManaPoolComponent(red = 2))
                val result = game.execute(
                    ActivateAbility(
                        game.player1Id, game.findPermanent("Doubling Cube")!!, abilityId,
                        paymentStrategy = PaymentStrategy.FromPool,
                    )
                )
                (result.error != null) shouldBe true
                game.pool.red shouldBe 2
            }

            test("auto-pay for a spell leaves the Cube alone") {
                val game = scenario()
                    .withPlayers("Cube", "Opponent")
                    .withCardOnBattlefield(1, "Doubling Cube")
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withCardInHand(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                game.castSpell(1, "Grizzly Bears").error shouldBe null
                game.resolveStack()
                game.findPermanent("Grizzly Bears") shouldNotBe null
                withClue("the Cube stays untapped") {
                    game.state.getEntity(game.findPermanent("Doubling Cube")!!)
                        ?.has<com.wingedsheep.engine.state.components.battlefield.TappedComponent>() shouldBe false
                }
            }
        }
    }
}
