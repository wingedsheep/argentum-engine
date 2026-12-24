package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MistsOfLorien = card("Mists of Lórien") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Replicate {U} (When you cast this spell, copy it for each time you paid its replicate cost. You " +
        "may choose new targets for the copies.)\n" +
        "Return target nonland permanent and each other nonland permanent with the same mana value as that " +
        "permanent to their owners' hands."

    keywordAbility(KeywordAbility.replicate("{U}"))

    spell {
        val t = target(TargetFilter.NonlandPermanent)
        effect = Patterns.Group.returnAllToHand(GroupFilter(GameObjectFilter.NonlandPermanent.sharingManaValueWith(t)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "501"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb23c5fc-3172-44c3-9d3a-ec619c6c4824.jpg?1783914199"
        ruling("2023-11-03", "If a permanent has {X} in its mana cost, X is 0 when determining its mana value.")
        ruling("2023-11-03", "If the target nonland permanent is an illegal target as Mists of Lórien tries to resolve, it won't resolve and none of its effects will happen. No permanents will be returned to their owners' hands.")
        ruling("2023-11-03", "A copy of a spell can be countered like any other spell, but it must be countered individually. Countering a spell with replicate won't affect the copies.")
    }
}
