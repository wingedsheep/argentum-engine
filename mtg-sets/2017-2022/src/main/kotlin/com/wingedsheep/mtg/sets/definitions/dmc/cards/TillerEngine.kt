package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TillerEngine = card("Tiller Engine") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 1
    toughness = 3
    oracleText = "Whenever a land you control enters tapped, choose one —\n" +
        "• Untap that land.\n" +
        "• Tap target nonland permanent an opponent controls."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).entersTapped()
        effect = ModalEffect.chooseOne(
            mode("Untap that land.") {
                effect = Effects.Untap(EffectTarget.TriggeringEntity)
            },
            mode("Tap target nonland permanent an opponent controls.") {
                val t = target(TargetFilter.NonlandPermanent.opponentControls())
                effect = Effects.Tap(t)
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa793e56-827c-4ba0-b330-4010a84e75f3.jpg?1783921470"
    }
}
