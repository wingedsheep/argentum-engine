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

val JiwariTheEarthAflame = card("Jiwari, the Earth Aflame") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "{X}{R}, {T}: Jiwari deals X damage to target creature without flying.\n" +
        "Channel — {X}{R}{R}{R}, Discard this card: It deals X damage to each creature without flying."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{R}"), Costs.Tap)
        val t = target(TargetFilter.Creature.withoutKeyword(Keyword.FLYING))
        effect = Effects.DealDamage(DynamicAmounts.xValue(), t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{R}{R}{R}"), Costs.DiscardSelf)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withoutKeyword(Keyword.FLYING)),
            Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.IterationEntity)
        )
        activateFromZone = Zone.HAND
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "107"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b46105b-32c2-48fc-b71d-c3e8fcb8a8ea.jpg?1783944146"
    }
}
