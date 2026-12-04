package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Chimeric Mass
 * {X}
 * Artifact
 *
 * This artifact enters with X charge counters on it.
 * {1}: Until end of turn, this artifact becomes a Construct artifact creature with "This
 * creature's power and toughness are each equal to the number of charge counters on it."
 *
 * The granted P/T is characteristic-defining, so it uses the dynamic base-P/T form of
 * [Effects.BecomeCreature] — re-evaluated at Layer 7b on every projection, tracking charge counters
 * added or removed after activation (Myth Realized's shape). It stays an artifact, so only the
 * Construct subtype is set; CREATURE is always added.
 */
val ChimericMass = card("Chimeric Mass") {
    manaCost = "{X}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters with X charge counters on it.\n" +
        "{1}: Until end of turn, this artifact becomes a Construct artifact creature with " +
        "\"This creature's power and toughness are each equal to the number of charge counters on it.\""

    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.CHARGE,
            count = DynamicAmounts.castX()
        )
    )

    activatedAbility {
        cost = Costs.Mana("{1}")
        val charge = DynamicAmounts.countersOnSelf(CounterType.CHARGE)
        effect = Effects.BecomeCreature(
            target = EffectTarget.Self,
            power = DynamicAmounts.fixed(0),
            toughness = DynamicAmounts.fixed(0),
            creatureTypes = setOf("Construct"),
            duration = Duration.EndOfTurn,
            dynamicPower = charge,
            dynamicToughness = charge,
        )
        description = "{1}: Until end of turn, this artifact becomes a Construct artifact creature with " +
            "power and toughness each equal to the number of charge counters on it."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141"
        artist = "David Palumbo"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bcdb3af4-eaba-47b0-b242-dafa25ff0969.jpg"
    }
}
