package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HarrierGriffin = card("Harrier Griffin") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Griffin"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "At the beginning of your upkeep, tap target creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val creature = target(TargetFilter.Creature)
        effect = Effects.Tap(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Jim Nelson"
        flavorText = "Moon Market merchants sell a bottled scent to cutpurses and other criminals. Those doused in the liquid become \"griffin bait.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/7/2781696e-e70c-4c96-b3aa-75be51cdc68e.jpg"
        ruling("2006-02-01", "If your opponents control no creatures, you must target Harrier Griffin or another of your own creatures.")
    }
}
