package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JackalopeHerd = card("Jackalope Herd") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Rabbit Beast"
    power = 4
    toughness = 5
    oracleText = "When you cast a spell, return this creature to its owner's hand."

    triggeredAbility {
        trigger = Triggers.you.casts()
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "111"
        artist = "Ron Spencer"
        flavorText = "There's little more demeaning than getting your butt kicked by a bunch of bunnies."
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb80105c-d2c0-4f8c-9302-5e6152a60f54.jpg?1783946505"
        ruling("2004-10-04", "It will only return if it is still on the battlefield when the triggered ability resolves.")
    }
}
