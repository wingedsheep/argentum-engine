package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CopyExceptions

val ImposterMech = card("Imposter Mech") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Artifact — Vehicle"
    power = 3
    toughness = 1
    oracleText = "You may have this Vehicle enter as a copy of a creature an opponent controls, except it's a " +
        "Vehicle artifact with crew 3 and it loses all other card types.\n" +
        "Crew 3"

    replacementEffect(
        EntersAsCopy(
            optional = true,
            copyFilter = GameObjectFilter.Creature.opponentControls(),
            exceptions = CopyExceptions(
                overrideCardTypes = setOf(CardType.ARTIFACT),
                addedSubtypes = setOf(Subtype.VEHICLE),
                addedKeywords = setOf(Keyword.CREW),
                addedNumericKeywords = listOf(KeywordAbility.Numeric(Keyword.CREW, 3))
            )
        )
    )

    keywordAbility(KeywordAbility.crew(3))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Andrew Mar"
        flavorText = "The best way to fight evil is with its own weapons."
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59b7450c-3163-4f12-9af1-2e998a6c36cf.jpg?1783923994"
        ruling("2022-02-18", "Imposter Mech does not copy any subtypes related to a card type that it lost. For example, if Imposter Mech enters the battlefield as a copy of a 1/1 Human Soldier token, it is neither a Human nor a Soldier. It won't gain those subtypes if it is later crewed.")
        ruling("2022-02-18", "If Imposter Mech enters the battlefield as a copy of a creature that was also a planeswalker, it loses both the planeswalker and creature card types. Its controller may activate any loyalty abilities it now has as normal, but it notably cannot be attacked and it does not lose loyalty counters when it is dealt damage.")
    }
}
