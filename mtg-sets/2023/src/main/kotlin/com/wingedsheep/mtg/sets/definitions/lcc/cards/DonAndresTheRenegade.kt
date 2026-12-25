package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DonAndresTheRenegade = card("Don Andres, the Renegade") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Vampire Pirate"
    power = 4
    toughness = 3
    oracleText = "Each creature you control but don't own gets +2/+2, has menace and deathtouch, and is a Pirate in " +
        "addition to its other types.\n" +
        "Whenever you cast a noncreature spell you don't own, create two tapped Treasure tokens."

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter(GameObjectFilter.Creature.youControl().youDontOwn()))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, GroupFilter(GameObjectFilter.Creature.youControl().youDontOwn()))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.DEATHTOUCH, GroupFilter(GameObjectFilter.Creature.youControl().youDontOwn()))
    }

    staticAbility {
        ability = GrantSubtype("Pirate", GroupFilter(GameObjectFilter.Creature.youControl().youDontOwn()))
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature.youDontOwn())
        effect = Effects.CreateTreasure(2, tapped = true)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "6"
        artist = "Daarken"
        flavorText = "\"Why climb the tangled rigging of the Legion of Dusk's hierarchy when I can fly a free flag of my own?\""
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3cf9f3ae-694d-4d37-9498-4bdd1723a55e.jpg?1783913937"
        ruling("2023-11-10", "The owner of a copy of a spell is the player under whose control it was put onto the stack.")
        ruling("2023-11-10", "The player who creates a token is its owner.")
    }
}
