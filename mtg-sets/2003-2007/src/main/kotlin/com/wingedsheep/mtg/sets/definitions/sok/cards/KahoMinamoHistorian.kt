package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val KahoMinamoHistorian = card("Kaho, Minamo Historian") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "When Kaho enters, search your library for up to three instant cards, exile them, then shuffle.\n" +
        "{X}, {T}: You may cast a spell with mana value X from among cards exiled with Kaho without paying " +
        "its mana cost."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val instants = gather(CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Instant), search = true)
            val cards = chooseUpTo(3, instants, prompt = "Search for up to three instant cards")
            run(Effects.EmitLibrarySearched())
            exile(cards, linkToSource = true)
            run(Effects.ShuffleLibrary())
        }
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        effect = Effects.Pipeline {
            val exiled = gather(CardSource.FromLinkedExile())
            castOneForFree(exiled, filter = GameObjectFilter.Any.manaValueEqualsX())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d85a5f54-9b79-4c3d-b983-021b4b01b122.jpg?1783944163"
        ruling("2005-06-01", "Kaho's activated ability refers only to cards exiled by its triggered ability. If another effect exiled the cards, you won't be able to use Kaho to cast those cards.")
        ruling("2005-06-01", "If an effect takes a card Kaho exiled out of the exile zone, then you can't use Kaho's ability to cast that card.")
        ruling("2005-06-01", "If another player gains control of Kaho, that player may cast any of the cards exiled with Kaho's ability.")
    }
}
