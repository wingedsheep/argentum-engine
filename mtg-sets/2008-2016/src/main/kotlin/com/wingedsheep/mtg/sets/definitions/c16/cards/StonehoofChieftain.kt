package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StonehoofChieftain = card("Stonehoof Chieftain") {
    manaCost = "{7}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur Warrior"
    power = 8
    toughness = 8
    oracleText = "Trample, indestructible\n" +
        "Whenever another creature you control attacks, it gains trample and indestructible until end of " +
        "turn."

    keywords(Keyword.TRAMPLE, Keyword.INDESTRUCTIBLE)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).attacks()
        effect = Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.TriggeringEntity) then
            Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Tomasz Jedruszek"
        flavorText = "The pounding of his followers' hearts matched the beat of his hooves, and their voices echoed his bellows."
        imageUri = "https://cards.scryfall.io/normal/front/4/6/4670d196-9cd9-47b1-b3c6-f78fe0422707.jpg?1783937086"
    }
}
