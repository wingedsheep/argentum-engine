package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Grim Poppet
 * {7}
 * Artifact Creature — Scarecrow
 * 4/4
 * This creature enters with three -1/-1 counters on it.
 * Remove a -1/-1 counter from this creature: Put a -1/-1 counter on another target creature.
 */
val GrimPoppet = card("Grim Poppet") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Scarecrow"
    power = 4
    toughness = 4
    oracleText = "This creature enters with three -1/-1 counters on it.\n" +
        "Remove a -1/-1 counter from this creature: Put a -1/-1 counter on another target creature."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            count = 3,
            selfOnly = true
        )
    )

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.MINUS_ONE_MINUS_ONE)
        val t = target(TargetFilter.OtherCreature)
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "252"
        artist = "Kev Walker"
        flavorText = "Beware a scarecrow bearing gifts—especially sloshing vessels of acid."
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bac9d9c-6685-465b-8933-dd6164569f4d.jpg"
    }
}
