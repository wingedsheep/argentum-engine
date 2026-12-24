package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArashiTheSkyAsunder = card("Arashi, the Sky Asunder") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Spirit"
    power = 5
    toughness = 5
    oracleText = "{X}{G}, {T}: Arashi deals X damage to target creature with flying.\n" +
        "Channel — {X}{G}{G}, Discard this card: It deals X damage to each creature with flying."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{G}"), Costs.Tap)
        val t = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.DealDamage(DynamicAmounts.xValue(), t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{G}{G}"), Costs.DiscardSelf)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withKeyword(Keyword.FLYING)),
            Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.IterationEntity)
        )
        activateFromZone = Zone.HAND
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "121"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27d627b2-5298-45f5-acd2-56de59209820.jpg?1783944141"
    }
}
