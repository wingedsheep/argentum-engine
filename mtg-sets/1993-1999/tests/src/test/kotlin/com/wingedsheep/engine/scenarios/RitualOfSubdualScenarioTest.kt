package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class RitualOfSubdualScenarioTest : ScenarioTestBase() {
    private fun TestGame.pool() = state.getEntity(player1Id)!!.get<ManaPoolComponent>() ?: ManaPoolComponent()

    init {
        test("a Forest only pays generic costs while the Ritual is active") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(2, "Ritual of Subdual")
                .withCardInHand(1, "Llanowar Elves")
                .withCardInHand(1, "Sol Ring")
                .build()
            (game.castSpell(1, "Llanowar Elves").error != null) shouldBe true
            game.castSpell(1, "Sol Ring").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Sol Ring") shouldBe true
        }

        test("a pain land and a depletion land make colorless mana, by hand and automatically") {
            fun game() = scenario().withPlayers()
                .withCardOnBattlefield(1, "Underground River")
                .withCardOnBattlefield(1, "Lava Tubes")
                .withCardOnBattlefield(2, "Ritual of Subdual")
                .withCardInHand(1, "Dark Ritual")
                .withCardInHand(1, "Sol Ring")
                .build()
            val manual = game()
            for ((land, index) in listOf("Underground River" to 1, "Lava Tubes" to 0)) {
                val id = manual.findPermanent(land)!!
                manual.execute(ActivateAbility(
                    manual.player1Id, id, cardRegistry.getCard(land)!!.script.activatedAbilities[index].id,
                    manaColorChoice = Color.BLACK
                )).error shouldBe null
                manual.hasPendingDecision() shouldBe false
            }
            manual.pool().colorless shouldBe 2
            manual.pool().black shouldBe 0
            manual.getLifeTotal(1) shouldBe 19
            manual.state.getEntity(manual.findPermanent("Lava Tubes")!!)!!.get<CountersComponent>()!!
                .getCount(CounterType.DEPLETION) shouldBe 1

            (game().castSpell(1, "Dark Ritual").error != null) shouldBe true
            game().castSpell(1, "Sol Ring").error shouldBe null
        }

        test("beside Infernal Darkness a land makes all black or all colorless mana") {
            fun game() = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gruul Turf")
                .withCardOnBattlefield(2, "Ritual of Subdual")
                .withCardOnBattlefield(2, "Infernal Darkness")
                .withCardInHand(1, "Dark Ritual")
                .build()
            val outcomes = (0..1).map { option ->
                val game = game()
                game.execute(ActivateAbility(
                    game.player1Id, game.findPermanent("Gruul Turf")!!,
                    cardRegistry.getCard("Gruul Turf")!!.script.activatedAbilities.single().id
                )).error shouldBe null
                val choice = game.getPendingDecision() as ChooseOptionDecision
                choice.options.size shouldBe 2
                game.submitDecision(OptionChosenResponse(choice.id, option)).error shouldBe null
                game.pool().black to game.pool().colorless
            }
            outcomes.toSet() shouldBe setOf(2 to 0, 0 to 2)
            game().castSpell(1, "Dark Ritual").error shouldBe null
        }
    }
}
