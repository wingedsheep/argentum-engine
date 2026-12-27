package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SkitteringCrustacean = card("Skittering Crustacean") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Crab"
    power = 2
    toughness = 3
    oracleText = "{6}{U}: Monstrosity 4. (If this creature isn't monstrous, put four +1/+1 counters on it and it becomes monstrous.)\n" +
        "As long as this creature is monstrous, it has hexproof. (It can't be the target of spells or abilities your opponents control.)"

    activatedAbility {
        cost = Costs.Mana("{6}{U}")
        effect = Effects.Monstrosity(4)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HEXPROOF, GroupFilter.source())
        condition = Conditions.SourceIsMonstrous
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "36"
        artist = "Jason Felix"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b7cf6ee-55a9-4ce0-8653-b2fd6f820753.jpg?1783937355"
    }
}
