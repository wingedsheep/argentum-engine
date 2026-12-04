package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Melt Terrain — Scars of Mirrodin #97
 * {2}{R}{R} · Sorcery
 * Destroy target land. Melt Terrain deals 2 damage to that land's controller.
 *
 * Peak Eruption's shape: the damage is dealt while the land is still on the battlefield so its
 * controller resolves, and it is dealt even if the land isn't destroyed (indestructible).
 */
val MeltTerrain = card("Melt Terrain") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy target land. Melt Terrain deals 2 damage to that land's controller."

    spell {
        val land = target(TargetFilter.Land)
        effect = Effects.DealDamage(2, EffectTarget.TargetController) then
            Effects.Move(land, Zone.GRAVEYARD, byDestruction = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "97"
        artist = "John Avon"
        flavorText = "Just as the most finely wrought metal can warp and rust, so too does Mirrodin " +
            "buckle under pressures from without and within."
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d94a1d1-6d24-46e1-9568-42e1a810ad31.jpg?1783941723"
        ruling("2011-01-01", "If the targeted land is an illegal target by the time Melt Terrain resolves, the spell won’t resolve. No damage will be dealt.")
    }
}
