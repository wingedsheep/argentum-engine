package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val UnagiSSpray = card("Unagi's Spray") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target creature gets -4/-0 until end of turn. If you control a Fish, Octopus, Otter, Seal, " +
        "Serpent, or Whale, draw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-4, 0, t) then
            Effects.If(Conditions.YouControl(
            GameObjectFilter.Permanent.withSubtype("Fish") or
            GameObjectFilter.Permanent.withSubtype("Octopus") or
            GameObjectFilter.Permanent.withSubtype("Otter") or
            GameObjectFilter.Permanent.withSubtype("Seal") or
            GameObjectFilter.Permanent.withSubtype("Serpent") or
            GameObjectFilter.Permanent.withSubtype("Whale")
        ), Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "97"
        artist = "Arthur Yuan"
        flavorText = "Capable of both blasting ships to pieces and humbling showboating Avatars."
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae943628-f7d2-4ad7-ba12-0e19520a1bb5.jpg?1783904828"
        ruling("2025-10-02", "Unagi's Spray checks if you control a Fish, Octopus, Otter, Seal, Serpent, or Whale when it resolves, not when it is cast.")
        ruling("2025-10-02", "If the targeted creature becomes an illegal target before Unagi's Spray resolves (perhaps because it left the battlefield), the spell will not resolve.")
    }
}
