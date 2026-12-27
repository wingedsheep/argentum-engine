package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource

val DwarvenRecruiter = card("Dwarven Recruiter") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, search your library for any number of Dwarf cards, reveal them, then " +
        "shuffle and put those cards on top in any order."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val dwarves = gather(
                CardSource.FromZone(Zone.LIBRARY, filter = GameObjectFilter.Any.withSubtype(Subtype.DWARF)),
                search = true
            )
            val found = chooseAnyNumber(from = dwarves, prompt = "Search for any number of Dwarf cards")
            reveal(found)
            run(Effects.ShuffleLibrary())
            run(Effects.EmitLibrarySearched())
            toLibraryTop(found, order = CardOrder.ControllerChooses)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "186"
        artist = "Ciruelo"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a15d274-85b4-4f3c-b502-f6dfe7db4d37.jpg?1783945232"
    }
}
