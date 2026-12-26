package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AlexiZephyrMage = card("Alexi, Zephyr Mage") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Spellshaper"
    power = 3
    toughness = 3
    oracleText = "{X}{U}, {T}, Discard two cards: Return X target creatures to their owners' hands."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{U}"), Costs.Tap, Costs.Discard(count = 2))
        targets(TargetFilter.Creature, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(Effects.ReturnToHand(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Mark Zug"
        flavorText = "The Keldons didn't know her name, but they still cursed her in battle."
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f8fc0b0-4a23-47ed-b61b-a4505fcfc5d2.jpg?1783945793"
    }
}
