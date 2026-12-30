package com.wingedsheep.mtg.sets.definitions.hob.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

/**
 * Celebrate the Mountain-king
 * {3}{W}
 * Enchantment
 *
 * When this enchantment enters, for each opponent, exile up to one target nonland permanent that
 * player controls until this enchantment leaves the battlefield.
 * When this enchantment enters, recruit.
 *
 * Two separate enters triggers, exactly as printed — they go on the stack together and their
 * controller orders them, so the recruit can be resolved before or after the exile.
 *
 * "For each opponent, … up to one target … that player controls" is one target declaration
 * distributed over the opponents by projected controller ([OwnerDistribution.UP_TO_ONE] with
 * `distributeByController`, Grasp of Fate's shape), so no opponent yields two and zero targets is legal.
 *
 * The exile half is Banishing Light's [Effects.MoveUntilSourceLeaves]: the card returns under its
 * owner's control the moment this enchantment leaves. Bouncing or destroying the enchantment in
 * response to its own enters trigger means the exile never happens.
 */
val CelebrateTheMountainKing = card("Celebrate the Mountain-king") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, for each opponent, exile up to one target nonland " +
        "permanent that player controls until this enchantment leaves the battlefield.\n" +
        "When this enchantment enters, recruit. (Draw a card, then discard a card. If you " +
        "discarded a nonland card, create a 1/1 white Human Soldier creature token.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(
            TargetFilter.NonlandPermanentOpponentControls,
            ownerDistribution = OwnerDistribution.UP_TO_ONE,
            distributeByController = true,
        )
        effect = Effects.ForEachTarget(Effects.MoveUntilSourceLeaves(EffectTarget.ContextTarget(0), Zone.EXILE))
        description = "When this enchantment enters, for each opponent, exile up to one target " +
            "nonland permanent that player controls until this enchantment leaves the battlefield."
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Mechanic.recruit()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "Tomas Duchek"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42fbd61d-e1a6-465d-b1a3-f5ee0869d3af.jpg?1785496910"
    }
}
