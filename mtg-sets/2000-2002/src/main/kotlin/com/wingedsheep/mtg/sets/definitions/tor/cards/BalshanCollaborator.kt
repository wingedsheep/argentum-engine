package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget


/**
 * Balshan Collaborator
 * {3}{U}
 * Creature — Bird Soldier
 * 2/2
 * Flying
 * {B}: This creature gets +1/+1 until end of turn.
 */
val BalshanCollaborator = card("Balshan Collaborator") {
    manaCost = "{3}{U}"
    colorIdentity = "UB"
    typeLine = "Creature — Bird Soldier"
    oracleText = "Flying\n{B}: This creature gets +1/+1 until end of turn."
    power = 2
    toughness = 2
    keywords(Keyword.FLYING)
    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "25"
        artist = "DiTerlizzi"
        flavorText = "\"Power, gold, crackers—every bird has its price.\"\n—Chainer, dementia master"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e23ebd3b-59bf-4f3d-b320-9283871c4540.jpg"
    }
}
