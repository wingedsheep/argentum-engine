package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val OhranFrostfang = card("Ohran Frostfang") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Snow Creature — Snake"
    power = 2
    toughness = 6
    oracleText = "Attacking creatures you control have deathtouch.\n" +
        "Whenever a creature you control deals combat damage to a player, draw a card."

    staticAbility {
        ability = GrantKeyword(Keyword.DEATHTOUCH, GroupFilter(GameObjectFilter.Creature.youControl().attacking()))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Torstein Nordstrand"
        flavorText = "Silent as a snowdrift. Inexorable as an avalanche."
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9eb08e11-c247-404c-9f40-a12cb7087d0c.jpg?1783932803"
        ruling("2019-08-23", "Snow is a supertype, not a card type. It has no rules meaning or function by itself, but other cards and abilities may refer to it.")
        ruling("2019-08-23", "If one or more creatures you control deal combat damage to players at the same time that lethal damage is dealt to Ohran Frostfang, its ability triggers for each of those creatures.")
    }
}
