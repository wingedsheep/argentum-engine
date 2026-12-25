package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.references.SeatDirection
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TeyoGeometricTactician = card("Teyo, Geometric Tactician") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Planeswalker — Teyo"
    oracleText = "When Teyo enters, create a 0/4 white Wall creature token with defender and flying.\n" +
        "+1: You and target opponent each draw a card.\n" +
        "−2: Choose left or right. Until your next turn, each player may attack only the nearest opponent " +
        "in the last chosen direction and planeswalkers controlled by that opponent."

    startingLoyalty = 3

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 0, toughness = 4, count = 1,
            creatureTypes = setOf("Wall"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.DEFENDER, Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/d/0/d08e421a-49ef-448c-9e04-9c5a7e5c071c.jpg?1783915232"
        )
    }

    loyaltyAbility(1) {
        val t = target(Targets.Opponent)
        effect = Effects.DrawCards(1) then Effects.DrawCards(1, t)
    }

    loyaltyAbility(-2) {
        effect = Effects.ChooseAction(SeatDirection.entries.map { direction ->
            EffectChoice(
                direction.label,
                Effects.GrantStaticAbility(
                    CantAttackUnless(
                        condition = Conditions.PlayerIs(
                            Player.DefendingPlayer,
                            Player.Neighbor(direction, from = Player.ControllerOfIterationEntity, opponentsOnly = true)
                        ),
                        filter = GroupFilter.AllCreatures,
                        excludedDefenderTypes = setOf(CardType.BATTLE)
                    ),
                    EffectTarget.Controller, Duration.UntilYourNextTurn
                )
            )
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "725"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c66fa93a-6888-4297-b22e-7d69fd25c0d7.jpg?1783915485"
        ruling("2023-07-28", "In a multiplayer game, players may use any mutually agreeable method to determine seating order after they've chosen decks but before the game begins. If players can't agree, they should be seated randomly.")
        ruling("2023-07-28", "Teyo, Geometric Tactician's last ability doesn't affect creatures that enter the battlefield attacking.")
        ruling("2023-07-28", "If Teyo, Geometric Tactician's last ability and another similar effect disagree on which direction three or more players may attack, players can't attack at all.")
        ruling("2023-07-28", "Teyo, Geometric Tactician's last ability affects only what players and planeswalkers each player may attack. It doesn't affect what players may be targeted by spells or abilities or other interactions.")
    }
}
