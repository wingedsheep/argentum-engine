package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Spitemare — Eventide #147
 * {2}{R/W}{R/W} · Creature — Elemental · 3/3
 *
 * Whenever this creature is dealt damage, it deals that much damage to any target.
 *
 * Boros Reckoner's dealt-damage shape. The trigger still fires when the damage is lethal, and the
 * departed Spitemare deals the reflected damage using its last-known information.
 */
val Spitemare = card("Spitemare") {
    manaCost = "{2}{R/W}{R/W}"
    colorIdentity = "RW"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature is dealt damage, it deals that much damage to any target."

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        val any = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), any)
        description = "Whenever this creature is dealt damage, it deals that much damage to any target."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "147"
        artist = "Matt Cavotta"
        flavorText = "\"I knew a creature carved from a dream of wild freedom. Any attempt to leash or " +
            "exploit it failed, and at terrible cost.\"\n—Ashling"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fefeb0e2-ddd4-4881-bca4-6c7699c82d79.jpg?1783942661"
        ruling(
            "2008-08-01",
            "Even if the amount of damage dealt to Spitemare is enough to destroy it, Spitemare's ability " +
                "will trigger and it will deal the full amount of damage to the target."
        )
    }
}
