package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AvengingHuntbonder = card("Avenging Huntbonder") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Warrior"
    power = 3
    toughness = 3
    oracleText = "Double strike\n" +
        "Whenever this creature attacks, put a double strike counter on another target attacking creature."

    keywords(Keyword.DOUBLE_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature.attacking().other())
        effect = Effects.AddCounters(CounterType.DOUBLE_STRIKE, 1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Evyn Fong"
        flavorText = "\"I teach the cubs how to kill the two-legs quickly, and why it's best for the pride.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24ad6b07-3487-4e19-b554-196697a413df.jpg?1783931226"
    }
}
