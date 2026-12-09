package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Altar Golem
 * {7}
 * Artifact Creature — Golem
 * * / *
 * Trample
 * Altar Golem's power and toughness are each equal to the number of creatures on the battlefield.
 * This creature doesn't untap during your untap step.
 * Tap five untapped creatures you control: Untap this creature.
 *
 * The tap cost is [Costs.TapPermanents] over any creature you control — Altar Golem itself may be
 * one of the five, as the printed text doesn't exclude it.
 */
val AltarGolem = card("Altar Golem") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 0
    toughness = 0
    oracleText = "Trample\n" +
        "Altar Golem's power and toughness are each equal to the number of creatures on the battlefield.\n" +
        "This creature doesn't untap during your untap step.\n" +
        "Tap five untapped creatures you control: Untap this creature."

    dynamicStats(DynamicAmounts.allCreatures())

    keywords(Keyword.TRAMPLE)
    flags(AbilityFlag.DOESNT_UNTAP)

    activatedAbility {
        cost = Costs.TapPermanents(5)
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "166"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fed81c72-743d-4d2a-97a6-22f5651e15d5.jpg"
    }
}
