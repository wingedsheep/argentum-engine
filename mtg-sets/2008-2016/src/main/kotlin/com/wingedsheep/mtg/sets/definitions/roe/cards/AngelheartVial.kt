package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Angelheart Vial — Rise of the Eldrazi #215
 * {5} · Artifact
 *
 * Whenever you're dealt damage, you may put that many charge counters on this artifact.
 * {2}, {T}, Remove four charge counters from this artifact: You gain 2 life and draw a card.
 *
 * The same shape as Sun Droplet's damage trigger, made optional: "that many" reads the damage
 * off the trigger context, so each instance of damage triggers and banks its own counters.
 */
val AngelheartVial = card("Angelheart Vial") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever you're dealt damage, you may put that many charge counters on this artifact.\n" +
        "{2}, {T}, Remove four charge counters from this artifact: You gain 2 life and draw a card."

    triggeredAbility {
        trigger = Triggers.you.isDealtDamage()
        optional = true
        effect = Effects.AddDynamicCounters(
            counterType = CounterType.CHARGE,
            amount = DynamicAmounts.triggerDamageAmount(),
            target = EffectTarget.Self,
        )
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}"),
            Costs.Tap,
            Costs.RemoveCounterFromSelf(CounterType.CHARGE, 4),
        )
        effect = Effects.GainLife(2) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "215"
        artist = "Chippy"
        flavorText = "It holds a whisper from Iona: \"Persevere.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4cf1fe7a-eb30-4252-bada-ce3f8096e091.jpg?1783941957"
        ruling(
            "2010-06-15",
            "If you're dealt enough damage to reduce your life total to 0 or less, you'll lose the game " +
                "before you can put charge counters on Angelheart Vial.",
        )
    }
}
