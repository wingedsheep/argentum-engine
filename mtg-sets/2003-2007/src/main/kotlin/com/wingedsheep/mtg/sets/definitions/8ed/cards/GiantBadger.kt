package com.wingedsheep.mtg.sets.definitions.`8ed`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GiantBadger = card("Giant Badger") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Badger"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature blocks, it gets +2/+2 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "253"
        artist = "Lars Grant-West"
        flavorText = "Disturb a sleeping badger and the snapping of your bones will awaken the countryside."
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10e9dd66-8580-4c96-9ab9-cc392dc6ee74.jpg?1783944676"
    }
}
