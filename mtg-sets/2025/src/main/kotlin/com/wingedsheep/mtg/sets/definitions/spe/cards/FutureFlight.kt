package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FutureFlight = card("Future Flight") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When this Aura enters, draw two cards.\n" +
        "Enchanted creature gets +2/+0 and has flying. (It can't be blocked except by creatures with flying or reach.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(2)
    }

    staticAbility {
        ability = ModifyStats(2, 0, Filters.EnchantedCreature)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, Filters.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Lie Setiawan"
        flavorText = "\"Knowledge of the future can be a burden, but I'm not one to be weighed down.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62a8b9a4-86cd-4fb3-bda6-a044a79cc6fd.jpg?1783905373"
    }
}
