package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MeteorBlast = card("Meteor Blast") {
    manaCost = "{X}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Meteor Blast deals 4 damage to each of X targets."

    spell {
        target(Targets.AnyExactly(DynamicAmounts.xValue(), description = "X targets"))
        effect = Effects.ForEachTarget(Effects.DealDamage(4, EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Mike Sass"
        flavorText = "\"Behold astronomy's contribution to war.\"\n—Fennor Rhyl, starcaller"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b68d4f2a-77e7-42c4-9aed-07d33d717c9c.jpg?1783938112"
        ruling("2015-11-04", "Meteor Blast can’t target the same permanent or player more than once.")
        ruling("2015-11-04", "If some but not all of Meteor Blast’s targets have become illegal by the time it tries to resolve, it will deal damage to the remaining legal targets. Illegal targets won’t be affected.")
    }
}
