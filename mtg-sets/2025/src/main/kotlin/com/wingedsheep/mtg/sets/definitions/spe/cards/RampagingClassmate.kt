package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RampagingClassmate = card("Rampaging Classmate") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard Berserker"
    power = 3
    toughness = 2
    oracleText = "Whenever this creature attacks, it gets +1/+0 until end of turn for each other attacking creature."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking(), excludeSelf = true).count(),
            DynamicAmounts.fixed(0), EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "16"
        artist = "Xabi Gaztelua"
        flavorText = "\"I just . . . just . . . wanted to be special . . . like you, Gwen.\"\n—Lizard, Peter Parker (Earth-65)"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58bd0a52-3e71-4059-b1c5-b3b3e3e99cfd.jpg?1783905369"
    }
}
