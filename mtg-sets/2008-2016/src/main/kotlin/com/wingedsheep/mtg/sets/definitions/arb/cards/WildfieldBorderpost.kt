package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Wildfield Borderpost
 * {1}{G}{W}
 * Artifact
 * You may pay {1} and return a basic land you control to its owner's hand rather than pay this spell's mana cost.
 * This artifact enters tapped.
 * {T}: Add {G} or {W}.
 *
 * The borderpost cost is a [SelfAlternativeCost] of {1} plus returning a basic land you control
 * (Daze's shape, with a mana leg). Its mana value stays 3 whichever cost is paid.
 */
val WildfieldBorderpost = card("Wildfield Borderpost") {
    manaCost = "{1}{G}{W}"
    colorIdentity = "GW"
    typeLine = "Artifact"
    oracleText = "You may pay {1} and return a basic land you control to its owner's hand rather than " +
        "pay this spell's mana cost.\nThis artifact enters tapped.\n{T}: Add {G} or {W}."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{1}"),
        additionalCosts = listOf(Costs.additional.ReturnToHand(GameObjectFilter.BasicLand)),
    )

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = AbilityCost.Tap
        effect = Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = AbilityCost.Tap
        effect = Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90a788e7-f3c8-41cc-9f1a-2e9f58aabc0e.jpg?1783942424"
        ruling("2009-05-01", "Casting this card by paying its alternative cost doesn't change when you can cast it. You can cast it only at the normal time you could cast an artifact spell. It also doesn't change the spell's mana cost or mana value. The only difference is the cost you actually pay.")
        ruling("2009-05-01", "Effects that increase or reduce the cost to cast this card will apply to whichever cost you chose to pay.")
        ruling("2009-05-01", "To satisfy the alternative cost, you may return any basic land you control to its owner's hand, regardless of that land's subtype or whether it's tapped.")
        ruling("2009-05-01", "As you cast a spell, you get a chance to activate mana abilities before you pay that spell's costs. Therefore, you may tap a basic land for mana, then both spend that mana and return that land to your hand to pay this card's alternative cost. (Of course, you can return a different basic land instead.)")
    }
}
