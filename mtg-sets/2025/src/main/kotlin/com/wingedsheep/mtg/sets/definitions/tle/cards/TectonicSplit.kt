package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TectonicSplit = card("Tectonic Split") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "As an additional cost to cast this spell, sacrifice half the lands you control, rounded up.\n" +
        "Hexproof\n" +
        "Lands you control have \"{T}: Add three mana of any one color.\""

    additionalCost(Costs.additional.SacrificeHalfRoundedUp(GameObjectFilter.Land))

    keywords(Keyword.HEXPROOF)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                effect = Effects.AddManaOfChoice(amount = 3)
                manaAbility = true
                timing = TimingRule.ManaAbility
            },
            filter = GroupFilter(GameObjectFilter.Land.youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "144"
        artist = "Mengxuan Li"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/704b3385-bd73-4479-9579-4d9e38711529.jpg?1783904811"
    }
}
