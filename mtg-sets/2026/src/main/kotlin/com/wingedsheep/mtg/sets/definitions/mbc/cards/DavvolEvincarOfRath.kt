package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DavvolEvincarOfRath = card("Davvol, Evincar of Rath") {
    manaCost = "{2}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Phyrexian Noble"
    power = 2
    toughness = 2
    oracleText = "Whenever another creature you control enters, you lose 1 life and add {B}."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).enters()
        effect = Effects.LoseLife(1, EffectTarget.Controller) then Effects.AddMana(Color.BLACK)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Jim Pavelec"
        flavorText = "\"Returned from your hunt? I hope you've brought me something good for my birthday.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c8bf856-e7a6-4c58-b001-5ed27c7570ec.jpg?1796744246"
    }
}
