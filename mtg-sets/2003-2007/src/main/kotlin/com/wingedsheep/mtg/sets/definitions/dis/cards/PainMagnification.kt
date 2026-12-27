package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PainMagnification = card("Pain Magnification") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent is dealt 3 or more damage by a single source, that player discards a card."

    triggeredAbility {
        trigger = Triggers.a().dealsDamage(Recipient.Opponent)
        triggerRestriction = Conditions.CompareAmounts(
            DynamicAmounts.triggerDamageAmount(),
            ComparisonOperator.GTE,
            3,
        )
        effect = Effects.Discard(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
        description = "Whenever an opponent is dealt 3 or more damage by a single source, that player discards a card."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "121"
        artist = "Aleksi Briclot"
        flavorText = "The Rakdos make sure their victims remember their pain—or at least give up a little bit of " +
            "their sanity in order to forget."
        imageUri = "https://cards.scryfall.io/normal/front/8/4/844801e4-cf37-4f20-9149-b58a57b9276e.jpg?1783943398"
        ruling(
            "2006-05-01",
            "This triggers only if all 3 or more damage is dealt at the same time. It doesn't trigger if damage " +
                "that adds up to 3 or more is dealt at different times by the same source."
        )
        ruling(
            "2006-05-01",
            "If a source deals 3 or more damage to multiple opponents at the same time, this ability will trigger " +
                "once for each of those opponents. They will each have to discard a card."
        )
    }
}
