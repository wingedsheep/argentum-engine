package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GrantCantLoseGame
import com.wingedsheep.sdk.scripting.GrantCantWinGame
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EverybodyLives = card("Everybody Lives!") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "All creatures gain hexproof and indestructible until end of turn. Players gain hexproof until end " +
        "of turn. Players can't lose life this turn and players can't lose the game or win the game this " +
        "turn."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures,
            Effects.GrantKeyword(Keyword.HEXPROOF, EffectTarget.IterationEntity) then
                Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.IterationEntity)
        ) then Effects.ForEachPlayer(
            Player.Each,
            Effects.GrantHexproof() then
                Effects.LockLifeLoss(EffectTarget.Controller, Duration.EndOfTurn) then
                Effects.GrantStaticAbility(GrantCantLoseGame(), EffectTarget.Controller) then
                Effects.GrantStaticAbility(GrantCantWinGame(Player.You), EffectTarget.Controller)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Alice Xia Zhang"
        flavorText = "\"Everybody lives, Rose. Just this once, everybody lives!\"\n—The Ninth Doctor"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9dab0052-7f0c-4b56-847f-20552666a271.jpg?1783914680"
        ruling("2023-10-13", "Players can always concede from the game, even if they can't otherwise lose the game.")
    }
}
