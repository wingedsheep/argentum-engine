package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SyntheticDestiny = card("Synthetic Destiny") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Exile all creatures you control. At the beginning of the next end step, reveal cards from the top " +
        "of your library until you reveal that many creature cards, put all creature cards revealed this " +
        "way onto the battlefield, then shuffle the rest of the revealed cards into your library."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(GroupFilter.AllCreaturesYouControl)
            val exiled = moveTracked(creatures, CardDestination.ToZone(Zone.EXILE), name = "exiledCreatures")
            run(
                Effects.CreateDelayedTrigger(
                    step = Step.END,
                    carry = listOf(exiled),
                    effect = Effects.Pipeline {
                        val (matches, revealed) = gatherUntilMatch(GameObjectFilter.Creature, count = exiled.count)
                        reveal(revealed)
                        move(matches, CardDestination.ToZone(Zone.BATTLEFIELD))
                        run(Effects.ShuffleLibrary())
                    },
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Dave Kendall"
        flavorText = "To Jin-Gitaxias, perfection is not a goal, but a process."
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6ab025e6-9ee7-45f0-b829-199637eb0038.jpg?1783938115"
        ruling("2015-11-04", "The cards you exile will stay in exile. They're not part of the group you shuffle into your library.")
        ruling("2015-11-04", "If you don't reveal any noncreature cards this way (perhaps because all the creature cards you needed were on top of your library), you still shuffle your library.")
        ruling("2015-11-04", "The creature cards will enter the battlefield simultaneously.")
        ruling("2015-11-04", "Creature tokens you exile this way will count toward the number of creature cards you put onto the battlefield.")
        ruling("2015-11-04", "If you exile your commander as Synthetic Destiny resolves, you may not put it into the command zone until after Synthetic Destiny is finished resolving. It will still count toward the number of creature cards you put onto the battlefield.")
        ruling("2015-11-04", "If the number of creatures you exile is greater than the number of creature cards remaining in your library, you'll wind up revealing your entire library, putting all creature cards revealed that way onto the battlefield, then shuffling your library.")
    }
}
