package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EmperorCrocodile = card("Emperor Crocodile") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Crocodile"
    power = 5
    toughness = 5
    oracleText = "When you control no other creatures, sacrifice this creature."

    stateTriggeredAbility {
        condition = Conditions.YouControl(GameObjectFilter.Creature, negate = true, excludeSelf = true)
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "105"
        artist = "Kev Walker"
        flavorText = "The king of Yavimaya's waters pays constant attention to his subjects . . . and thrives on their adulation."
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9ccba208-1e24-45bb-a556-a3eb936efb10.jpg?1783946064"
        ruling("2016-06-08", "Emperor Crocodile’s ability will trigger if you don’t control another creature, even if it’s only for a brief moment during the resolution of another spell or ability (such as that of Brago, King Eternal).")
        ruling("2016-06-08", "The ability only checks if you control no other creatures at the time it triggers. It does not check again on resolution, so gaining control of a creature before then will not save Emperor Crocodile.")
    }
}
