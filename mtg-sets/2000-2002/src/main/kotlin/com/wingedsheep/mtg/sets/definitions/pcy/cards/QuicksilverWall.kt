package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val QuicksilverWall = card("Quicksilver Wall") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Wall"
    power = 1
    toughness = 6
    oracleText = "Defender (This creature can't attack.)\n" +
        "{4}: Return this creature to its owner's hand. Any player may activate this ability."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Mana("{4}")
        effect = Effects.ReturnToHand(EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "41"
        artist = "Matt Cavotta"
        flavorText = "\"Ogg hit wall. Ogg no kill wall. Ogg hate wall!\""
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a680aeaf-8c6e-45b5-8814-7fd04e963220.jpg?1783945790"
    }
}
