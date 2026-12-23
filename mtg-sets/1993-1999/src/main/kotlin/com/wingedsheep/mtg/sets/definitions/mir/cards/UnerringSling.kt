package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UnerringSling = card("Unerring Sling") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}, Tap an untapped creature you control: This artifact deals damage equal to the tapped " +
        "creature's power to target attacking or blocking creature with flying."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap, Costs.TapPermanents(1))
        val creature = target(TargetFilter(GameObjectFilter.Creature.attackingOrBlocking().withKeyword(Keyword.FLYING)))
        effect = Effects.DealDamage(
            DynamicAmounts.nonNegative(DynamicAmounts.powerOf(EffectTarget.TappedAsCost())),
            creature
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "322"
        artist = "Zak Plucinski"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ecf946b8-8574-406a-83fd-966ed912921f.jpg?1783947036"
    }
}
