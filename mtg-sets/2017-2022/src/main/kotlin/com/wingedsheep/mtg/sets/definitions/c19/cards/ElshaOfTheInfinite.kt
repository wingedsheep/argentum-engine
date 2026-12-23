package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LookAtTopOfLibrary

val ElshaOfTheInfinite = card("Elsha of the Infinite") {
    manaCost = "{2}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Djinn Monk"
    power = 3
    toughness = 3
    oracleText = "Prowess (Whenever you cast a noncreature spell, this creature gets +1/+1 until end of turn.)\n" +
        "You may look at the top card of your library any time.\n" +
        "You may cast noncreature spells from the top of your library. If you cast a spell this way, you " +
        "may cast it as though it had flash."

    prowess()

    staticAbility {
        ability = LookAtTopOfLibrary()
    }

    staticAbility {
        ability = CastSpellTypesFromTopOfLibrary(GameObjectFilter.Noncreature, asThoughFlash = true)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "40"
        artist = "G-host Lee"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b977c0b-07a1-4d16-9fdd-fc0563e0b68e.jpg?1783932800"
        ruling("2019-08-23", "You'll still pay all costs for a spell you cast from your library, including additional costs. You may also pay alternative costs.")
        ruling("2019-08-23", "Elsha lets you look at the top card of your library whenever you want (with one restriction—see below), even if you don't have priority. This action doesn't use the stack. Knowing what that card is becomes part of the information you have access to, just like you can look at the cards in your hand.")
        ruling("2019-08-23", "If the top card of your library changes while you're casting a spell, playing a land, or activating an ability, you can't look at the new top card until you finish doing so. This means that if you cast the top card of your library, you can't look at the next one until you're done paying for that spell.")
    }
}
