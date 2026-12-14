package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Eluge, the Shoreless Sea (BLB #49): "Whenever Eluge enters or attacks, put a flood counter on
 * target land. It's an Island in addition to its other types for as long as it has a flood counter
 * on it." The land stays an Island until the counter is removed, even if Eluge leaves.
 */
class ElugeTheShorelessSeaScenarioTest : FunSpec({

    val cards = TestCards.all

    /** Cast Eluge, flood a Forest with the enters trigger, and return (driver, Eluge, Forest). */
    fun flooded(): Triple<GameTestDriver, EntityId, EntityId> {
        val d = GameTestDriver()
        d.registerCards(cards)
        d.initMirrorMatch(deck = Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        // Without an Island, Eluge would be a 0/0 and die before its trigger resolves.
        d.putLandOnBattlefield(d.player1, "Island")
        val forest = d.putLandOnBattlefield(d.player1, "Forest")
        d.giveMana(d.player1, Color.BLUE, 4)
        val eluge = d.putCardInHand(d.player1, "Eluge, the Shoreless Sea")
        d.castSpell(d.player1, eluge).error shouldBe null
        d.bothPass()
        d.submitTargetSelection(d.player1, listOf(forest)).error shouldBe null
        d.bothPass()
        d.state.getEntity(forest)!!.get<CountersComponent>()!!.getCount(CounterType.FLOOD) shouldBe 1
        return Triple(d, eluge, forest)
    }

    test("the flooded land is an Island in addition to its other types, and counts for Eluge") {
        val (d, eluge, forest) = flooded()

        d.state.projectedState.getSubtypes(forest) shouldBe setOf("Forest", "Island")
        d.state.projectedState.getPower(eluge) shouldBe 2
    }

    test("the land stays an Island after Eluge leaves, until the counter is gone") {
        val (d, eluge, forest) = flooded()

        d.moveToGraveyard(eluge)
        d.state.projectedState.getSubtypes(forest) shouldBe setOf("Forest", "Island")

        d.addComponent(forest, CountersComponent())
        d.state.projectedState.getSubtypes(forest) shouldBe setOf("Forest")
    }
})
