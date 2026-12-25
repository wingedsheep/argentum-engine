package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DoubleDamage
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter

val AbsorbingManAndTitania = card("Absorbing Man and Titania") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Human Villain"
    power = 4
    toughness = 5
    oracleText = "Double all damage that creature sources you control would deal."

    replacementEffect(DoubleDamage(appliesTo = EventPattern.DamageEvent(source = GameObjectFilter.Creature.youControl())))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "510"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f363991-91f2-4675-b0ca-cc7fe230c4ff.jpg?1783903108"
    }
}
