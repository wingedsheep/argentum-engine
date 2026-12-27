package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SludgeTitan = card("Sludge Titan") {
    manaCost = "{4}{B/G}{B/G}"
    colorIdentity = "BG"
    typeLine = "Creature — Zombie Giant"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "Whenever this creature enters or attacks, mill five cards. You may put a creature card and/or a land card from among them into your hand."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.Pipeline {
            val milled = mill(5)
            val (creature, remaining) = chooseUpToSplit(1, milled, filter = GameObjectFilter.Creature)
            val land = chooseUpTo(1, remaining, filter = GameObjectFilter.Land)
            toHand(creature)
            toHand(land)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Warren Mahy"
        flavorText = "A hideous, living residue of countless corpses dissolving anonymously in the scummy depths."
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f429617d-7134-4749-af8c-398eee68565d.jpg?1783912572"
    }
}
