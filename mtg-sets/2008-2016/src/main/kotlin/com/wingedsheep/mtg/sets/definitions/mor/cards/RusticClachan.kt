package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Rustic Clachan
 * Land
 *
 * As this land enters, you may reveal a Kithkin card from your hand. If you don't, this land
 * enters tapped.
 * {T}: Add {W}.
 * Reinforce 1—{1}{W} ({1}{W}, Discard this card: Put a +1/+1 counter on target creature.)
 *
 * The reveal is Lorwyn's tribal-reveal shape (see Wanderwine Hub): [GameObjectFilter.Any] with a
 * Kithkin subtype, so Kindred cards count. Reinforce is an activated ability that functions only
 * from the hand, the same shape as Burrenton Bombardier; a land activating from hand is already
 * exercised by Urban Retreat.
 */
val RusticClachan = card("Rustic Clachan") {
    typeLine = "Land"
    colorIdentity = "W"
    oracleText = "As this land enters, you may reveal a Kithkin card from your hand. " +
        "If you don't, this land enters tapped.\n" +
        "{T}: Add {W}.\n" +
        "Reinforce 1—{1}{W} ({1}{W}, Discard this card: Put a +1/+1 counter on target creature.)"

    replacementEffect(
        OnEnterRun(
            Effects.MayRevealCardFromHand(
                filter = GameObjectFilter.Any.withSubtype("Kithkin"),
                otherwise = Effects.EnterTapped(),
            )
        )
    )

    activatedAbility {
        cost = AbilityCost.Tap
        effect = Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.DiscardSelf)
        activateFromZone = Zone.HAND
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
        description = "Reinforce 1—{1}{W}: Put a +1/+1 counter on target creature."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "150"
        artist = "Fred Fields"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19bc170c-4a84-4c07-b481-b50b82f62f44.jpg?1783942773"
    }
}
