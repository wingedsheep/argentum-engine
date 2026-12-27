package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val AeveProgenitorOoze = card("Aeve, Progenitor Ooze") {
    manaCost = "{2}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Ooze"
    power = 2
    toughness = 2
    oracleText = "Storm (When you cast this spell, copy it for each spell cast before it this turn. Copies become tokens.)\n" +
        "Aeve isn't legendary if it's a token.\n" +
        "Aeve enters with a +1/+1 counter on it for each other Ooze you control."

    keywords(Keyword.STORM)

    staticAbility {
        ability = RemoveCardType("LEGENDARY", GroupFilter.source())
        condition = Conditions.SourceMatches(GameObjectFilter.Token)
    }

    replacementEffect(
        EntersWithDynamicCounters(
            count = DynamicAmounts.battlefield(
                Player.You, GameObjectFilter.Permanent.withSubtype("Ooze"), excludeSelf = true
            ).count()
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "148"
        artist = "Andrew Mar"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/dfe9b1b8-dffe-427d-be1e-2c6b8395bd54.jpg?1783926836"
        ruling("2021-06-18", "A copy of a spell can be countered like any other spell, but it must be countered individually. Countering a spell with storm won't affect the copies.")
        ruling("2021-06-18", "The copies are put directly onto the stack. They aren't cast and won't be counted by other spells with storm cast later in the turn.")
        ruling("2021-06-18", "The storm copies enter the battlefield one by one, followed by the original spell. Each of them enters the battlefield with a number of +1/+1 counters equal to the number of Oozes you control as it enters the battlefield. If you don't control any Oozes at the start, the first one enters with no counters, the second one enters with one counter, and so on.")
        ruling("2021-06-18", "Spells cast from zones other than a player's hand and spells that were countered or otherwise failed to resolve are counted by the storm ability.")
        ruling("2021-06-18", "If a spell with storm has targets, you may choose new targets for any of the copies. You can make different choices for each copy.")
        ruling("2021-06-18", "The triggered ability that creates the copies can itself be countered by anything that can counter a triggered ability. If it is countered, no copies will be put onto the stack.")
    }
}
