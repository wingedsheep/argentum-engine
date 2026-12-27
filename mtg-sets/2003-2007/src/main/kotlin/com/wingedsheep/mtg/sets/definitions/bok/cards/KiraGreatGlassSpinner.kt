package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val KiraGreatGlassSpinner = card("Kira, Great Glass-Spinner") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Creatures you control have \"Whenever this creature becomes the target of a spell or ability for the first time each turn, counter that spell or ability.\""

    keywords(Keyword.FLYING)

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.becomesTarget(firstTimeEachTurn = true),
                effect = Effects.CounterTargetingSource()
            ),
            filter = GroupFilter.AllCreaturesYouControl
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Kev Walker"
        flavorText = "Each spell is an intricate tapestry, and Kira is the great unraveler."
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc73a66f-4745-40c2-9c90-96396f6e7bce.jpg?1783944206"
    }
}
