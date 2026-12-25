package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Grollub = card("Grollub") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Beast"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature is dealt damage, each opponent gains that much life."

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount(), EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63"
        artist = "Chippy"
        flavorText = "Mogglings caught in a misdeed often blame the grollub. Even though the creature is usually innocent, no taskmaster can resist an excuse to beat it."
        imageUri = "https://cards.scryfall.io/normal/front/4/7/47f6301a-d581-4aaf-9993-3013323074aa.jpg?1783946517"
    }
}
