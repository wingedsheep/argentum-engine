package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val IronManFuturistParagon = card("Iron Man, Futurist Paragon") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Artifact Creature — Human Hero"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "At the beginning of combat on your turn, target artifact or creature becomes an artifact creature " +
        "with base power and toughness 5/5 and gains flying."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter(GameObjectFilter.CreatureOrArtifact))
        effect = Effects.BecomeCreature(
            target = t, power = DynamicAmounts.fixed(5), toughness = DynamicAmounts.fixed(5),
            addTypes = setOf("Artifact"), keywords = setOf(Keyword.FLYING), duration = Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "501"
        artist = "Thanh Tuấn"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/266a56d7-c310-4a91-9d1f-a6d55aa17f43.jpg?1783903114"
    }
}
