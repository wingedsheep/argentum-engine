package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LivingLightningChargedUp = card("Living Lightning, Charged Up") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Elemental Hero"
    power = 3
    toughness = 3
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "Haste (This creature can attack and {T} as soon as he comes under your control.)\n" +
        "At the beginning of combat on your turn, another target creature you control gets +1/+0 and gains " +
        "haste until end of turn."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.ModifyStats(1, 0, t) then Effects.GrantKeyword(Keyword.HASTE, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "764"
        artist = "Junggeun Yoon"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95b3f213-434a-45e7-bc09-7ada7728c802.jpg?1783903024"
    }
}
