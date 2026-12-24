package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.ModeOption
import com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val ArchangelOfStrife = card("Archangel of Strife") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "As this creature enters, each player chooses war or peace.\n" +
        "Creatures controlled by players who chose war get +3/+0.\n" +
        "Creatures controlled by players who chose peace get +0/+3."

    keywords(Keyword.FLYING)
    replacementEffect(EntersWithChoice(
        choiceType = ChoiceType.MODE,
        chooser = Player.Each,
        modeOptions = listOf(ModeOption("war", "War"), ModeOption("peace", "Peace"))
    ))

    staticAbility {
        val controller = Player.ControllerOfAffectedEntity
        ability = GrantDynamicStats(
            filter = GroupFilter.AllCreatures,
            powerBonus = DynamicAmounts.conditional(SourceChosenModeIs("war", controller), 3, 0),
            toughnessBonus = DynamicAmounts.conditional(SourceChosenModeIs("peace", controller), 3, 0)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51104596-ffb3-49e3-a1d5-fa294da0d758.jpg?1783941257"
        ruling("2011-09-22", "As soon as Archangel of Strife leaves the battlefield, the bonus stops applying. If it returns to the battlefield, players will be able to make new choices.")
        ruling("2011-09-22", "Archangel of Strife's bonuses apply immediately. Depending on your choice, Archangel of Strife will enter as either a 9/6 or 6/9 creature.")
        ruling("2011-09-22", "The active player chooses war or peace first, followed by each other player in turn order. Each player will know what previous players chose when making their choice.")
        ruling("2011-09-22", "Archangel of Strife's second and third abilities are linked. Similarly, its second and fourth abilities are linked. The bonus a player's creatures get depends only on the choice that player made when Archangel of Strife entered.")
        ruling("2011-09-22", "If there are two Archangels of Strife on the battlefield, and you choose war for one and peace for the other, your creatures get +3/+3.")
    }
}
