package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DavrosDalekCreator = card("Davros, Dalek Creator") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Artifact Creature — Alien Scientist"
    power = 3
    toughness = 4
    oracleText = "Menace\n" +
        "At the beginning of your end step, create a 3/3 black Dalek artifact creature token with menace " +
        "if an opponent lost 3 or more life this turn. Then each opponent who lost 3 or more life this " +
        "turn faces a villainous choice — You draw a card, or that player discards a card."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.If(Conditions.CompareAmounts(DynamicAmounts.greatestAmongPlayers(DynamicAmounts.lifeLostThisTurn(Player.You), Player.EachOpponent), ComparisonOperator.GTE, 3), Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Dalek"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.MENACE),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/8/f/8fde90b3-cd39-4ac5-b326-9ecc3d7d0d04.jpg?1783914705"
        )) then
            Effects.ForEachPlayer(Player.EachOpponent, Effects.If(Conditions.CompareAmounts(DynamicAmounts.lifeLostThisTurn(Player.You), ComparisonOperator.GTE, 3), Effects.VillainousChoice(listOf(
            EffectChoice("Davros’s controller draws a card", Effects.DrawCards(1, EffectTarget.PlayerRef(Player.ControllerOfSource))),
            EffectChoice("Discard a card", Effects.Discard(1))
        ), player = EffectTarget.Controller)))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Simon Dominic"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59c5bd2b-cf68-4e5e-819d-53917a6c5275.jpg?1783914687"
        ruling("2023-10-13", "If a spell or ability requires multiple players to face a villainous choice, the result is a little different from other effects in Magic. In that case, the first player in turn order makes their choice and the action for that choice is performed before the next player makes their choice. Then each of the remaining players repeat this process in turn order.")
        ruling("2023-10-13", "A player facing a villainous choice can always choose either option, even if one or both of the options are impossible. For example, if one of the options is to sacrifice a creature, a player who controls no creatures can still choose that option.")
        ruling("2023-10-13", "When a player faces a villainous choice, they first choose one of the two options, then all actions in the chosen option are performed.")
    }
}
