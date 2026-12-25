package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LokisScepter = card("Loki's Scepter") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Artifact"
    oracleText = "When Loki's Scepter enters, gain control of target creature until end of turn. Untap that " +
        "creature. Until end of turn, it becomes a Villain in addition to its other types and gains haste.\n" +
        "{T}: Add one mana of any color."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.GainControl(t, Duration.EndOfTurn) then Effects.Untap(t) then
            Effects.AddSubtype("Villain", t) then Effects.GrantKeyword(Keyword.HASTE, t)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "L J Koh"
        flavorText = "\"Nothing is safe from me. Not even your mind.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57e90938-9225-4c15-b4fb-aad2cced2e6a.jpg?1783903282"
    }
}
