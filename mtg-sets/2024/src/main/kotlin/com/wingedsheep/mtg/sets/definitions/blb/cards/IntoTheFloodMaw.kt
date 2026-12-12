package com.wingedsheep.mtg.sets.definitions.blb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.giftEffect
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GiftKind
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Into the Flood Maw
 * {U}
 * Instant
 *
 * Gift a tapped Fish (You may promise an opponent a gift as you cast this spell.
 * If you do, they create a tapped 1/1 blue Fish creature token before its other effects.)
 *
 * Return target creature an opponent controls to its owner's hand. If the gift was
 * promised, instead return target nonland permanent an opponent controls to its
 * owner's hand.
 */
val IntoTheFloodMaw = card("Into the Flood Maw") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Gift a tapped Fish (You may promise an opponent a gift as you cast this spell. If you do, they create a tapped 1/1 blue Fish creature token before its other effects.)\nReturn target creature an opponent controls to its owner's hand. If the gift was promised, instead return target nonland permanent an opponent controls to its owner's hand."

    spell {
        effect = Patterns.Mechanic.giftSpell(
            // Mode 1: No gift — return target creature an opponent controls to hand
            mode("Don't promise a gift — return target creature an opponent controls to its owner's hand") {
                val creatureOpponentControls = target(TargetFilter.CreatureOpponentControls)
                effect = Effects.ReturnToHand(creatureOpponentControls)
            },
            // Mode 2: Gift a tapped Fish — opponent gets Fish token, then return target nonland permanent to hand
            mode("Promise a gift — opponent creates a tapped 1/1 blue Fish token, then return target nonland permanent an opponent controls to its owner's hand") {
                val nonlandPermanentOpponentControls = target(TargetFilter.NonlandPermanentOpponentControls)
                effect = giftEffect(GiftKind.TAPPED_FISH) then Effects.ReturnToHand(nonlandPermanentOpponentControls) then
                    Effects.GiftGiven()
            }
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "52"
        artist = "Danny Schwartz"
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50b9575a-53d9-4df7-b86c-cda021107d3f.jpg?1721426097"
        ruling("2024-07-26", "For instants and sorceries with gift, the gift is given to the appropriate opponent as part of the resolution of the spell. This happens before any of the spell's other effects would take place.")
        ruling("2024-07-26", "If a spell for which the gift was promised is countered, doesn't resolve, or is otherwise removed from the stack, the gift won't be given. None of its other effects will happen either.")
    }
}
