package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EzurisPredation = card("Ezuri's Predation") {
    manaCost = "{5}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "For each creature your opponents control, create a 4/4 green Phyrexian Beast creature token. Each " +
        "of those tokens fights a different one of those creatures."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(GroupFilter.AllCreaturesOpponentsControl)
            run(Effects.CreateToken(
                count = creatures.count,
                power = 4, toughness = 4,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Phyrexian", "Beast"),
                imageUri = "https://cards.scryfall.io/normal/front/9/2/920f4eca-4e0c-4cbc-9a9b-a5b4b447d49d.jpg?1783938019",
            ))
            val fighters = forEachInCollectionAccumulating(creatures) { assigned ->
                chooseExactly(
                    1,
                    exclude(CollectionSlot.CreatedTokens, assigned),
                    prompt = "Choose an unassigned token to fight this creature",
                    useTargetingUI = true,
                )
            }
            run(Effects.FightPairs(fighters, creatures))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Svetlin Velinov"
        flavorText = "\"Those who do not submit will be consumed.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d9b4ad1-3d5c-43b6-9284-9ec427936dd2.jpg?1783938109"
        ruling("2015-11-04", "You choose which Beast is fighting which creature an opponent controls.")
        ruling("2015-11-04", "If Ezuri's Predation creates more than one token for any given creature (due to an effect such as the one Doubling Season creates), the extra tokens won't fight any creature.")
        ruling("2015-11-04", "Players can't cast spells or activate any abilities in between the Beasts entering the battlefield and fighting the other creatures. If the Beasts entering the battlefield cause any abilities to trigger, those abilities will be put onto the stack after Ezuri's Predation is finished resolving.")
        ruling("2015-11-04", "Each of the \"fights\" happens at the same time.")
    }
}
