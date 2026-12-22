package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.mechanics.ActivatedAbilityPresence
import com.wingedsheep.engine.mechanics.mana.LandManaColorInspector
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.scripting.AbilityId
import io.kotest.matchers.shouldBe

class BlanketOfNightScenarioTest : ScenarioTestBase() {
    private fun TestGame.manaActions() =
        LegalActionEnumerator.create(this@BlanketOfNightScenarioTest.cardRegistry).enumerateManaAbilities(state, player1Id)
            .filter { it.affordable }
            .mapNotNull { it.action as? ActivateAbility }

    init {
        for (black in listOf(true, false)) {
            test("Quicksand keeps colorless and gains black, with one tap available (black = $black)") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Quicksand")
                    .withCardOnBattlefield(2, "Blanket of Night")
                    .build()
                val land = game.findPermanent("Quicksand")!!
                val printed = cardRegistry.getCard("Quicksand")!!.activatedAbilities.single { it.isManaAbility }.id
                val intrinsic = AbilityId.intrinsicMana('B')
                val actions = game.manaActions()
                actions.map { it.abilityId }.toSet() shouldBe setOf(printed, intrinsic)
                // The two mana abilities and the separate sacrifice ability are all present.
                ActivatedAbilityPresence.count(
                    game.state, game.state.projectedState, land, cardRegistry,
                    services.predicateEvaluator, excludeManaAbilities = false
                ) shouldBe 3
                val source = services.manaSolver.findAvailableManaSources(game.state, game.player1Id).single()
                source.entityId shouldBe land
                source.producesColors shouldBe setOf(Color.BLACK)
                source.producesColorless shouldBe true
                LandManaColorInspector.landCouldProduceColorless(
                    game.state, game.state.projectedState, land, cardRegistry, services.predicateEvaluator
                ) shouldBe true

                val chosen = if (black) intrinsic else printed
                game.execute(actions.single { it.abilityId == chosen }).error shouldBe null
                val mana = game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!
                mana.black shouldBe if (black) 1 else 0
                mana.colorless shouldBe if (black) 0 else 1
                game.manaActions().isEmpty() shouldBe true
            }
        }

        test("setting a land's basic type still removes its printed mana ability") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Quicksand")
                .withCardOnBattlefield(2, "Blood Moon")
                .build()
            game.manaActions().single().abilityId shouldBe AbilityId.intrinsicMana('R')
            val source = services.manaSolver.findAvailableManaSources(game.state, game.player1Id).single()
            source.producesColors shouldBe setOf(Color.RED)
            source.producesColorless shouldBe false
            LandManaColorInspector.landCouldProduceColorless(
                game.state, game.state.projectedState, source.entityId, cardRegistry, services.predicateEvaluator
            ) shouldBe false
        }

        test("a newly granted Swamp ability coexists with the same printed ability") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Urborg")
                .withCardOnBattlefield(2, "Blanket of Night")
                .build()
            val printed = cardRegistry.getCard("Urborg")!!.activatedAbilities.single { it.isManaAbility }.id
            game.manaActions().map { it.abilityId }.toSet() shouldBe setOf(printed, AbilityId.intrinsicMana('B'))
        }

        test("an explicitly scripted snow basic offers its intrinsic color just once") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Snow-Covered Forest")
                .withCardOnBattlefield(2, "Blanket of Night")
                .build()
            val abilities = game.manaActions().map { it.abilityId }
            abilities.size shouldBe 2
            abilities.toSet() shouldBe setOf(AbilityId.intrinsicMana('G'), AbilityId.intrinsicMana('B'))
        }
    }
}
