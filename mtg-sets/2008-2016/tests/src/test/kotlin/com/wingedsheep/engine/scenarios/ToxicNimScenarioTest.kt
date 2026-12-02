package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Toxic Nim (NPH #75) — {4}{B}{B} Creature — Phyrexian Zombie, 4/1.
 *
 *   Infect
 *   {B}: Regenerate this creature.
 */
class ToxicNimScenarioTest : ScenarioTestBase() {

    private fun board(): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Toxic Nim")
            .withCardOnBattlefield(2, "Craw Wurm")
            .withCardInHand(1, "Disfigure")
            .withLandsOnBattlefield(1, "Swamp", 2)
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        repeat(3) {
            builder.withCardInLibrary(1, "Swamp")
            builder.withCardInLibrary(2, "Forest")
        }
        return builder.build()
    }

    private fun TestGame.regenerate() {
        val nim = findPermanent("Toxic Nim")!!
        val abilityId = cardRegistry.getCard("Toxic Nim")!!.activatedAbilities.single().id
        val result = execute(ActivateAbility(player1Id, nim, abilityId))
        withClue("regenerate should activate: ${result.error}") { result.error shouldBe null }
        resolveStack()
    }

    private fun TestGame.attack() {
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(mapOf("Toxic Nim" to 2)).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
    }

    init {
        context("Toxic Nim") {
            test("unblocked, it gives poison counters and no life loss") {
                val game = board()
                game.attack()
                game.declareNoBlockers().error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                game.state.getEntity(game.player2Id)
                    ?.get<CountersComponent>()?.getCount(CounterType.POISON) shouldBe 4
                game.getLifeTotal(2) shouldBe 20
            }

            test("a regeneration shield carries it through combat with a bigger blocker") {
                val game = board()
                game.regenerate()
                game.attack()
                game.declareBlockers(mapOf("Craw Wurm" to listOf("Toxic Nim"))).error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                withClue("four -1/-1 counters kill the 6/4") {
                    game.isOnBattlefield("Craw Wurm") shouldBe false
                }
                withClue("the shield replaces the destruction") {
                    game.isOnBattlefield("Toxic Nim") shouldBe true
                }
                val nim = game.findPermanent("Toxic Nim")!!
                game.state.getEntity(nim)?.has<TappedComponent>() shouldBe true
            }

            test("regeneration does not save it from 0 toughness") {
                val game = board()
                game.regenerate()
                val cast = game.castSpell(1, "Disfigure", game.findPermanent("Toxic Nim")!!)
                withClue("Disfigure should cast: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                game.isOnBattlefield("Toxic Nim") shouldBe false
                game.isInGraveyard(1, "Toxic Nim") shouldBe true
            }
        }
    }
}
