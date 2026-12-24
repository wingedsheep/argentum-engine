package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.withSubtypeFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.OptionType

val KindredSummons = card("Kindred Summons") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Choose a creature type. Reveal cards from the top of your library until you reveal X creature " +
        "cards of the chosen type, where X is the number of creatures you control of that type. Put those " +
        "cards onto the battlefield, then shuffle the rest of the revealed cards into your library."

    spell {
        effect = Effects.Pipeline {
            val type = chooseOption(OptionType.CREATURE_TYPE)
            val creatures = GameObjectFilter.Creature.withSubtypeFromVariable(type)
            val x = DynamicAmounts.distinctEntitiesIn(gather(creatures.youControl()))
            val (matching, shown) = gatherUntilMatch(creatures, count = x)
            reveal(shown)
            move(matching, CardDestination.ToZone(Zone.BATTLEFIELD))
            run(Effects.ShuffleLibrary())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Ryan Pancoast"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/2138a618-8ee7-4965-b597-d3e6339a3a6f.jpg?1783935940"
        ruling("2017-08-25", "If you reveal your entire library and reveal fewer than X creature cards of the chosen type, you'll put the cards of the chosen type that you did reveal onto the battlefield and shuffle your library.")
    }
}
