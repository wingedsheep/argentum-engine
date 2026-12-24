package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GravitonFundamentalForce = card("Graviton, Fundamental Force") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Villain"
    power = 3
    toughness = 3
    oracleText = "Whenever you draw your second card each turn, choose one —\n" +
        "• Target creature gains flying until end of turn. (It can't be blocked except by creatures with " +
        "flying or reach.)\n" +
        "• Tap target creature."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = ModalEffect.chooseOne(
            mode("Target creature gains flying until end of turn") {
                val t = target(TargetFilter.Creature)
                effect = Effects.GrantKeyword(Keyword.FLYING, t)
            },
            mode("Tap target creature") {
                val t = target(TargetFilter.Creature)
                effect = Effects.Tap(t)
            }
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "531"
        artist = "Nino Is"
        flavorText = "\"I don't think you understand the gravity of the situation. Let me show you!\""
        imageUri = "https://cards.scryfall.io/normal/front/1/2/127cfe92-0433-46b7-a2b4-c0d858ce8c6c.jpg?1783903103"
    }
}
