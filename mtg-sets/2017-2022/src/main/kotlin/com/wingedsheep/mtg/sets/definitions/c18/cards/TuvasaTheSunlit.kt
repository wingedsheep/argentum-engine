package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val TuvasaTheSunlit = card("Tuvasa the Sunlit") {
    manaCost = "{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Merfolk Shaman"
    power = 1
    toughness = 1
    oracleText = "Tuvasa gets +1/+1 for each enchantment you control.\n" +
        "Whenever you cast your first enchantment spell each turn, draw a card."

    staticAbility {
        val count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Enchantment).count()
        ability = GrantDynamicStats(GroupFilter.source(), count, count)
    }

    triggeredAbility {
        trigger = Triggers.you.castsNth(1, GameObjectFilter.Enchantment)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "47"
        artist = "Eric Deschamps"
        flavorText = "\"My people have always been here, and here we shall remain.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdda07ac-2f9f-4c8e-b3f6-b54d0afd730c.jpg?1783934327"
        ruling("2018-07-13", "Because damage remains marked on a creature until it's removed as the turn ends, nonlethal damage dealt to Tuvasa may become lethal if some of your enchantments leave the battlefield during that turn.")
        ruling("2018-07-13", "Tuvasa's triggered ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered.")
    }
}
