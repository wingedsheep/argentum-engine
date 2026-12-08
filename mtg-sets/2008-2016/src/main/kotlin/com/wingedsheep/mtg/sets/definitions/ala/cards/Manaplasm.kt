package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Manaplasm
 * {2}{G}
 * Creature — Ooze
 * 1/1
 * Whenever you cast a spell, this creature gets +X/+X until end of turn, where X is that spell's
 * mana value.
 *
 * X is the triggering spell's mana value captured as it was cast (the chosen X included), so the
 * bonus still applies if the spell is countered before the trigger resolves.
 */
val Manaplasm = card("Manaplasm") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ooze"
    power = 1
    toughness = 1
    oracleText = "Whenever you cast a spell, this creature gets +X/+X until end of turn, where X is that spell's mana value."

    triggeredAbility {
        trigger = Triggers.you.casts()
        effect = Effects.ModifyStats(
            DynamicAmounts.triggeringSpellManaValue(),
            DynamicAmounts.triggeringSpellManaValue(),
            EffectTarget.Self,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "138"
        artist = "Daarken"
        flavorText = "Urak froze when he heard it. That was his first mistake. He turned and cast a dramatic ward spell. That was his last."
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c48d2cc1-9868-4509-a541-728faf355b6d.jpg?1783942552"

        ruling("2008-10-01", "Mana value takes into account only the mana symbols printed in the upper right corner of the card. Manaplasm doesn't care about additional costs, alternative costs, cost-reduction effects, or what you actually paid to cast the spell.")
        ruling("2008-10-01", "While a spell with {X} in its cost is on the stack, its mana value takes the chosen value of X into account. For example, if you cast Blaze (a spell with the mana cost {X}{R}) and choose a value of 5 for that X, then your Manaplasm will get +6/+6 until end of turn.")
    }
}
