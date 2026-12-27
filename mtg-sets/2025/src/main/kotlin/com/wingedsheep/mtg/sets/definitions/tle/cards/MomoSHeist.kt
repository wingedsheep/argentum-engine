package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MomoSHeist = card("Momo's Heist") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Gain control of target artifact. Untap it. It gains haste. At the beginning of the next end step, " +
        "sacrifice it."

    spell {
        val t = target(TargetFilter.Artifact)
        effect = Effects.GainControl(t) then
            Effects.Untap(t) then
            Effects.GrantKeyword(Keyword.HASTE, t, Duration.Permanent) then
            Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.SacrificeTarget(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Brian Yuen"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bfc80abe-c36e-4a96-82d5-4d4c1a793ae4.jpg?1783904837"
    }
}
