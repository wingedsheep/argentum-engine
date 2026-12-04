package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Livewire Lash — Scars of Mirrodin #172
 * {2} · Artifact — Equipment
 *
 * Equipped creature gets +2/+0 and has "Whenever this creature becomes the target of a spell,
 * this creature deals 2 damage to any target."
 * Equip {2}
 *
 * The trigger is granted to the equipped creature ([GrantTriggeredAbility] over the attached
 * creature, the Crystalline Nautilus shape), so the granted ability's source is the creature:
 * "this creature" is both the thing being targeted and the damage source, and an instance already
 * on the stack keeps dealing damage from that creature even if the Lash moves in response.
 * `spellsOnly` keeps abilities (equip included) from triggering it.
 */
val LivewireLash = card("Livewire Lash") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+0 and has \"Whenever this creature becomes the target of a spell, " +
        "this creature deals 2 damage to any target.\"\n" +
        "Equip {2}"

    staticAbility {
        ability = ModifyStats(2, 0, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.becomesTarget(spellsOnly = true)
                val anyTarget = target(Targets.Any)
                effect = Effects.DealDamage(2, anyTarget)
            }
        )
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "172"
        artist = "Daniel Ljunggren"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bbef3e31-eb5a-43f7-a0b2-12348df6968d.jpg?1783941704"
    }
}
