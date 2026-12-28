package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RoboPinata = card("Robo-Piñata") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Clown Robot"
    power = 2
    toughness = 1
    oracleText = "When Robo-Piñata dies, choose one —\n" +
        "• You get {TK}{TK}.\n" +
        "• You may put a sticker on a nonland permanent you own."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Modal(
            listOf(
                mode("Get two tickets") { effect = Effects.AddCounters(CounterType.TICKET, 2, EffectTarget.Controller) },
                mode("Put a sticker on a nonland permanent you own") { effect = Effects.PutSticker() }
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "25"
        artist = "Jeff Miracola"
        flavorText = "\"I AM FILLED WITH DELICIOUS CANDY. I AM NOT A TRICK.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8febd2c-2f6a-47c6-bebc-6f80e175ee95.jpg?1783920607"
    }
}
