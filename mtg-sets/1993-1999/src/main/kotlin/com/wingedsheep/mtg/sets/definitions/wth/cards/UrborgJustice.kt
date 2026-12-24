package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val UrborgJustice = card("Urborg Justice") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target opponent sacrifices a creature of their choice for each creature put into your graveyard " +
        "from the battlefield this turn."

    spell {
        val opponent = target(Targets.Opponent)
        val deaths = DynamicAmounts.creaturesDiedThisTurnMatching(GameObjectFilter.Creature.ownedByYou())
        effect = Effects.Sacrifice(GameObjectFilter.Creature, deaths, opponent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "84"
        artist = "Gary Leach"
        flavorText = "\"It is a narrow line between justice and vengeance.\"\n—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/39f322ff-0b04-41ce-90cd-9896f941e703.jpg?1783946731"
        ruling("2004-10-04", "The creatures are chosen on resolution, not on announcement.")
        ruling("2004-10-04", "Does not target the creatures.")
    }
}
