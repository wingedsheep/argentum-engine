package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.cmr.cards.Hullbreacher
import com.wingedsheep.mtg.sets.tokens.PredefinedTokens
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

class HullbreacherScenarioTest : FunSpec({

    val drawTwo = card("Hullbreacher Test Draw Two") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Effects.DrawCards(2) }
    }

    fun driver(startingPlayer: Int) = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(Hullbreacher, drawTwo))
        registerCard(PredefinedTokens.Treasure)
        initMirrorMatch(Deck.of("Island" to 40), startingPlayer = startingPlayer)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }
    fun GameTestDriver.librarySize(p: EntityId) = state.getZone(ZoneKey(p, Zone.LIBRARY)).size
    fun GameTestDriver.treasures(p: EntityId) = getPermanents(p).filter { id ->
        state.getEntity(id)?.get<CardComponent>()?.name == "Treasure"
    }

    test("each card of an opponent's extra draw becomes a Treasure for you instead") {
        val d = driver(startingPlayer = 1)
        val me = d.player1
        val foe = d.player2
        d.activePlayer shouldBe foe
        d.putPermanentOnBattlefield(me, "Hullbreacher")
        val spell = d.putCardInHand(foe, drawTwo.name)
        val foeHandAfterCasting = d.getHandSize(foe) - 1
        val foeLibrary = d.librarySize(foe)
        val myHand = d.getHandSize(me)

        d.castSpell(foe, spell).error shouldBe null
        d.bothPass()

        d.pendingDecision shouldBe null
        d.getHandSize(foe) shouldBe foeHandAfterCasting
        d.librarySize(foe) shouldBe foeLibrary
        d.getHandSize(me) shouldBe myHand
        d.treasures(me) shouldHaveSize 2
        d.treasures(foe) shouldHaveSize 0
    }

    test("the first card an opponent draws in their draw step is untouched") {
        val d = driver(startingPlayer = 0)
        val me = d.player1
        val foe = d.player2
        d.putPermanentOnBattlefield(me, "Hullbreacher")
        val foeHand = d.getHandSize(foe)

        d.passPriorityUntil(Step.DRAW)
        d.activePlayer shouldBe foe

        d.getHandSize(foe) shouldBe foeHand + 1
        d.treasures(me) shouldHaveSize 0
    }

    test("your own draws are not replaced") {
        val d = driver(startingPlayer = 0)
        val me = d.player1
        d.putPermanentOnBattlefield(me, "Hullbreacher")
        val spell = d.putCardInHand(me, drawTwo.name)
        val handAfterCasting = d.getHandSize(me) - 1

        d.castSpell(me, spell).error shouldBe null
        d.bothPass()

        d.getHandSize(me) shouldBe handAfterCasting + 2
        d.treasures(me) shouldHaveSize 0
    }
})
