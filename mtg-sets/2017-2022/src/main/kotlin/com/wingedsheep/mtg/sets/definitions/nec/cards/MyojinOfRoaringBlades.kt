package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MyojinOfRoaringBlades = card("Myojin of Roaring Blades") {
    manaCost = "{5}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Spirit"
    power = 7
    toughness = 4
    oracleText = "Myojin of Roaring Blades enters with an indestructible counter on it if you cast it from your hand.\n" +
        "Remove an indestructible counter from Myojin of Roaring Blades: It deals 7 damage to each of up " +
        "to three targets."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.INDESTRUCTIBLE,
            count = 1,
            selfOnly = true,
            condition = Conditions.YouCastIt(Zone.HAND)
        )
    )

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.INDESTRUCTIBLE)
        targets(AnyTarget(count = 3, minCount = 0))
        effect = Effects.ForEachTarget(Effects.DealDamage(7, EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Jason A. Engle"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b948181-4688-455c-97ae-990d0ec50f1d.jpg?1783923985"
    }
}
