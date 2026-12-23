package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EtherealChampion = card("Ethereal Champion") {
    manaCost = "{2}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Avatar"
    power = 3
    toughness = 4
    oracleText = "Pay 1 life: Prevent the next 1 damage that would be dealt to this creature this turn."

    activatedAbility {
        cost = Costs.PayLife(1)
        effect = Effects.PreventNextDamage(1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Terese Nielsen"
        flavorText = "\"If I have learned anything as a wizard it is this: never fight your own battles.\"\n—Waffa, sorcerer of Nyomba"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88f2d15e-490b-4754-8197-ac91653698f7.jpg?1783947123"
    }
}
