package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Deus of Calamity (SHM #204)
 * {R/G}{R/G}{R/G}{R/G}{R/G}
 * Creature — Spirit Avatar
 * 6/6
 * Trample
 * Whenever this creature deals 6 or more damage to an opponent, destroy target land that player controls.
 *
 * Any damage (combat or not) to an opponent is one damage event; "6 or more" is a
 * `triggerRestriction` on that single event's amount (the rulings: increments don't add up), the
 * same shape as Dragonborn Champion. The damaged opponent is the triggering player, which
 * `controlledByTriggeringPlayer()` reads for "target land that player controls".
 */
val DeusOfCalamity = card("Deus of Calamity") {
    manaCost = "{R/G}{R/G}{R/G}{R/G}{R/G}"
    colorIdentity = "RG"
    typeLine = "Creature — Spirit Avatar"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "Whenever this creature deals 6 or more damage to an opponent, destroy target land that player controls."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.Opponent)
        triggerRestriction = Conditions.CompareAmounts(
            DynamicAmounts.triggerDamageAmount(),
            ComparisonOperator.GTE,
            6,
        )
        val land = target(TargetFilter(GameObjectFilter.Land.controlledByTriggeringPlayer()))
        effect = Effects.Destroy(land)
        description = "Whenever this creature deals 6 or more damage to an opponent, destroy target land that player controls."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "204"
        artist = "Todd Lockwood"
        flavorText = "\"He bears the marks of ages upon his skin, memories of dreams long dead and best left buried.\"\n—The Seer's Parables"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92eaac2e-51ff-45cb-a554-fdb724ddbb91.jpg?1783942723"
        ruling("2008-05-01", "This ability will trigger when Deus of Calamity deals 6 damage to an opponent at one time. It won't keep track of the accumulated damage that it deals at different times.")
        ruling("2008-05-01", "This ability triggers from any damage, not just combat damage, that Deus of Calamity deals to an opponent in increments of 6 or more.")
    }
}
