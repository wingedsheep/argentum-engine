package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val BanesInvoker = card("Bane's Invoker") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 2
    toughness = 2
    oracleText = "Wind Walk — {8}: Up to two target creatures each get +2/+2 and gain flying until end of turn."

    activatedAbility {
        cost = Costs.Mana("{8}")
        target = TargetObject(filter = TargetFilter.Creature, count = 2, minCount = 0)
        effect = Effects.ForEachTarget(Effects.ModifyStats(2, 2, EffectTarget.ContextTarget(0)) then Effects.GrantKeyword(Keyword.FLYING, EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "7"
        artist = "Joe Slucher"
        flavorText = "\"The Lord of Darkness elevates only those who serve.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/1/2164a728-131f-41ce-9346-8036c86543e2.jpg?1783922823"
    }
}
