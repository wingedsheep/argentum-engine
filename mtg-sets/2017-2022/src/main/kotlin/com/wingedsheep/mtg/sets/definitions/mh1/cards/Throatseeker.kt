package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Throatseeker = card("Throatseeker") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Ninja"
    power = 3
    toughness = 2
    oracleText = "Unblocked attacking Ninjas you control have lifelink."

    staticAbility {
        ability = GrantKeyword(
            Keyword.LIFELINK,
            GroupFilter(GameObjectFilter.Creature.withSubtype("Ninja").youControl().attacking().unblocked())
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "110"
        artist = "Dmitry Burmak"
        flavorText = "\"I just felt a drip. It must be about to rain.\"\n—Stoneway Market vendor, last words"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b07b3736-25e7-46f2-bea5-543ec13995b1.jpg?1783933119"
        ruling("2019-06-14", "If an unblocked attacking Ninja you control leaves combat (most likely because the combat phase has ended), it no longer has lifelink.")
        ruling("2019-06-14", "Throatseeker’s effect applies only after blockers have been declared. Before then, attacking creatures are neither blocked nor unblocked.")
    }
}
