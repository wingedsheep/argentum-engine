package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BrassHerald = card("Brass Herald") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 2
    toughness = 2
    oracleText = "As this creature enters, choose a creature type.\n" +
        "When this creature enters, reveal the top four cards of your library. Put all creature cards of " +
        "the chosen type revealed this way into your hand and the rest on the bottom of your library in " +
        "any order.\n" +
        "Creatures of the chosen type get +1/+1."

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.revealTopPutAllMatchingToHand(
            count = 4,
            filter = GameObjectFilter.Creature.withChosenSubtype(),
            restOrder = CardOrder.ControllerChooses,
        )
    }

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.withChosenSubtype()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "133"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89bd60a7-2ba4-4fce-bf74-2ea9b8fd4dbe.jpg?1783945327"
        ruling("2020-11-10", "You must choose an existing creature type, such as Human or Warrior. You could even choose Coward, if you dared. Card types such as artifact and supertypes such as legendary can't be chosen.")
        ruling("2020-11-10", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to creatures of the chosen type may become lethal if Brass Herald leaves the battlefield during that turn.")
        ruling("2020-11-10", "The choice of creature type is made as Brass Herald enters the battlefield. Players can't take any actions between the time the choice is made and the time the appropriate creatures begin to get +1/+1.")
    }
}
