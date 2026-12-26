package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KeldonBerserker = card("Keldon Berserker") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Soldier Berserker"
    power = 2
    toughness = 3
    oracleText = "Whenever this creature attacks, if you control no untapped lands, it gets +3/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.YouControl(GameObjectFilter.Land.untapped(), negate = true)
        effect = Effects.ModifyStats(3, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Paolo Parente"
        flavorText = "They fight beyond thought, beyond fear, and beyond mercy."
        imageUri = "https://cards.scryfall.io/normal/front/d/a/daa3f9c0-66ff-4b94-b0c3-e1c65d2040b9.jpg?1783945778"
    }
}
