package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BossUramonShadowsReach = card("Boss Uramon, Shadow's Reach") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Rogue"
    power = 2
    toughness = 2
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Attacking Ninjas and Rogues you control have deathtouch.\n" +
        "Whenever one or more Ninjas and/or Rogues you control deal combat damage to a player, create a " +
        "1/1 black Rat Rogue creature token."

    keywords(Keyword.SHADOW)

    staticAbility {
        ability = GrantKeyword(Keyword.DEATHTOUCH, GroupFilter(GameObjectFilter.Creature.youControl().withAnySubtype("Ninja", "Rogue").attacking()))
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.youControl().withAnySubtype("Ninja", "Rogue")).dealCombatDamageToAPlayer()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Rat", "Rogue"),
            colors = setOf(Color.BLACK),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17b3e50c-c878-4131-a1ff-250d62699f4f.jpg?1796744229"
    }
}
