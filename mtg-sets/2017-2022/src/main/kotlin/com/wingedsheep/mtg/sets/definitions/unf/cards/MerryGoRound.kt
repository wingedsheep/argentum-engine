package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MerryGoRound = card("Merry-Go-Round") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Creatures you control with power 2 or less gain horsemanship until end of turn. (They can't be blocked except by creatures with horsemanship.)"

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Patterns.Group.grantKeywordToAll(
            Keyword.HORSEMANSHIP, GroupFilter(GameObjectFilter.Creature.youControl().powerAtMost(2))
        )
    }

    metadata {
        attractionFaces = mapOf(
            "222a" to AttractionFace(setOf(2, 6), "https://cards.scryfall.io/normal/front/9/d/9df9d6db-5b97-464b-a880-364fa33567e8.jpg?1783920492"),
            "222b" to AttractionFace(setOf(5, 6), "https://cards.scryfall.io/normal/front/9/3/93d4e4af-0587-40ea-86f1-992c80240adb.jpg?1783920493"),
        )
        rarity = Rarity.RARE
        collectorNumber = "222a"
        artist = "Carl Critchlow"
        flavorText = "Ensconced in a slow time bubble that makes a five-minute ride take nine hours, the carousel is a very popular childcare option."
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9df9d6db-5b97-464b-a880-364fa33567e8.jpg?1783920492"
    }
}
