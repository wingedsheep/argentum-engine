package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MomoRambunctiousRascal = card("Momo, Rambunctious Rascal") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Lemur Bat Ally"
    power = 1
    toughness = 1
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "When Momo enters, he deals 4 damage to target tapped creature an opponent controls."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Creature.tapped().opponentControls()))
        effect = Effects.DealDamage(4, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "217"
        artist = "Tomoyo Asatani"
        flavorText = "\"Where's Momo?\"\n—A common query among Team Avatar"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1ce491a2-bb43-48fc-acc7-273bc7f418d5.jpg?1783904787"
    }
}
