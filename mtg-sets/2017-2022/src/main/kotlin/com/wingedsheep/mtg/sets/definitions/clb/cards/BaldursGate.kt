package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.references.Player

val BaldursGate = card("Baldur's Gate") {
    colorIdentity = ""
    typeLine = "Legendary Land — Gate"
    oracleText = "{T}: Add {C}.\n" +
        "{2}, {T}: Add X mana of any one color, where X is the number of other Gates you control."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.AddAnyColorMana(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Gate").notSourceItself()).count())
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "345"
        artist = "Titus Lunter"
        flavorText = "\"Of course I know what 'eponymous' means! It's a little horse.\"\n—Krizz, gate guard"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/2436aa14-9200-4295-8041-b682cf3c4216.jpg?1783922662"
    }
}
