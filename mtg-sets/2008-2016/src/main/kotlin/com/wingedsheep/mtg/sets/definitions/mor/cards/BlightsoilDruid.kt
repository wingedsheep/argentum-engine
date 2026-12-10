package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Blightsoil Druid — Morningtide #59
 * {1}{B} · Creature — Elf Druid · 1/2
 *
 * {T}, Pay 1 life: Add {G}.
 */
val BlightsoilDruid = card("Blightsoil Druid") {
    manaCost = "{1}{B}"
    colorIdentity = "BG"
    typeLine = "Creature — Elf Druid"
    power = 1
    toughness = 2
    oracleText = "{T}, Pay 1 life: Add {G}."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.PayLife(1))
        effect = Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "59"
        artist = "Nils Hamm"
        flavorText = "\"See the beauty in death: the clean white bones lying in the fertile soil and the " +
            "brightly colored moonglove sprouting from the fell earth.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c6355f5b-c136-466c-bcfd-f2bf561217cf.jpg"
    }
}
