package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Glint Hawk Idol
 * {2}
 * Artifact
 * Whenever another artifact you control enters, you may have this artifact become a 2/2 Bird
 * artifact creature with flying until end of turn.
 * {W}: This artifact becomes a 2/2 Bird artifact creature with flying until end of turn.
 */
val GlintHawkIdol = card("Glint Hawk Idol") {
    manaCost = "{2}"
    colorIdentity = "W"
    typeLine = "Artifact"
    oracleText = "Whenever another artifact you control enters, you may have this artifact become a 2/2 Bird artifact creature with flying until end of turn.\n" +
        "{W}: This artifact becomes a 2/2 Bird artifact creature with flying until end of turn."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Artifact.youControl()).enters()
        effect = Effects.May(
            Effects.BecomeCreature(
                power = 2,
                toughness = 2,
                keywords = setOf(Keyword.FLYING),
                creatureTypes = setOf("Bird"),
                addTypes = setOf("ARTIFACT")
            )
        )
    }

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.BecomeCreature(
            power = 2,
            toughness = 2,
            keywords = setOf(Keyword.FLYING),
            creatureTypes = setOf("Bird"),
            addTypes = setOf("ARTIFACT")
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "156"
        artist = "Dave Allsop"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a742da4-638d-4888-94f1-db2f4ada9f94.jpg?1783941709"
    }
}
