package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CourtHussar = card("Court Hussar") {
    manaCost = "{2}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Vedalken Knight"
    power = 1
    toughness = 3
    oracleText = "Vigilance\n" +
        "When this creature enters, look at the top three cards of your library, then put one of them into " +
        "your hand and the rest on the bottom of your library in any order.\n" +
        "When this creature enters, sacrifice it unless {W} was spent to cast it."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.lookAtTopAndKeep(
            count = 3,
            keepCount = 1,
            keepDestination = CardDestination.ToZone(Zone.HAND),
            restDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
            restOrder = CardOrder.ControllerChooses
        )
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.Not(Conditions.ManaSpentToCastIncludes(requiredWhite = 1))
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "22"
        artist = "Ron Spears"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/4970f492-d4fc-4833-a083-05e422a3c456.jpg?1783943442"
        ruling("2006-05-01", "If this enters in a way other than announcing it as a spell, then the appropriate mana can't have been paid, and you'll have to sacrifice it.")
    }
}
