package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Toxic Nim — New Phyrexia #75
 * {4}{B}{B} · Creature — Phyrexian Zombie · 4/1
 */
val ToxicNim = card("Toxic Nim") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Zombie"
    power = 4
    toughness = 1
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n{B}: Regenerate this creature."

    keywords(Keyword.INFECT)

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "75"
        artist = "Karl Kopinski"
        flavorText = "The nim have become roving killers marshaled by whichever thane holds tenuous leadership."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/5823990c-8d40-4352-8d34-74332934adb2.jpg?1783941310"
    }
}
