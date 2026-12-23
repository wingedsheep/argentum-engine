package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.ModeOption
import com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.references.SeatDirection

val PramikonSkyRampart = card("Pramikon, Sky Rampart") {
    manaCost = "{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Wall"
    power = 1
    toughness = 5
    oracleText = "Flying, defender\n" +
        "As Pramikon enters, choose left or right.\n" +
        "Each player may attack only the nearest opponent in the chosen direction and planeswalkers " +
        "controlled by that opponent."

    keywords(Keyword.FLYING, Keyword.DEFENDER)

    replacementEffect(
        EntersWithChoice(
            choiceType = ChoiceType.MODE,
            modeOptions = listOf(ModeOption("left", "Left"), ModeOption("right", "Right")),
        ),
    )

    for (direction in SeatDirection.entries) {
        staticAbility {
            condition = SourceChosenModeIs(direction.name.lowercase())
            ability = CantAttackUnless(
                condition = Conditions.PlayerIs(
                    Player.DefendingPlayer,
                    Player.Neighbor(direction, Player.ControllerOfIterationEntity, opponentsOnly = true),
                ),
                filter = GroupFilter.AllCreatures,
                excludedDefenderTypes = setOf(CardType.BATTLE),
            )
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "47"
        artist = "Richard Wright"
        flavorText = "Its colors entrance aggressors, directing their violence."
        imageUri = "https://cards.scryfall.io/normal/front/8/5/8569ad47-a243-402d-899f-4e6b17ea4e1e.jpg?1783932798"
        ruling("2019-08-23", "If two Pramikons on the battlefield disagree on which direction three or more players must attack, players can't attack at all.")
        ruling("2019-08-23", "If no choice was made for Pramikon (perhaps because it's actually Volrath, the Shapestealer in an impressively clever disguise), its last ability has no effect.")
        ruling("2019-08-23", "In a multiplayer game, players may use any mutually agreeable method to determine seating order after they've chosen decks but before the game begins. If players can't agree (perhaps because Pramikon has them worried about who their nearest opponent is), players should be seated randomly.")
    }
}
