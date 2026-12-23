package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SnowHound = card("Snow Hound") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Dog"
    power = 1
    toughness = 1
    oracleText = "{1}, {T}: Return this creature and target green or blue creature you control to their owner's hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val creature = target(TargetFilter.CreatureYouControl.withAnyColor(Color.GREEN, Color.BLUE))
        effect = Effects.ReturnToHand(EffectTarget.Self) then Effects.ReturnToHand(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "Pat Lewis"
        flavorText = "\"If you're starving, eat your horses, your dead, or yourself—but *never* eat your dog.\"\n—General Jarkeld, the Arctic Fox"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/084437ba-26d4-4af6-ab00-dcb145dd2cd0.jpg?1783947519"
    }
}
