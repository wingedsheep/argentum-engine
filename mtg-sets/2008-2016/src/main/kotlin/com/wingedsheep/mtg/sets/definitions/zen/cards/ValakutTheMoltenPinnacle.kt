package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Valakut, the Molten Pinnacle (Zendikar #228) — Land.
 *
 * "Other" in the intervening "if" is relative to the Mountain that entered, not to Valakut (which
 * isn't a Mountain), so it is [Conditions.YouControlAtLeastOtherThanTriggering] rather than a
 * count against six: the sixth Mountain fires it, and if the entering Mountain has left by the
 * resolution-time recheck, five remaining Mountains still satisfy it. Mountain is a subtype, so
 * nonbasic Mountains count. The printed "you may" is the builder's `optional = true`.
 */
val ValakutTheMoltenPinnacle = card("Valakut, the Molten Pinnacle") {
    manaCost = ""
    colorIdentity = "R"
    typeLine = "Land"
    oracleText = "This land enters tapped.\n" +
        "Whenever a Mountain you control enters, if you control at least five other Mountains, you may " +
        "have this land deal 3 damage to any target.\n" +
        "{T}: Add {R}."

    replacementEffect(EntersTapped())

    triggeredAbility {
        trigger = Triggers.a(Filters.MountainCard.youControl()).enters()
        interveningIf = Conditions.YouControlAtLeastOtherThanTriggering(5, Filters.MountainCard)
        optional = true
        val anyTarget = target(Targets.Any)
        effect = Effects.DealDamage(3, anyTarget)
        description = "Whenever a Mountain you control enters, if you control at least five other Mountains, " +
            "you may have this land deal 3 damage to any target."
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "228"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37bce60d-2cb0-4772-9f5c-122a7ed426a0.jpg?1783942120"
    }
}
