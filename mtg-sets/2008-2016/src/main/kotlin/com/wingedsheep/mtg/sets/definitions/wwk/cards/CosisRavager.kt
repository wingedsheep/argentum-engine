package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Cosi's Ravager — Worldwake #77 (canonical printing)
 * {3}{R} · Creature — Elemental · 2/2
 *
 * Landfall — Whenever a land you control enters, you may have this creature deal 1 damage to
 * target player or planeswalker.
 */
val CosisRavager = card("Cosi's Ravager") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 2
    toughness = 2
    oracleText = "Landfall — Whenever a land you control enters, you may have this creature deal 1 damage " +
        "to target player or planeswalker."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        optional = true
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "77"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/7335e73e-f6ac-46b7-9029-ef389a9ebe9f.jpg?1783942051"
        ruling(
            "2024-11-08",
            "A landfall ability triggers whenever a land you control enters for any reason. It triggers " +
                "whenever you play a land, as well as whenever a spell or ability puts a land onto the " +
                "battlefield under your control."
        )
        ruling(
            "2024-11-08",
            "A landfall ability doesn't trigger if a permanent already on the battlefield becomes a land."
        )
    }
}
