package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val Ratcatcher = card("Ratcatcher") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Ogre Rogue"
    power = 4
    toughness = 4
    oracleText = "Fear (This creature can't be blocked except by artifact creatures and/or black creatures.)\n" +
        "At the beginning of your upkeep, you may search your library for a Rat card, reveal it, put it into your hand, then shuffle."

    keywords(Keyword.FEAR)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.withSubtype(Subtype.RAT),
            destination = SearchDestination.HAND,
            reveal = true
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Dan Murayama Scott"
        flavorText = "An ogre's poisonous stench is like fine Kashkaval cheese to the noses lowest to the ground."
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97a0cd9c-48ec-4914-9502-afacc58ce5fd.jpg?1783943427"
    }
}
