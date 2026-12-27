package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val DimirStrandcatcher = card("Dimir Strandcatcher") {
    manaCost = "{2}{U/B}{U/B}"
    colorIdentity = "BU"
    typeLine = "Creature — Faerie Rogue"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever you attack, surveil X, where X is the number of opponents being attacked.\n" +
        "At the beginning of each end step, if three or more cards were put into your graveyard from anywhere other than the battlefield this turn, draw a card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.Surveil(DynamicAmounts.countPlayersWith(
            Player.EachOpponent, Conditions.TriggeringAttackersAttackedPlayer(Player.You)
        ))
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.cardsPutIntoGraveyardNotFromBattlefieldThisTurn(), ComparisonOperator.GTE, 3
        )
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Iris Compiet"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e911913a-c4a8-4051-9a43-90cf7ad03b91.jpg?1783912575"
        ruling("2024-02-02", "The value of X is determined only once, as Dimir Strandcatcher's second ability resolves. If a player leaves the game after the ability triggers but before it resolves, they won't be counted when the ability resolves.")
    }
}
