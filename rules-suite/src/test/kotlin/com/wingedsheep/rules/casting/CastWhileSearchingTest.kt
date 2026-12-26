package com.wingedsheep.rules.casting

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter

/** "While you're searching your library, you may cast this card from your library." */
class CastWhileSearchingTest : RulesTest({

    fun lurker(cost: String = "{2}", text: CardBuilder.() -> Unit = {}) = creature(9, 5, cost = cost) {
        staticAbility { ability = MayCastSelfFromZones(listOf(Zone.LIBRARY), whileSearching = true) }
        text()
    }
    val lands = Filter.Land
    val tutoring = Patterns.Library.searchLibrary(lands)
    val tutor = spell(tutoring)

    section("While you're searching your library") {
        fact("only during a search") {
            val card = you.hasOnTopOfLibrary(lurker())
            illegal { you.casts(card, paying = "{2}") }
            card.zone shouldBe Zone.LIBRARY
        }
        rule("608.2g", "cast as the search resolves; the search then goes on, and finishes before anyone has priority") {
            val land = you.hasOnTopOfLibrary(land())
            val card = you.hasOnTopOfLibrary(lurker())
            val order = you.library - card
            val search = you.casts(tutor)
            you.addMana("{2}")
            resolveTop()
            pending<SelectCardsDecision>().let { it.options to it.nonSelectableOptions } shouldBe (listOf(card.id) to order.map { it.id })
            choose(card)
            card.zone shouldBe Zone.STACK
            search.zone shouldBe Zone.STACK
            you.library shouldBe order
            pending<SelectCardsDecision>().playerId shouldBe you.id
            choose(land)
            land.zone shouldBe Zone.HAND
            search.zone shouldBe Zone.GRAVEYARD
            card.zone shouldBe Zone.STACK
            resolve()
            card.onBattlefield shouldBe true
        }
        fact("several in one search, for as long as the mana lasts") {
            val cards = List(3) { you.hasOnTopOfLibrary(lurker()) }
            val land = you.hasOnTopOfLibrary(land())
            you.casts(tutor)
            you.addMana("{4}")
            resolveTop()
            choose(cards[0])
            pending<SelectCardsDecision>().options.toSet() shouldBe setOf(cards[1].id, cards[2].id)
            choose(cards[1])
            // No mana for the third, so the search itself is next.
            choose(land)
            cards.map { it.zone } shouldBe listOf(Zone.STACK, Zone.STACK, Zone.LIBRARY)
        }
        fact("a cast that asks for a target; the search then goes on") {
            val bear = opponent.controls(creature(2, 2))
            val aura = you.hasOnTopOfLibrary(aura { staticAbility {
                ability = MayCastSelfFromZones(listOf(Zone.LIBRARY), whileSearching = true)
            } })
            val land = you.hasOnTopOfLibrary(land())
            you.casts(tutor)
            you.addMana("{5}")
            resolveTop()
            choose(aura)
            if (decision is ChooseTargetsDecision) chooseTargets(bear) else choose(bear)
            aura.zone shouldBe Zone.STACK
            choose(land)
            land.zone shouldBe Zone.HAND
            resolve()
            aura.onBattlefield shouldBe true
        }
        fact("declined, it isn't offered again, the opponent learns nothing and the search goes on") {
            val card = you.hasOnTopOfLibrary(lurker())
            val land = you.hasOnTopOfLibrary(land())
            you.casts(tutor)
            you.addMana("{2}")
            resolveTop()
            state.pendingQuestionIsPrivate shouldBe true
            choose()
            opponent.sees(card) shouldBe false
            choose(land)
            decision shouldBe null
            card.zone shouldBe Zone.LIBRARY
        }
        fact("searching the graveyard as well, when nothing matches") {
            val card = you.hasOnTopOfLibrary(lurker())
            you.casts(spell(Patterns.Library.searchMultipleZones(listOf(Zone.GRAVEYARD, Zone.LIBRARY), Filter.Artifact)))
            you.addMana("{2}")
            resolveTop()
            choose(card)
            if (decision != null) choose()
            card.zone shouldBe Zone.STACK
        }
        fact("not when only the graveyard is searched") {
            val card = you.hasOnTopOfLibrary(lurker())
            you.casts(spell(Patterns.Library.searchMultipleZones(listOf(Zone.GRAVEYARD), Filter.Artifact)))
            you.addMana("{2}")
            resolveTop()
            decision shouldBe null
            card.zone shouldBe Zone.LIBRARY
        }
        fact("not offered without the mana, taxes included") {
            val card = you.hasOnTopOfLibrary(lurker())
            val land = you.hasOnTopOfLibrary(land())
            opponent.controls(static(ModifySpellCost(SpellCostTarget.AnyCaster(Filter.Creature), CostModification.IncreaseGeneric(1))))
            you.casts(tutor)
            you.addMana("{2}")
            resolveTop()
            choose(land)
            card.zone shouldBe Zone.LIBRARY
        }
        rule("701.23h", "one instruction to search several times is one search, offered once") {
            val card = you.hasOnTopOfLibrary(lurker())
            val land = you.hasOnTopOfLibrary(land())
            val bear = you.hasOnTopOfLibrary(creature(2, 2))
            you.casts(spell(Effects.Pipeline {
                for (filter in listOf(lands, Filter.Creature)) {
                    val found = gather(CardSource.FromZone(Zone.LIBRARY, Player.You, filter), search = true)
                    toHand(chooseUpTo(1, found))
                }
                run(Effects.ShuffleLibrary())
                run(Effects.EmitLibrarySearched())
            }))
            you.addMana("{2}")
            resolveTop()
            choose()
            choose(land)
            choose(bear)
            listOf(land, bear).map { it.zone } shouldBe listOf(Zone.HAND, Zone.HAND)
            card.zone shouldBe Zone.LIBRARY
        }
        fact("a second search offers it again") {
            val card = you.hasOnTopOfLibrary(lurker())
            you.casts(spell(Effects.Composite(List(2) { Patterns.Library.searchLibrary(lands) })))
            you.addMana("{2}")
            resolveTop()
            repeat(2) {
                pending<SelectCardsDecision>().options shouldBe listOf(card.id)
                choose()
                choose() // and the search finds nothing
            }
            decision shouldBe null
        }
        fact("paid with lands; what triggers on it waits for the search to finish") {
            repeat(2) { you.controls(land("Basic Land — Forest")) }
            you.controls(enchantment { countsEach(Triggers.you.casts(Filter.Creature)) })
            val card = you.hasOnTopOfLibrary(lurker())
            val land = you.hasOnTopOfLibrary(land())
            you.casts(tutor)
            resolveTop()
            choose(card)
            you.battlefield.filter { "LAND" in it.types }.map { it.isTapped } shouldBe listOf(true, true)
            choose(land)
            (stackSize to state.priorityPlayerId) shouldBe (2 to you.id)
            resolveTop()
            (you.counters(CounterType.ENERGY) to card.zone) shouldBe (1 to Zone.STACK)
        }
        fact("when an opponent's spell lets you") {
            val card = opponent.hasOnTopOfLibrary(lurker())
            val land = opponent.hasOnTopOfLibrary(land())
            you.casts(spell(Effects.ForEachPlayer(Player.EachOpponent, Effects.May(tutoring))))
            opponent.addMana("{2}")
            resolveTop()
            yes()
            pending<SelectCardsDecision>().let { it.playerId to it.options } shouldBe (opponent.id to listOf(card.id))
            choose(card)
            pending<SelectCardsDecision>().playerId shouldBe opponent.id
            choose(land)
            resolve()
            card.controller shouldBe opponent
        }
        fact("each player during their own search") {
            val (mine, theirs) = seats.map { it.hasOnTopOfLibrary(lurker()) }
            seats.forEach { it.addMana("{2}") }
            you.casts(spell(Effects.ForEachPlayer(Player.Each, tutoring)))
            resolveTop()
            for ((seat, card) in listOf(you to mine, opponent to theirs)) {
                pending<SelectCardsDecision>().let { it.playerId to it.options } shouldBe (seat.id to listOf(card.id))
                choose(card)
                choose() // and the search finds nothing
            }
            state.stack shouldBe listOf(mine.id, theirs.id)
        }
        fact("nobody's while you search somebody else's library") {
            val (mine, theirs) = seats.map { it.hasOnTopOfLibrary(lurker()) }
            seats.forEach { it.addMana("{2}") }
            you.casts(instant {
                target(Targets.Opponent)
                effect = Effects.Pipeline {
                    val found = gather(CardSource.FromZone(Zone.LIBRARY, Player.TargetOpponent, Filter.Creature), search = true)
                    move(chooseUpTo(1, found), CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                }
            }, opponent)
            resolveTop()
            pending<SelectCardsDecision>().options shouldBe listOf(theirs.id)
            choose(theirs)
            (stackSize to mine.zone) shouldBe (0 to Zone.LIBRARY)
            (theirs.onBattlefield to theirs.controller) shouldBe (true to you)
        }
        rule("701.23a", "not while you only look at the top cards") {
            val card = you.hasOnTopOfLibrary(lurker())
            you.casts(spell(Patterns.Library.lookAtTopAndReorder(2)))
            you.addMana("{2}")
            resolveTop()
            (card.id in pending<ReorderLibraryDecision>().cards) shouldBe true
        }
        rule("701.23f", "only from the part of it you search") {
            opponent.controls(replacing(LimitLibrarySearch(EventPattern.SearchLibraryEvent(Player.EachOpponent), topCount = 2)))
            val card = you.hasOnTopOfLibrary(lurker())
            you.addMana("{2}")
            val near = you.hasOnTopOfLibrary(land())
            you.casts(tutor)
            resolveTop()
            pending<SelectCardsDecision>().options shouldBe listOf(card.id)
            choose()
            choose(near)
            repeat(2) { you.hasOnTopOfLibrary(land()) }
            val deep = you.library.indexOf(card)
            you.casts(tutor)
            resolveTop()
            (deep >= 2 && card.id !in pending<SelectCardsDecision>().options) shouldBe true
        }
        rule("101.2", "not when you can't search") {
            opponent.controls(static(PlayersCantSearchLibraries()))
            val card = you.hasOnTopOfLibrary(lurker())
            you.casts(tutor)
            you.addMana("{2}")
            resolveTop()
            (decision to card.zone) shouldBe (null to Zone.LIBRARY)
        }
        rule("101.2", "not when you can't cast it from there") {
            opponent.controls(static(PlayersCantCastSpells(Player.EachOpponent, fromZones = PlayersCantCastSpells.OUTSIDE_HAND)))
            val card = you.hasOnTopOfLibrary(lurker())
            val land = you.hasOnTopOfLibrary(land())
            you.casts(tutor)
            you.addMana("{2}")
            resolveTop()
            choose(land)
            card.zone shouldBe Zone.LIBRARY
        }
        fact("decided by an opponent who controls you while you search, but cast and paid for by you") {
            opponent.controls(static(ControlOpponentsLibrarySearches))
            val card = you.hasOnTopOfLibrary(lurker())
            val land = you.hasOnTopOfLibrary(land())
            you.casts(tutor)
            you.addMana("{2}")
            resolveTop()
            pending<SelectCardsDecision>().let { it.playerId to it.options } shouldBe (opponent.id to listOf(card.id))
            choose(card)
            you.floatingMana shouldBe 0
            state.actorFor(decision!!.playerId) shouldBe opponent.id
            choose(land)
            land.zone shouldBe Zone.EXILE
            state.actorFor(you.id) shouldBe you.id
            resolve()
            card.controller shouldBe you
        }
    }
})
