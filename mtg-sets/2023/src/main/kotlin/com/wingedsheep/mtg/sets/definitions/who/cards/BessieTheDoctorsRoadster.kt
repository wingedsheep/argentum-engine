package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BessieTheDoctorsRoadster = card("Bessie, the Doctor's Roadster") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Vehicle"
    power = 3
    toughness = 4
    oracleText = "Haste\n" +
        "Whenever Bessie attacks, another target legendary creature can't be blocked this turn.\n" +
        "Crew 2 (Tap any number of creatures you control with total power 2 or more: This Vehicle becomes " +
        "an artifact creature until end of turn.)"

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter(GameObjectFilter.Creature.legendary()).other())
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "171"
        artist = "David Auden Nash"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5bb585d-2b49-44a0-93d0-98dc8e0727c2.jpg?1783914618"
    }
}
