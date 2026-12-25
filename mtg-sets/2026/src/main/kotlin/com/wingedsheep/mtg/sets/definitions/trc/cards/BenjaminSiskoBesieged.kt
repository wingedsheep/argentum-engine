package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayLandsAndCastFilteredFromTopOfLibrary
import com.wingedsheep.sdk.scripting.RevealTopOfLibrary

val BenjaminSiskoBesieged = card("Benjamin Sisko, Besieged") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Officer"
    power = 5
    toughness = 5
    oracleText = "Play with the top card of your library revealed.\n" +
        "You may play lands and cast creature spells from the top of your library."

    staticAbility {
        ability = RevealTopOfLibrary
    }

    staticAbility {
        ability = PlayLandsAndCastFilteredFromTopOfLibrary(spellFilter = GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "200"
        artist = "Josu Hernaiz"
        flavorText = "\"If we're going to lose, then we're going to go down fighting, so that when our descendants someday rise up against the Dominion, they'll know what they're made of!\""
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6cf853b8-4479-424d-998a-4fc53456c38b.jpg?1784036727"
        ruling("2026-10-07", "You must pay all costs and follow the normal timing restrictions of the creature spells you cast from your library. The same is true for lands you play from the top of your library. Benjamin Sisko's ability doesn't allow you to play more than one land during each of your turns or play a land when you normally couldn't.")
        ruling("2026-10-07", "If the top card of your library changes while you're casting a spell, playing a land, or activating an ability, you don't reveal the new top card until you finish doing so. This means that if you cast the top card of your library, you can't look at the next one until you're done paying for that spell.")
    }
}
