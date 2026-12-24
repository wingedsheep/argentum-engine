package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FrenziedFugue = card("Frenzied Fugue") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant permanent\n" +
        "When this Aura enters and at the beginning of your upkeep, gain control of enchanted permanent " +
        "until end of turn. Untap that permanent. It gains haste until end of turn."

    auraTarget = TargetObject(filter = TargetFilter.Permanent)

    val seize = Effects.GainControl(EffectTarget.EnchantedPermanent, Duration.EndOfTurn) then
        Effects.Untap(EffectTarget.EnchantedPermanent) then
        Effects.GrantKeyword(Keyword.HASTE, EffectTarget.EnchantedPermanent)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = seize
    }
    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = seize
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "18"
        artist = "Tony Foti"
        flavorText = "Forever after, she lived in fear of the madness reclaiming her."
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d095412d-874b-4d5d-9672-6074bbc4fcf5.jpg?1783937088"
        ruling("2016-11-08", "The triggered ability triggers both when Frenzied Fugue enters the battlefield and at the beginning of your upkeep. You don't have to choose only one.")
        ruling("2016-11-08", "You won't control the enchanted permanent as your upkeep begins. Any \"at the beginning of your upkeep\" abilities it has won't trigger during your upkeep (unless you already controlled the permanent). Similarly, if you have an \"at the beginning of your upkeep\" ability that targets a permanent you control, that ability can't target it.")
    }
}
