package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PutridWarrior = card("Putrid Warrior") {
    manaCost = "{W}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Zombie Soldier Warrior"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature deals damage, choose one —\n" +
        "• Each player loses 1 life.\n" +
        "• Each player gains 1 life."

    triggeredAbility {
        trigger = Triggers.self.dealsDamage()
        effect = ModalEffect.chooseOne(
            mode("Each player loses 1 life") {
                effect = Effects.ForEachPlayer(Player.Each, Effects.LoseLife(1, EffectTarget.Controller))
            },
            mode("Each player gains 1 life") {
                effect = Effects.ForEachPlayer(Player.Each, Effects.GainLife(1))
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "117"
        artist = "Ray Lago"
        flavorText = "\"I do not like it,\" said Grizzlegom, \"but I will take every soldier I can get.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17fce298-3338-4f41-8156-ab6322951a76.jpg?1783945330"
    }
}
