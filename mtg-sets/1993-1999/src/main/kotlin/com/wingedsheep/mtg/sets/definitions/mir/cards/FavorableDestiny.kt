package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FavorableDestiny = card("Favorable Destiny") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +1/+2 as long as it's white.\n" +
        "Enchanted creature has shroud as long as its controller controls another creature. (It can't be " +
        "the target of spells or abilities.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        condition = Conditions.EnchantedPermanentMatches(GameObjectFilter.Any.withColor(Color.WHITE))
        ability = ModifyStats(1, 2)
    }

    staticAbility {
        condition = Conditions.EnchantedPermanentMatches(
            GameObjectFilter.Any.controllerMeets(Conditions.ControlCreaturesAtLeast(2))
        )
        ability = GrantKeyword(Keyword.SHROUD)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Thomas Gianni"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5657403-7c86-4eb6-84b0-75eedb04a5a2.jpg?1783947122"
    }
}
