package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Razor Boomerang
 * {3}
 * Artifact — Equipment — Uncommon (WWK #129)
 *
 * "Equipped creature has "{T}, Unattach Razor Boomerang: It deals 1 damage to any target. Return
 *  Razor Boomerang to its owner's hand."
 *  Equip {2}"
 *
 * - The granted ability's `{T}` taps the creature (its source); "Unattach Razor Boomerang" names the
 *   Equipment that granted it, so the cost is [Costs.UnattachGrantingPermanent].
 * - "It deals 1 damage" — "it" is Razor Boomerang (the printed text read "Razor Boomerang deals"),
 *   so the damage source is [EffectTarget.GrantingSource], never the creature.
 * - "Return Razor Boomerang" also names the granter. A Boomerang that left the battlefield and came
 *   back before the ability resolved is a new object (CR 400.7) and stays put; the damage is still
 *   dealt, by the departed Boomerang's last-known information.
 */
val RazorBoomerang = card("Razor Boomerang") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has \"{T}, Unattach Razor Boomerang: It deals 1 damage to any target. " +
        "Return Razor Boomerang to its owner's hand.\"\n" +
        "Equip {2}"

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Composite(Costs.Tap, Costs.UnattachGrantingPermanent)
                val anyTarget = target(Targets.Any)
                effect = Effects.DealDamage(
                    amount = 1,
                    target = anyTarget,
                    damageSource = EffectTarget.GrantingSource
                ) then Effects.ReturnToHand(EffectTarget.GrantingSource)
                description = "{T}, Unattach Razor Boomerang: It deals 1 damage to any target. " +
                    "Return Razor Boomerang to its owner's hand."
            }
            // filter defaults to the attached creature — "equipped creature has ..."
        )
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "129"
        artist = "Franz Vohwinkel"
        flavorText = "Few can catch it without losing a finger."
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41526ad7-730d-44ad-bd19-e1b8a2717cf7.jpg?1783942039"
    }
}
