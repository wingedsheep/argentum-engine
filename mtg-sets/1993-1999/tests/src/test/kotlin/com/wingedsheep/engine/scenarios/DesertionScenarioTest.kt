package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.SpellCounteredEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.state.components.battlefield.WasCastComponent
import com.wingedsheep.engine.state.components.identity.CantBeCounteredComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class DesertionScenarioTest : ScenarioTestBase() {
    private fun counter(name: String, uncounterable: Boolean = false): TestGame {
        val game = scenario().withPlayers()
            .withCardInHand(1, name)
            .withLandsOnBattlefield(1, "Forest", 2)
            .withCardInHand(2, "Desertion")
            .withLandsOnBattlefield(2, "Island", 5)
            .build()
        game.castSpell(1, name).error shouldBe null
        if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
        val spell = game.state.stack.single()
        if (uncounterable) {
            game.state = game.state.updateEntity(spell) { it.with(CantBeCounteredComponent) }
        }
        game.passPriority()
        game.castSpellTargetingStackSpell(2, "Desertion", name).error shouldBe null
        if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
        val events = game.resolveStack().flatMap { it.events }
        events.filterIsInstance<SpellCounteredEvent>().any { it.spellEntityId == spell } shouldBe !uncounterable
        if (!uncounterable && game.isOnBattlefield(name)) {
            events.filterIsInstance<ZoneChangeEvent>().none {
                it.fromZone == Zone.STACK && it.toZone == Zone.GRAVEYARD && it.entityId == spell
            } shouldBe true
        }
        return game
    }

    init {
        for (name in listOf("Grizzly Bears", "Sol Ring")) {
            test("a countered $name enters under the countering player's control without resolving") {
                val game = counter(name)
                val permanent = game.findPermanent(name)!!
                game.state.projectedState.getController(permanent) shouldBe game.player2Id
                game.state.getEntity(permanent)!!.has<WasCastComponent>() shouldBe false
            }
        }

        test("a sorcery goes to the graveyard normally") {
            val game = counter("Rampant Growth")
            game.isInGraveyard(1, "Rampant Growth") shouldBe true
        }

        test("a creature that cannot be countered resolves for the original player") {
            val game = counter("Grizzly Bears", uncounterable = true)
            val permanent = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getController(permanent) shouldBe game.player1Id
            game.state.getEntity(permanent)!!.has<WasCastComponent>() shouldBe true
        }
    }
}
