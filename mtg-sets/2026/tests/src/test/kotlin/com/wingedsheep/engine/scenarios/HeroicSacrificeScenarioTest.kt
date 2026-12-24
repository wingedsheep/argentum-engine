package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HeroicSacrificeScenarioTest : ScenarioTestBase() {

    init {
        fun redirectDamage(): TestGame {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Heroic Sacrifice")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardInHand(1, "Shock")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInLibrary(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val wurm = game.findPermanent("Craw Wurm")!!
            game.state = game.state.updateEntity(wurm) {
                it.with(CountersComponent(mapOf(CounterType.FLYING to 1)))
            }
            game.castSpell(1, "Heroic Sacrifice", wurm).error shouldBe null
            game.resolveStack()
            game.castSpellTargetingPlayer(1, "Shock", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            game.castSpell(1, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Craw Wurm") shouldBe false
            return game
        }

        test("redirects damage to the player and a different creature") {
            val game = redirectDamage()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(bears)!!.get<CountersComponent>()!!.getCount(CounterType.FLYING) shouldBe 1
            game.isInHand(1, "Forest") shouldBe true
        }

        test("choosing no recipient for the counters still draws a card") {
            val game = redirectDamage()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.selectTargets(emptyList()).error shouldBe null
            game.resolveStack()
            (game.state.getEntity(bears)!!.get<CountersComponent>()?.getCount(CounterType.FLYING) ?: 0) shouldBe 0
            game.isInHand(1, "Forest") shouldBe true
        }
    }
}
