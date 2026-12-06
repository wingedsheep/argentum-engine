package com.wingedsheep.mtg.sets.definitions.hop.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hideous End
 * {1}{B}{B}
 * Instant
 *
 * Destroy target nonblack creature. Its controller loses 2 life.
 *
 * Its controller loses 2 life even if the creature regenerates or is indestructible (the
 * destruction isn't a condition of the life loss).
 */
val HideousEnd = card("Hideous End") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy target nonblack creature. Its controller loses 2 life."

    spell {
        val t = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.Move(t, Zone.GRAVEYARD, byDestruction = true) then
            Effects.LoseLife(2, EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "31"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "\"A little dark magic won't stop me. The worse the curse, the better the prize.\"\n—Radavi, Joraga relic hunter, last words"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b33e6056-00c9-4731-b364-b0214398848d.jpg?1783942329"
    }
}
