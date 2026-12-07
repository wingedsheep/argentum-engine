package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Nissa Revane — Zendikar #170.
 * {2}{G}{G} · Legendary Planeswalker — Nissa · Loyalty 2
 *
 * +1: Search your library for a card named Nissa's Chosen, put it onto the battlefield, then shuffle.
 * +1: You gain 2 life for each Elf you control.
 * −7: Search your library for any number of Elf creature cards, put them onto the battlefield, then shuffle.
 *
 * The first +1 is the stock one-card search with a name filter; it shuffles (and emits the search
 * event) even when no Nissa's Chosen is found, per the 2009-10-01 ruling. "Each Elf you control"
 * counts Elf *permanents* — an Elf that isn't a creature still counts — so the filter is a bare
 * subtype over the battlefield. The −7 is an unbounded search, written inline as a pipeline (as
 * Protean Hulk does) because `Patterns.Library.searchLibrary` only offers `ChooseUpTo(count)`.
 */
val NissaRevane = card("Nissa Revane") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Planeswalker — Nissa"
    startingLoyalty = 2
    oracleText = "+1: Search your library for a card named Nissa's Chosen, put it onto the battlefield, then shuffle.\n" +
        "+1: You gain 2 life for each Elf you control.\n" +
        "−7: Search your library for any number of Elf creature cards, put them onto the battlefield, then shuffle."

    // +1: Search your library for a card named Nissa's Chosen, put it onto the battlefield, then shuffle.
    loyaltyAbility(+1) {
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Nissa's Chosen"),
            count = 1,
            destination = SearchDestination.BATTLEFIELD,
            shuffleAfter = true,
        )
    }

    // +1: You gain 2 life for each Elf you control.
    loyaltyAbility(+1) {
        effect = Effects.GainLife(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Any.withSubtype(Subtype.ELF)).count() * 2
        )
    }

    // −7: Search your library for any number of Elf creature cards, put them onto the battlefield, then shuffle.
    loyaltyAbility(-7) {
        effect = Effects.Pipeline {
            val searchable = gather(
                CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Creature.withSubtype(Subtype.ELF)),
                search = true,
            )
            val found = chooseAnyNumber(
                from = searchable,
                prompt = "Search your library for any number of Elf creature cards",
                selectedLabel = "Put onto the battlefield",
            )
            move(found, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "170"
        artist = "Jaime Jones"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b4c26ab-0f7b-4163-b9e4-a415b91352a6.jpg?1783942134"
        ruling(
            "2009-10-01",
            "You may activate Nissa's first ability even if you know you have no cards named Nissa's " +
                "Chosen in your library. You must still shuffle your library in that situation.",
        )
        ruling("2009-10-01", "You may activate Nissa's second ability even if you control no Elves.")
    }
}
