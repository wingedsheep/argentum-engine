package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DebtorsKnell = card("Debtors' Knell") {
    manaCost = "{4}{W/B}{W/B}{W/B}"
    colorIdentity = "WB"
    typeLine = "Enchantment"
    oracleText = "({W/B} can be paid with either {W} or {B}.)\n" +
        "At the beginning of your upkeep, put target creature card from a graveyard onto the battlefield " +
        "under your control."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val t = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.PutOntoBattlefieldFromGraveyard(t, underYourControl = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141"
        artist = "Kev Walker"
        flavorText = "One moment, conscious only of a sense of repose. The next moment, hearing the trudge of his own footsteps. He sighed and squinted into the glare ahead."
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63a76c61-fd84-458d-9bc0-583768f4275a.jpg?1783943466"
    }
}
