package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.UntapLimitPerStep

val StorageMatrix = card("Storage Matrix") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As long as this artifact is untapped, each player chooses artifact, creature, or land during " +
        "their untap step. That player can untap only permanents of the chosen type this step."

    staticAbility {
        condition = Conditions.SourceIsUntapped
        ability = UntapLimitPerStep(
            GameObjectFilter.Permanent, max = 0,
            exceptChosenType = listOf(CardType.ARTIFACT, CardType.CREATURE, CardType.LAND)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "138"
        artist = "Patrick Ho"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77378279-024c-4c36-b5bf-6294fe5c32f5.jpg?1783946055"
        ruling("2005-08-01", "Permanents with multiple types untap if any of their types is chosen. For example, an artifact creature untaps if either artifact or creature is chosen.")
        ruling("2005-08-01", "If another effect limits the number of permanents that untap, that number combines with Storage Matrix’s effect. For example, Imi Statue says “players can’t untap more than one artifact during their untap steps.” If both Imi Statue and an untapped Storage Matrix are on the battlefield, and you choose “artifact,” only one artifact untaps.")
        ruling("2004-10-04", "This card’s ability does not override effects which prevent a permanent from untapping.")
    }
}
