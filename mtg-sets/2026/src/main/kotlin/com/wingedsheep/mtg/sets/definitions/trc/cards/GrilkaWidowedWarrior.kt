package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GrilkaWidowedWarrior = card("Grilka, Widowed Warrior") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Klingon Warrior"
    power = 5
    toughness = 5
    oracleText = "When Grilka enters, gain control of target creature an opponent controls until end of turn. Untap " +
        "it. Until end of turn, it gains trample, haste, and \"Whenever this creature deals combat damage " +
        "to a player, create that many tapped Treasure tokens.\""

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.GainControl(t, Duration.EndOfTurn) then Effects.Untap(t) then
            Effects.GrantKeyword(Keyword.TRAMPLE, t) then Effects.GrantKeyword(Keyword.HASTE, t) then
            Effects.GrantTriggeredAbility(
                ability = TriggeredAbility.create(
                    trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer),
                    effect = Effects.CreateTreasure(DynamicAmounts.triggerDamageAmount(), tapped = true)
                ),
                target = t
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70"
        artist = "Lucio Parrillo"
        flavorText = "\"I've been told that you are the one who killed my husband.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63d3add3-be3f-4ced-85c5-a7d4891b11f5.jpg?1794299987"
    }
}
