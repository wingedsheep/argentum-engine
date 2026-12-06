package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Roiling Terrain — Worldwake #88 (canonical printing)
 * {2}{R}{R} · Sorcery
 *
 * Destroy target land, then Roiling Terrain deals damage to that land's controller equal to the
 * number of land cards in that player's graveyard.
 *
 * Consign to the Pit's shape: destroy first, then [EffectTarget.TargetController] reads the land's
 * last-known controller (or its live controller if it survived). The count is evaluated at damage
 * time, so the destroyed land — already in its owner's graveyard — is counted when that owner is
 * also its controller (2010-03-01 ruling). "That player" is the controller, so the count reads
 * [Player.ControllerOf] the target, not its owner.
 */
val RoilingTerrain = card("Roiling Terrain") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy target land, then Roiling Terrain deals damage to that land's controller equal to " +
        "the number of land cards in that player's graveyard."

    spell {
        val land = target(TargetFilter.Land)
        effect = Effects.Destroy(land) then Effects.DealDamage(
            DynamicAmounts.count(Player.ControllerOf("target land"), Zone.GRAVEYARD, GameObjectFilter.Land),
            EffectTarget.TargetController
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "88"
        artist = "Steve Prescott"
        flavorText = "\"The trembling lands ruptured, leaving an open door for things from below to emerge.\"\n" +
            "—Screed of the Mul Daya"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87d3a425-01d1-4001-92f9-8e297dd862b7.jpg?1783942048"
        ruling(
            "2013-07-01",
            "If the targeted land regenerates or has indestructible, Roiling Terrain still deals damage to the " +
                "targeted land's controller."
        )
        ruling(
            "2010-03-01",
            "If the targeted land is an illegal target by the time Roiling Terrain resolves, the entire spell " +
                "doesn't resolve. No damage will be dealt."
        )
        ruling(
            "2010-03-01",
            "The effects of the spell happen in sequence. By the time Roiling Terrain checks how many land cards " +
                "are in the affected player's graveyard, the land Roiling Terrain destroyed is (most likely) " +
                "already in that graveyard."
        )
    }
}
