package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dross Ripper
 * {4}
 * Artifact Creature — Phyrexian Dog
 * 3/3
 * {2}{B}: This creature gets +1/+1 until end of turn.
 */
val DrossRipper = card("Dross Ripper") {
    manaCost = "{4}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Phyrexian Dog"
    power = 3
    toughness = 3
    oracleText = "{2}{B}: This creature gets +1/+1 until end of turn."

    activatedAbility {
        cost = Costs.Mana("{2}{B}")
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "106"
        artist = "David Rapoza"
        flavorText = "\"Such a creation serves no purpose other than exterminating every one of us.\"\n—Sadra Alic, Neurok strategist"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55d54f08-53f0-41b2-8b86-8244515224eb.jpg"
    }
}
