package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StatureYoungAvenger = card("Stature, Young Avenger") {
    manaCost = "{1}{R/G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Human Hero"
    power = 2
    toughness = 2
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "Whenever you cast a noncreature spell, Stature has base power and toughness 4/4 until end of turn."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effect = Effects.SetBasePowerAndToughness(4, 4, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "571"
        artist = "Nathaniel Himawan"
        flavorText = "\"Sorry, Mom! We have insurance, right?\""
        imageUri = "https://cards.scryfall.io/normal/front/6/2/624fe61d-d16f-40c3-a056-a42f7b06bb38.jpg?1783903092"
    }
}
