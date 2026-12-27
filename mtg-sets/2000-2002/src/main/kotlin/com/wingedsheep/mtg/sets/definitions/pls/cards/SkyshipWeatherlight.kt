package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource

val SkyshipWeatherlight = card("Skyship Weatherlight") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Legendary Artifact"
    oracleText = "When Skyship Weatherlight enters, search your library for any number of artifact and/or creature " +
        "cards, exile them, then shuffle.\n" +
        "{4}, {T}: Choose a card at random that was exiled with Skyship Weatherlight. Put that card into " +
        "its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY), search = true)
            val cards = chooseAnyNumber(
                from = library, filter = GameObjectFilter.Artifact or GameObjectFilter.Creature,
                prompt = "Exile any number of artifact and/or creature cards"
            )
            exile(cards, linkToSource = true)
            run(Effects.ShuffleLibrary())
            run(Effects.EmitLibrarySearched())
        }
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromLinkedExile())
            val chosen = chooseRandom(1, from = cards)
            move(chosen, CardDestination.ToZone(Zone.HAND), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "133"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63f5498b-bb12-48ec-811b-b52e45ffddaf.jpg?1783945600"
        ruling("2004-10-04", "If this card leaves the battlefield, the remaining cards that were exiled don’t come back.")
        ruling("2004-10-04", "The card goes to its owner’s hand as per the errata.")
        ruling("2004-10-04", "You may choose to not find anything when searching your library.")
        ruling("2004-10-04", "The cards are exiled face up.")
    }
}
