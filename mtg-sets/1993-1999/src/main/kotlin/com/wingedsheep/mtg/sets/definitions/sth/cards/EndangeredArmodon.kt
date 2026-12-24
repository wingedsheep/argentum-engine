package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EndangeredArmodon = card("Endangered Armodon") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elephant"
    power = 4
    toughness = 5
    oracleText = "When you control a creature with toughness 2 or less, sacrifice this creature."

    stateTriggeredAbility {
        condition = Conditions.YouControl(GameObjectFilter.Creature.toughnessAtMost(2))
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "107"
        artist = "Kev Walker"
        flavorText = "These are its last days. Its doom to be remembered only until the hunters hunger again."
        imageUri = "https://cards.scryfall.io/normal/front/2/9/29d43e8f-a914-44ed-bbd3-3746fb4ea6da.jpg?1783946550"
    }
}
