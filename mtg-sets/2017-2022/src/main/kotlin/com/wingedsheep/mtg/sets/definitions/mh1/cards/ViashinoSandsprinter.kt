package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ViashinoSandsprinter = card("Viashino Sandsprinter") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard Warrior"
    power = 4
    toughness = 1
    oracleText = "Trample, haste\n" +
        "At the beginning of the end step, return this creature to its owner's hand. (Return it only if it's on the battlefield.)\n" +
        "Cycling {R} ({R}, Discard this card: Draw a card.)"

    keywords(Keyword.TRAMPLE, Keyword.HASTE)
    keywordAbility(KeywordAbility.cycling("{R}"))

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "153"
        artist = "Jason A. Engle"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7d1def0-1450-44ec-b7c4-0fa50fe12c15.jpg?1783933103"
    }
}
