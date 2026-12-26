package com.wingedsheep.rules.casting

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.references.*
import io.kotest.matchers.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter

/** "While you're searching your library, you may cast this card from your library." */
class CastWhileSearchingTest : RulesTest({

    fun lurker(cost: String = "{2}", text: CardBuilder.() -> Unit = {}) = creature(9, 5, cost = cost) {
        staticAbility { ability = MayCastSelfFromZones(listOf(Zone.LIBRARY), whileSearching = true) }
        text()
    }
    val lands = Filter.Land
    val tutor = spell(Patterns.Library.searchLibrary(lands))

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
            pending<SelectCardsDecision>().options shouldBe listOf(card.id)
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
        fact("declined, it isn't offered again, the opponent learns nothing and the search goes on") {
            val card = you.hasOnTopOfLibrary(lurker())
            val land = you.hasOnTopOfLibrary(land())
            you.casts(tutor)
            you.addMana("{2}")
            resolveTop()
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
    }
})
