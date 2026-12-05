package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Surrakar Banisher
 * {4}{U}
 * Creature — Surrakar
 * 3/3
 * When this creature enters, you may return target tapped creature to its owner's hand.
 *
 * The tapped creature is targeted as the trigger goes on the stack; "you may" is the resolution-time
 * consent gate around the bounce.
 */
val SurrakarBanisher = card("Surrakar Banisher") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Surrakar"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, you may return target tapped creature to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.TappedCreature)
        optional = true
        effect = Effects.ReturnToHand(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "39"
        artist = "Matt Cavotta"
        flavorText = "Surrakar grab things they *don't* want."
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88ec4dc0-09ae-437d-a7d6-cb27c2cb7590.jpg"
    }
}
