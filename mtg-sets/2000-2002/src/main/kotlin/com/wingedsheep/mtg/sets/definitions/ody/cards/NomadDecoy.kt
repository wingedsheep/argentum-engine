package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NomadDecoy = card("Nomad Decoy") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Nomad"
    power = 1
    toughness = 2
    oracleText = "{W}, {T}: Tap target creature.\n" +
        "Threshold — {W}{W}, {T}: Tap two target creatures. Activate only if there are seven or more cards " +
        "in your graveyard."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}{W}"), Costs.Tap)
        val pair = targets(TargetFilter.Creature, 2)
        effect = Effects.ForEachTargetOf(pair, Effects.Tap(EffectTarget.IterationEntity))
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.CardsInGraveyardAtLeast(7)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "37"
        artist = "Pete Venters"
        flavorText = "If you can take something from a nomad, it's probably bait."
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9ffef7c6-e05b-4bef-84aa-8df10be110af.jpg?1783945273"
    }
}
