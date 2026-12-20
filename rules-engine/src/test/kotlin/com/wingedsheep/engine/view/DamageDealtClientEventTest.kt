package com.wingedsheep.engine.view

import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** The game log names the player a damage event hit, from the reader's point of view. */
class DamageDealtClientEventTest : FunSpec({

    test("damage to a player reads \"you\" to them and their name to everyone else") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(deck = Deck.of("Plains" to 40))
        val damaged = d.activePlayer!!
        val other = d.getOpponent(damaged)
        val name = d.state.getEntity(damaged)!!.get<PlayerComponent>()!!.name
        val event = DamageDealtEvent(
            sourceId = null, targetId = damaged, amount = 2, isCombatDamage = false,
            sourceName = "Shock", targetIsPlayer = true,
        )

        fun logLineFor(viewer: EntityId) =
            ClientEventTransformer.transform(listOf(event), viewer, d.state).single().description

        logLineFor(damaged) shouldBe "Shock dealt 2 damage to you"
        logLineFor(other) shouldBe "Shock dealt 2 damage to $name"
    }
})
