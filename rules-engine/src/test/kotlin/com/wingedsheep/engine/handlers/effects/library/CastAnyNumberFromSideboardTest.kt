package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * The free-cast loop casts from the owner's sideboard — "cast any number of [spells] from among
 * cards you own outside the game without paying their mana costs" (Spawnsire of Ulamog). Outside
 * the game is the per-player sideboard (CR 400.11a). Pinned: the gathered sideboard cards are
 * offered, a cast takes the card out of the sideboard into the game for free, and a declined card
 * stays outside the game.
 */
class CastAnyNumberFromSideboardTest : FunSpec({

    val summon = card("Test Outside Summons") {
        manaCost = "{B}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.Pipeline {
                val outside = gather(CardSource.FromZone(Zone.SIDEBOARD, Player.You, GameObjectFilter.Creature))
                run(Effects.CastAnyNumberFromCollectionWithoutPayingCost(outside))
            }
        }
    }

    fun setup(): Pair<GameTestDriver, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + summon)
        d.initMirrorMatch(Deck.of("Swamp" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d to d.activePlayer!!
    }

    fun GameTestDriver.castSummons(me: EntityId) {
        val spell = putCardInHand(me, "Test Outside Summons")
        giveMana(me, Color.BLACK)
        castSpell(me, spell).error shouldBe null
        var guard = 0
        while (pendingDecision == null && stackSize > 0 && guard++ < 10) passPriority(state.priorityPlayerId!!)
    }

    test("sideboard cards are offered and cast for free; a declined one stays outside the game") {
        val (d, me) = setup()
        val bears = d.putCardInSideboard(me, "Grizzly Bears")
        val courser = d.putCardInSideboard(me, "Centaur Courser")
        val oppBears = d.putCardInSideboard(d.getOpponent(me), "Grizzly Bears")

        d.castSummons(me)
        val offered = (d.pendingDecision as SelectCardsDecision).options
        withClue("own sideboard creatures only") { offered.toSet() shouldBe setOf(bears, courser) }

        d.submitCardSelection(me, listOf(bears)).error shouldBe null
        withClue("the cast card left the sideboard") {
            d.state.getZone(me, Zone.SIDEBOARD) shouldNotContain bears
            d.state.stack shouldContain bears
        }
        withClue("the loop re-offers the rest") { (d.pendingDecision as SelectCardsDecision).options shouldBe listOf(courser) }
        d.submitCardSelection(me, emptyList()).error shouldBe null

        d.state.getZone(me, Zone.SIDEBOARD) shouldContain courser
        d.state.getZone(d.getOpponent(me), Zone.SIDEBOARD) shouldContain oppBears
    }
})
