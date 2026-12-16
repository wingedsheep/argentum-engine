package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Spirit en-Dal
 * {2}{W}
 * Creature — Spirit
 * 2/1
 *
 * Shadow (This creature can block or be blocked by only creatures with shadow.)
 * Forecast — {1}{W}, Reveal this creature from your hand: Target creature gains shadow until end of
 * turn. (Activate only during your upkeep and only once each turn.)
 *
 * Forecast has no keyword of its own: it is a hand-zone activated ability ([Costs.RevealSelf] with
 * `activateFromZone = Zone.HAND`, the card staying in hand) limited to your own upkeep, once each turn.
 */
val SpiritEnDal = card("Spirit en-Dal") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 1
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Forecast — {1}{W}, Reveal this creature from your hand: Target creature gains shadow until end of turn. " +
        "(Activate only during your upkeep and only once each turn.)"

    keywords(Keyword.SHADOW)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.RevealSelf)
        activateFromZone = Zone.HAND
        restrictions = listOf(
            ActivationRestriction.All(
                ActivationRestriction.OnlyDuringYourTurn,
                ActivationRestriction.DuringStep(Step.UPKEEP),
                ActivationRestriction.OncePerTurn
            )
        )
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.SHADOW, creature)
        description = "Forecast — {1}{W}, Reveal this creature from your hand: Target creature gains shadow until end of turn"
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec0d6477-9c50-4196-a04f-da73b5a07e01.jpg?1783943126"
    }
}
