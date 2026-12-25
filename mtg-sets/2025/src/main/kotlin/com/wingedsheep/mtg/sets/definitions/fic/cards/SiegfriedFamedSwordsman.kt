package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SiegfriedFamedSwordsman = card("Siegfried, Famed Swordsman") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Warrior Rogue"
    power = 2
    toughness = 2
    oracleText = "Menace\n" +
        "When Siegfried enters, mill three cards. Then put X +1/+1 counters on Siegfried, where X is twice " +
        "the number of creature cards in your graveyard."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.mill(3) then
            Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.creatureCardsInYourGraveyard() * 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Crystal Fae"
        flavorText = "Recent rumors speak of an impostor that shows up and masquerades as Siegfried himself."
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69dadb0c-413e-4658-9cdc-23a65df7a800.jpg?1783906357"
        ruling("2025-06-06", "The value of X is calculated only once, as Siegfried's last ability resolves.")
    }
}
