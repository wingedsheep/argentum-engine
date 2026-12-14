package com.wingedsheep.mtg.sets.definitions.mrd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Dead-Iron Sledge — Mirrodin #162
 * {1} · Artifact — Equipment
 *
 * Whenever equipped creature blocks or becomes blocked by a creature, destroy both creatures.
 * Equip {2}
 *
 * Modeling notes:
 *  - The trigger is the Equipment's own ability (`Triggers.attached`), so it still works when the
 *    equipped creature has lost all abilities.
 *  - "Destroy **both** creatures" destroys the pair the trigger captured as it fired. That is the
 *    2006-10-15 ruling: *"Moving Dead-Iron Sledge after the ability triggers will not affect which
 *    creatures are destroyed."*
 *  - Nothing targets, so a creature with hexproof/shroud is still destroyed, and neither
 *    destruction is prevented by the other's death. Both are ordinary destruction, so
 *    indestructible and regeneration apply as usual.
 */
val DeadIronSledge = card("Dead-Iron Sledge") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Whenever equipped creature blocks or becomes blocked by a creature, destroy both creatures.\n" +
        "Equip {2} ({2}: Attach to target creature you control. Equip only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.attached.blocksOrBecomesBlocked(GameObjectFilter.Creature)
        effect = Effects.Pipeline { destroy(triggerCaptured) }
        description = "Whenever equipped creature blocks or becomes blocked by a creature, destroy both creatures."
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "162"
        artist = "Ray Lago"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1dc312c0-14da-4b23-8293-6fa41bdd3167.jpg?1783944524"
        ruling("2006-10-15", "Moving Dead-Iron Sledge after the ability triggers will not affect which creatures are destroyed.")
    }
}
