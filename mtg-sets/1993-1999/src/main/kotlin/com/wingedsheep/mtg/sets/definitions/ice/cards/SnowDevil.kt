package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SnowDevil = card("Snow Devil") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has flying.\n" +
        "Enchanted creature has first strike as long as it's blocking and you control a snow land."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING)
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.FIRST_STRIKE),
            condition = Conditions.All(
                Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.blocking()),
                Conditions.YouControl(GameObjectFilter.Land.snow())
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "100"
        artist = "Ken Meyer, Jr."
        flavorText = "\"Give me wings to fly and speed to strike. In return, the glory I earn shall be yours.\"\n—Steinar Icefist, Balduvian Shaman"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2be3a9a5-2ac5-4ea4-915d-8cff35c0e72f.jpg?1783947508"
    }
}
