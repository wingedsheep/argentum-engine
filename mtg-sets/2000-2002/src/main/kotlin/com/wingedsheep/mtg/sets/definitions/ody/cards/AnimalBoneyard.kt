package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val AnimalBoneyard = card("Animal Boneyard") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land has \"{T}, Sacrifice a creature: You gain life equal to the sacrificed creature's " +
        "toughness.\""

    auraTarget = TargetObject(filter = TargetFilter.Land)

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature))
            effect = Effects.GainLife(DynamicAmounts.sacrificedToughness())
        })
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "4"
        artist = "Edward P. Beard, Jr."
        flavorText = "\"The animal spirits are the Ancestor's grandchildren. Remember them.\"\n—Mystic elder"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3379317-be18-4252-84ad-b7ebb6e557ff.jpg?1783945284"
    }
}
