package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ChiefMilesOBrien = card("Chief Miles O'Brien") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Artificer"
    power = 2
    toughness = 4
    oracleText = "Seek out — Whenever you draw your second card each turn, double the number of each kind of " +
        "counter on target artifact or creature you control."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        val t = target(TargetFilter(GameObjectFilter.CreatureOrArtifact.youControl()))
        effect = Effects.DoubleAllCounters(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Alex Negrea"
        flavorText = "Engineers on *Galaxy*-class ships might be able to replicate every spare part they need, but away from Federation supply lines, more ingenuity may be required."
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8d20229-bae2-4130-8a93-302d2ad5eef0.jpg?1793111714"
        ruling("2026-10-07", "A permanent with a seek out ability doesn't need to have been under your control when the first card is drawn for its ability to trigger. As long as you control it when you draw your second card in a turn, that ability will trigger.")
        ruling("2026-10-07", "To double the number of each kind of counter on an artifact or creature, put another counter on it for each counter it already has. Effects that interact with counters being put onto artifacts or creatures apply as appropriate.")
    }
}
