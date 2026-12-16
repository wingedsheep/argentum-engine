package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyDamageAmount
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Pyromancer's Swath
 * {2}{R}
 * Enchantment
 *
 * If an instant or sorcery source you control would deal damage to a permanent or player, it deals
 * that much damage plus 2 to that permanent or player instead.
 * At the beginning of each end step, discard your hand.
 *
 * Pyromancer's Gauntlet's additive [ModifyDamageAmount] (+2, dealt by the original source, applied
 * per recipient) with an instant-or-sorcery source filter of any colour, and the unscoped [Recipient.Any]
 * for "a permanent or player". The discard fires at every end step, opponents' included.
 */
val PyromancersSwath = card("Pyromancer's Swath") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "If an instant or sorcery source you control would deal damage to a permanent or player, " +
        "it deals that much damage plus 2 to that permanent or player instead.\n" +
        "At the beginning of each end step, discard your hand."

    replacementEffect(
        ModifyDamageAmount(
            modifier = 2,
            appliesTo = EventPattern.DamageEvent(
                source = GameObjectFilter.InstantOrSorcery.youControl(),
                recipient = Recipient.Any,
            ),
        )
    )

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Patterns.Hand.discardHand(EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "104"
        artist = "Hideaki Takamura"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/456c4d8b-1dec-42ca-af89-4c40545261bb.jpg?1783943104"
        ruling("2007-05-01", "Pyromancer's Swath doesn't change the source or recipient of the damage.")
        ruling("2007-05-01", "If all damage from a source is prevented (because of Pay No Heed, for example) or if a source would deal 0 damage, the effect of Pyromancer's Swath will not apply as that source is no longer dealing damage.")
        ruling("2007-05-01", "If damage is being dealt to multiple creatures and/or players at the same time, the damage being dealt to each one is increased by 2.")
    }
}
