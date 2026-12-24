package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells

val AnheloThePainter = card("Anhelo, the Painter") {
    manaCost = "{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Vampire Assassin"
    power = 1
    toughness = 3
    oracleText = "Deathtouch\n" +
        "The first instant or sorcery spell you cast each turn has casualty 2. (As you cast that spell, " +
        "you may sacrifice a creature with power 2 or greater. When you do, copy the spell and you may " +
        "choose new targets for the copy.)"

    keywords(Keyword.DEATHTOUCH)

    staticAbility {
        ability = GrantKeywordToOwnSpells(
            Keyword.CASUALTY, GameObjectFilter.InstantOrSorcery, keywordParameter = 2,
            firstOfTypesEachTurn = setOf(CardType.INSTANT, CardType.SORCERY)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Aurore Folny"
        flavorText = "Every work of art is a hit."
        imageUri = "https://cards.scryfall.io/normal/front/4/6/462e887d-6b91-4b31-9487-2780ffe8943f.jpg?1783923381"
        ruling("2022-04-29", "If you pay the casualty cost of a spell, the copy will resolve before the original spell.")
        ruling("2022-04-29", "You may sacrifice only one creature to pay a spell's casualty cost, and you copy the spell only once.")
        ruling("2022-04-29", "The copy of the spell is created on the stack, so it's not “cast.” Abilities that trigger when a player casts a spell won't trigger.")
        ruling("2022-04-29", "Casualty N means “As an additional cost to cast this spell, you may sacrifice a creature with power N or greater.” and “When you cast this spell, if a casualty cost was paid for it, copy it. If the spell has any targets, you may choose new targets for the copy.”")
    }
}
