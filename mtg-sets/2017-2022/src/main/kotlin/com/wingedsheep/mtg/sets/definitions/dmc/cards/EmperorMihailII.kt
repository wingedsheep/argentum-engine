package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LookAtTopOfLibrary

val EmperorMihailII = card("Emperor Mihail II") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Merfolk Noble"
    power = 3
    toughness = 3
    oracleText = "You may look at the top card of your library any time.\n" +
        "You may cast Merfolk spells from the top of your library.\n" +
        "Whenever you cast a Merfolk spell, you may pay {1}. If you do, create a 1/1 blue Merfolk creature " +
        "token."

    staticAbility {
        ability = LookAtTopOfLibrary()
    }

    staticAbility {
        ability = CastSpellTypesFromTopOfLibrary(GameObjectFilter.Any.withSubtype("Merfolk"))
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withSubtype("Merfolk"))
        effect = Effects.MayPay(ManaCost.parse("{1}"), Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Merfolk"),
            colors = setOf(Color.BLUE),
            imageUri = "https://cards.scryfall.io/normal/front/1/b/1bad1c90-a3ea-469e-ba0b-91c75ea5b1a3.jpg?1783921133"
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "PINDURSKI"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/715284eb-8384-4ad8-910c-8378e954a2b1.jpg?1783921469"
        ruling("2022-09-09", "If the top card of your library changes while you're casting a spell, playing a land, or activating an ability, you can't look at the new top card until you finish doing so. This means that if you cast the top card of your library, you can't look at the next one until you're done paying for that spell.")
        ruling("2022-09-09", "The last ability triggers whenever you cast any Merfolk spell, not just when you cast a Merfolk spell from the top of your library. It will resolve before the spell that caused it to trigger, even if that spell has been countered or otherwise left the stack.")
        ruling("2022-09-09", "Emperor Mihail II lets you look at the top card of your library whenever you want (with one restriction—see below), even if you don't have priority. This action doesn't use the stack. Knowing what that card is becomes part of the information you have access to, just like you can look at the cards in your hand.")
        ruling("2022-09-09", "You must follow the normal timing permissions and restrictions of the cards you play from your library.")
    }
}
