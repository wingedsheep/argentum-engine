package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class GemstoneMineScenarioTest : ScenarioTestBase() {
    init {
        test("enters with three mining counters and removes one to make colored mana") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Gemstone Mine")
                .build()
            game.execute(PlayLand(game.player1Id, game.findCardsInHand(1, "Gemstone Mine").single())).error shouldBe null
            val mine = game.findPermanent("Gemstone Mine")!!
            fun remaining() = game.state.getEntity(mine)!!.get<CountersComponent>()!!.getCount(CounterType.MINING)
            remaining() shouldBe 3
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Gemstone Mine")!!,
                cardRegistry.getCard("Gemstone Mine")!!.activatedAbilities[0].id,
                manaColorChoice = Color.WHITE
            )).error shouldBe null
            game.resolveStack()
            remaining() shouldBe 2
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.white shouldBe 1
        }

        test("manually spending the final counter also sacrifices the Mine") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gemstone Mine")
                .build()
            val mine = game.findPermanent("Gemstone Mine")!!
            game.state = game.state.updateEntity(mine) {
                it.with(CountersComponent(mapOf(CounterType.MINING to 1)))
            }
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Gemstone Mine")!!,
                cardRegistry.getCard("Gemstone Mine")!!.activatedAbilities[0].id,
                manaColorChoice = Color.BLUE
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Gemstone Mine") shouldBe true
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.blue shouldBe 1
        }

        test("casting a spell cannot silently spend the last counter and sacrifice the Mine") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gemstone Mine")
                .withCardInHand(1, "Lightning Bolt")
                .build()
            val mine = game.findPermanent("Gemstone Mine")!!
            game.state = game.state.updateEntity(mine) {
                it.with(CountersComponent(mapOf(CounterType.MINING to 1)))
            }
            // Like other sources with consumable costs, the Mine requires explicit activation.
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldNotBe null
            game.isOnBattlefield("Gemstone Mine") shouldBe true
            game.execute(ActivateAbility(
                game.player1Id, mine, cardRegistry.getCard("Gemstone Mine")!!.activatedAbilities.single().id,
                manaColorChoice = Color.RED
            )).error shouldBe null
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 17
            game.isInGraveyard(1, "Gemstone Mine") shouldBe true
        }

        test("removing the last counter outside the ability leaves a land that cannot activate") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gemstone Mine")
                .build()
            val mine = game.findPermanent("Gemstone Mine")!!
            game.state = game.state.updateEntity(mine) { it.with(CountersComponent()) }
            game.execute(ActivateAbility(
                game.player1Id, mine, cardRegistry.getCard("Gemstone Mine")!!.activatedAbilities.single().id,
                manaColorChoice = Color.BLUE
            )).error shouldNotBe null
            game.isOnBattlefield("Gemstone Mine") shouldBe true
            game.state.getEntity(mine)!!.has<TappedComponent>() shouldBe false
        }
    }
}
