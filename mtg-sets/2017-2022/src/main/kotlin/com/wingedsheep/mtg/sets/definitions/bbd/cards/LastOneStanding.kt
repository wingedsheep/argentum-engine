package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val LastOneStanding = card("Last One Standing") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Sorcery"
    oracleText = "Choose a creature at random, then destroy the rest."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature)
            val (_, others) = chooseRandomSplit(1, from = creatures)
            destroy(others)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Svetlin Velinov"
        flavorText = "Some train all their lives for a shot at the title. Some just get really, really lucky."
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87e2ee71-293d-452b-89a5-b15990186f5b.jpg?1783934851"
        ruling("2018-06-08", "Players can’t take actions between the time the creature is randomly chosen and the time the rest are destroyed.")
        ruling("2018-06-08", "The creature chosen at random isn’t targeted, so an opponent’s creature with hexproof can be chosen this way.")
    }
}
