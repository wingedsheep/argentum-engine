package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Keldon Megaliths — Future Sight #170
 * Land
 *
 * This land enters tapped.
 * {T}: Add {R}.
 * Hellbent — {1}{R}, {T}: This land deals 1 damage to any target. Activate only if you have no cards in hand.
 *
 * The Fool's Tome shape: the hellbent gate is an [ActivationRestriction.OnlyIfCondition] over
 * [Conditions.EmptyHand], checked only on activation — per the ruling, the hand size at resolution
 * doesn't matter.
 */
val KeldonMegaliths = card("Keldon Megaliths") {
    manaCost = ""
    colorIdentity = "R"
    typeLine = "Land"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {R}.\n" +
        "Hellbent — {1}{R}, {T}: This land deals 1 damage to any target. Activate only if you have no cards in hand."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}{R}"),
            Costs.Tap
        )
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(Conditions.EmptyHand)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "170"
        artist = "Philip Straub"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a6d546d-df98-4cb4-a68b-2a0c8bac5a72.jpg?1783943090"
        ruling("2007-05-01", "It doesn't matter how many cards you have in your hand when the ability resolves.")
    }
}
