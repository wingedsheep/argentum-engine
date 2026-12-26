package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MoggSentry = card("Mogg Sentry") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 1
    toughness = 1
    oracleText = "Whenever an opponent casts a spell, this creature gets +2/+2 until end of turn."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts()
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Edward P. Beard, Jr."
        flavorText = "\"Nobody stands in one place better than a mogg.\"\n—Tahngarth"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/8536ec54-cebd-4d44-8e52-42344a3e6daa.jpg?1783945615"
    }
}
