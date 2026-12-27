package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Urza's Mine / Power Plant / Tower (ATQ) — the "if you control an Urza's X and an Urza's Y,
 * add more" bonus. "Urza's", "Mine", "Power-Plant" and "Tower" are land types (CR 205.3i), so the
 * bonus reads the lands' types, not their names: any land that has both types counts, whether it
 * prints them or gained them.
 */
class UrzaTronScenarioTest : ScenarioTestBase() {

    private fun abilityId(cardName: String) =
        cardRegistry.getCard(cardName)!!.activatedAbilities[0].id

    private fun colorlessMana(game: TestGame): Int =
        game.state.getEntity(game.player1Id)?.get<ManaPoolComponent>()?.colorless ?: 0

    private fun tronScenario(vararg lands: String): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withActivePlayer(1)
        for (land in lands) builder.withCardOnBattlefield(1, land, tapped = false)
        return builder.inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
    }

    init {
        context("assembled Tron produces bonus mana") {
            test("Urza's Tower adds {C}{C}{C} with Mine and Power Plant on the battlefield") {
                val game = tronScenario("Urza's Tower", "Urza's Mine", "Urza's Power Plant")
                val tower = game.findPermanent("Urza's Tower")!!
                val result = game.execute(ActivateAbility(game.player1Id, tower, abilityId("Urza's Tower")))
                withClue("Tapping Urza's Tower should succeed: ${result.error}") {
                    result.error shouldBe null
                }
                withClue("Full Tron: Tower adds three colorless") {
                    colorlessMana(game) shouldBe 3
                }
            }

            test("Urza's Mine adds {C}{C} with Power Plant and Tower on the battlefield") {
                val game = tronScenario("Urza's Tower", "Urza's Mine", "Urza's Power Plant")
                val mine = game.findPermanent("Urza's Mine")!!
                val result = game.execute(ActivateAbility(game.player1Id, mine, abilityId("Urza's Mine")))
                withClue("Tapping Urza's Mine should succeed: ${result.error}") {
                    result.error shouldBe null
                }
                withClue("Full Tron: Mine adds two colorless") {
                    colorlessMana(game) shouldBe 2
                }
            }
        }

        context("a land with the land types counts whatever its name") {
            val fullMana = mapOf("Urza's Mine" to 2, "Urza's Power Plant" to 2, "Urza's Tower" to 3)

            for ((land, mana) in fullMana) {
                test("$land counts a land with an everything counter as both missing pieces") {
                    val game = tronScenario(land, "Forest", "Omo, Queen of Vesuva")
                    val forest = game.findPermanent("Forest")!!
                    val source = game.findPermanent(land)!!
                    game.state = game.state.updateEntity(forest) {
                        it.with(CountersComponent(mapOf(CounterType.EVERYTHING to 1)))
                    }
                    game.execute(ActivateAbility(game.player1Id, source, abilityId(land))).error shouldBe null
                    colorlessMana(game) shouldBe mana
                }

                test("$land counts Planar Nexus as both missing pieces") {
                    val game = tronScenario(land, "Planar Nexus")
                    val source = game.findPermanent(land)!!
                    game.execute(ActivateAbility(game.player1Id, source, abilityId(land))).error shouldBe null
                    colorlessMana(game) shouldBe mana
                }
            }
        }

        context("incomplete Tron produces one mana") {
            test("Urza's Tower adds only {C} when Power Plant is missing") {
                val game = tronScenario("Urza's Tower", "Urza's Mine")
                val tower = game.findPermanent("Urza's Tower")!!
                game.execute(ActivateAbility(game.player1Id, tower, abilityId("Urza's Tower"))).error shouldBe null
                withClue("Tower without Power Plant adds one colorless") {
                    colorlessMana(game) shouldBe 1
                }
            }
        }
    }
}
