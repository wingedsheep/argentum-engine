package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.LastCombatAttacksComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class TerritorialHellkiteScenarioTest : ScenarioTestBase() {
    init {
        test("after attacking the sole opponent the previous combat leaves no eligible opponent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Territorial Hellkite")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Forest")
                .build()
            val source = game.findPermanent("Territorial Hellkite")!!
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Territorial Hellkite" to 2)).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.state.getEntity(game.player1Id)!!.get<LastCombatAttacksComponent>()!!
                .directAttacks.single().second shouldBe game.player2Id
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            game.state.getEntity(source)!!.has<TappedComponent>() shouldBe true
        }

        test("each combat sends it at a player it didn't attack in the last one") {
            val driver = GameTestDriver()
            driver.registerCards(TestCards.all + listOf("Territorial Hellkite").map { cardRegistry.getCard(it)!! })
            val (me, second, third) = driver.initMultiplayer(decks = List(3) { Deck.of("Mountain" to 40) })
            driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
            val hellkite = driver.putCreatureOnBattlefield(me, "Territorial Hellkite")

            fun forcedTargets(): List<EntityId> {
                repeat(3) { if (driver.state.stack.isNotEmpty()) driver.passPriority(driver.state.priorityPlayerId!!) }
                driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
                return listOf(second, third).filter { defender ->
                    actionProcessor.process(driver.state, DeclareAttackers(me, mapOf(hellkite to defender)))
                        .result.error == null
                }
            }
            driver.passPriorityUntil(Step.BEGIN_COMBAT)
            val first = forcedTargets().single()
            actionProcessor.process(driver.state, DeclareAttackers(me, emptyMap())).result.error shouldNotBe null
            driver.declareAttackers(me, listOf(hellkite), first).error shouldBe null

            driver.passPriorityUntil(Step.UPKEEP, activePlayer = second)
            driver.passPriorityUntil(Step.BEGIN_COMBAT, activePlayer = me)
            forcedTargets() shouldBe listOf(second, third) - first
        }
    }
}
