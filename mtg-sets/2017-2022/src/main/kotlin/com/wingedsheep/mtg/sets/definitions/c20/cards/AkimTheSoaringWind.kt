package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AkimTheSoaringWind = card("Akim, the Soaring Wind") {
    manaCost = "{2}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Bird Dinosaur"
    power = 3
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever you create one or more tokens for the first time each turn, create a 1/1 white Bird " +
        "creature token with flying.\n" +
        "{3}{U}{R}{W}: Creature tokens you control gain double strike until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.createsToken(firstTimeEachTurn = true)
        effect = Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.WHITE),
                creatureTypes = setOf("Bird"),
                keywords = setOf(Keyword.FLYING),
                imageUri = "https://cards.scryfall.io/normal/front/7/4/74bc5a99-095d-437e-8aa9-30845196dd1b.jpg?1783931105",
            )
    }

    activatedAbility {
        cost = Costs.Mana("{3}{U}{R}{W}")
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.token().youControl())) {
            Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, it)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "6"
        artist = "Filip Burburan"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/23736c5f-bd1c-4505-8639-5fb92cd74b21.jpg?1783931233"
    }
}
