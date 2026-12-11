package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cryoclasm
 * {2}{R}
 * Sorcery
 * Destroy target Plains or Island. Cryoclasm deals 3 damage to that land's controller.
 */
val Cryoclasm = card("Cryoclasm") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy target Plains or Island. Cryoclasm deals 3 damage to that land's controller."

    spell {
        val land = target(TargetFilter(GameObjectFilter.Land.withAnySubtype("Plains", "Island")))
        // Peak Eruption / Molten Rain ordering: deal the damage while the target is still on the
        // battlefield so its controller resolves, then destroy. Damage is dealt even if the land
        // survives (e.g. indestructible).
        effect = Effects.DealDamage(3, EffectTarget.TargetController) then
            Effects.Move(land, Zone.GRAVEYARD, byDestruction = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "79"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "The people of Terisiare had come to live on frozen fields as though on solid ground. " +
            "Nothing reminded them of the difference more clearly than the rifts brought on by the Thaw."
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a892711-a1a4-4402-957f-92077d00320d.jpg?1783943342"
    }
}
