package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Talonrend
 * {4}{U}
 * Creature — Elemental
 * 0/5
 * Flying
 * {U/R}: This creature gets +1/-1 until end of turn.
 */
val Talonrend = card("Talonrend") {
    manaCost = "{4}{U}"
    colorIdentity = "UR"
    typeLine = "Creature — Elemental"
    power = 0
    toughness = 5
    oracleText = "Flying\n" +
        "{U/R}: This creature gets +1/-1 until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{U/R}")
        effect = Effects.ModifyStats(1, -1, EffectTarget.Self)
        description = "{U/R}: This creature gets +1/-1 until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "30"
        artist = "Nils Hamm"
        flavorText = "Change is a denizen of Shadowmoor as much as ouphes and noggles are."
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5f6256e-5d24-4fa0-a83b-5ff971f7e1cc.jpg"
    }
}
