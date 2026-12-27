package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val InfernalTutor = card("Infernal Tutor") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Reveal a card from your hand. Search your library for a card with the same name as that card, " +
        "reveal it, put it into your hand, then shuffle.\n" +
        "Hellbent — If you have no cards in hand, instead search your library for a card, put it into your hand, " +
        "then shuffle."

    spell {
        effect = Effects.If(
            condition = Conditions.EmptyHand,
            then = Effects.Pipeline {
                val library = gather(CardSource.FromZone(Zone.LIBRARY), search = true)
                val found = chooseExactly(1, from = library, prompt = "Choose a card to put into your hand")
                toHand(found)
                run(Effects.ShuffleLibrary())
                run(Effects.EmitLibrarySearched())
            },
            otherwise = Effects.Pipeline {
                val shown = chooseExactly(1, from = gather(Zone.HAND), prompt = "Choose a card to reveal")
                reveal(shown, fromZone = Zone.HAND)
                val name = storeCardName(shown)
                val sameName = gather(
                    CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Any.namedFromVariable(name)),
                    search = true
                )
                // A search for a named card may fail to find; the unrestricted one above may not.
                val found = chooseUpTo(
                    1,
                    from = sameName,
                    prompt = "Search your library for a card with the same name as the revealed card",
                    selectedLabel = "Put into your hand"
                )
                toHand(found, revealed = true)
                run(Effects.ShuffleLibrary())
                run(Effects.EmitLibrarySearched())
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a4e4be5-e057-4b50-9f86-76bc0b9987de.jpg?1783943429"
    }
}
