package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Aura Graft
 * {1}{U}
 * Instant
 *
 * Gain control of target Aura that's attached to a permanent. Attach it to another permanent it can
 * enchant.
 *
 * Only the Aura is targeted. Control changes first, so the new host is chosen as the spell resolves
 * among the permanents the Aura — now under the caster's control — could legally enchant ("enchant
 * creature you control" now means the caster's creatures), never its current host. With no such
 * permanent the Aura stays where it is, but its controller still changes.
 */
val AuraGraft = card("Aura Graft") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Gain control of target Aura that's attached to a permanent. Attach it to another permanent it can enchant."

    spell {
        val aura = target(
            TargetFilter(
                GameObjectFilter.Enchantment.withSubtype("Aura").attachedTo(GameObjectFilter.Permanent)
            )
        )
        effect = Effects.GainControl(aura) then
            Effects.AttachToChosenHost(aura, GameObjectFilter.Permanent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "62"
        artist = "Ray Lago"
        flavorText = "\"It's not really stealing. It's more like extended borrowing.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c7553877-7df2-42f7-98a3-1a07f66a4905.jpg"
    }
}
