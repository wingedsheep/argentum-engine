package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Downdraft = card("Downdraft") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "{G}: Target creature loses flying until end of turn.\n" +
        "Sacrifice this enchantment: It deals 2 damage to each creature with flying."

    activatedAbility {
        cost = Costs.Mana("{G}")
        val t = target(TargetFilter.Creature)
        effect = Effects.RemoveKeyword(Keyword.FLYING, t)
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Patterns.Group.dealDamageToAll(2, GroupFilter(GameObjectFilter.Creature.withKeyword(Keyword.FLYING)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "125"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab4ced80-926a-4e4d-8ebd-d4fe7374a6ad.jpg?1783946721"
    }
}
