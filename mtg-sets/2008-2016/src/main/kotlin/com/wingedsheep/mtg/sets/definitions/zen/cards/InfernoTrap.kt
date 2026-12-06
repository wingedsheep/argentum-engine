package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

/**
 * Inferno Trap (Zendikar #133)
 * {3}{R}
 * Instant — Trap
 *
 * If you've been dealt damage by two or more creatures this turn, you may pay {R} rather than pay
 * this spell's mana cost.
 * Inferno Trap deals 4 damage to target creature.
 *
 * The trap condition counts distinct creature sources that dealt you damage this turn, combat and
 * noncombat alike, each judged as it was when it dealt the damage (your own creatures count too).
 */
val InfernoTrap = card("Inferno Trap") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Trap"
    oracleText = "If you've been dealt damage by two or more creatures this turn, you may pay {R} rather than pay this spell's mana cost.\n" +
        "Inferno Trap deals 4 damage to target creature."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{R}"),
        condition = Conditions.PlayerWasDealtDamageThisTurnBy(GameObjectFilter.Creature, atLeast = 2)
    )

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(4, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "133"
        artist = "Philip Straub"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a81ac38-c477-4797-ab91-cb7804cb727b.jpg?1783942143"
        ruling("2009-10-01", "You may ignore a Trap's alternative cost condition and simply cast it for its normal mana cost. This is true even if its alternative cost condition has been met.")
        ruling("2009-10-01", "Casting a Trap by paying its alternative cost doesn't change its mana cost or mana value. The only difference is the cost you actually pay.")
        ruling("2009-10-01", "Effects that increase or reduce the cost to cast a Trap will apply to whichever cost you chose to pay.")
        ruling("2009-10-01", "Inferno Trap's alternative cost condition checks for any damage, not just combat damage.")
        ruling("2009-10-01", "The alternative cost condition doesn't check who controlled the creatures that dealt damage to you. Damage dealt to you by your own creatures counts.")
        ruling("2009-10-01", "The alternative cost condition is satisfied only if two different creatures dealt damage to you, not if one creature dealt damage to you twice. The damage may have been dealt to you simultaneously (as with combat damage), or at separate times.")
        ruling("2009-10-01", "You may target any creature, not just one that dealt damage to you this turn.")
    }
}
