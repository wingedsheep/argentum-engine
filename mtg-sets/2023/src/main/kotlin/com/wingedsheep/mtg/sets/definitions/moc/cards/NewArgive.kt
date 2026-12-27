package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NewArgive = card("New Argive") {
    colorIdentity = ""
    typeLine = "Plane — Dominaria"
    oracleText = "Whenever a historic creature you control attacks, it gets +2/+2 until end of turn. (Artifacts, legendaries, and Sagas are historic.)\nWhenever chaos ensues, reveal cards from the top of your library until you reveal a historic card. Put that card into your hand and the rest on the bottom of your library in a random order."

    triggeredAbility {
        trigger = Triggers.a((GameObjectFilter.Creature and GameObjectFilter.Historic).youControl()).attacks()
        effect = Effects.ModifyStats(2, 2, EffectTarget.TriggeringEntity)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Patterns.Library.revealUntilMatchToHand(GameObjectFilter.Historic)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "59"
        artist = "Leon Tukker"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e22ac94f-03a7-49ee-a059-fc123708962e.jpg?1783917267"
        ruling("2023-04-14", "Once a historic creature you control attacks, it will keep the +2/+2 for the entire turn, even if it stops being historic later that turn.")
        ruling("2023-04-14", "It’s not easy to attack with Sagas, but doing so makes for a great story.")
    }
}
