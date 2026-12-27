package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SokenzanRenegade = card("Sokenzan Renegade") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre Samurai Mercenary"
    power = 3
    toughness = 3
    oracleText = "Bushido 1 (Whenever this creature blocks or becomes blocked, it gets +1/+1 until end of turn.)\n" +
        "At the beginning of your upkeep, if a player has more cards in hand than each other player, the player who has the most cards in hand gains control of this creature."

    keywordAbility(KeywordAbility.bushido(1))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val hasMost = Conditions.PlayerHasMost(Player.You, DynamicAmounts.cardsInYourHand(), includeTies = false)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.countPlayersWith(Player.Each, hasMost), ComparisonOperator.EQ, 1
        )
        effect = Effects.ForEachPlayer(
            Player.Each, Effects.If(hasMost, Effects.GainControl(EffectTarget.Self))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "114"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1e9b3164-3de2-4b25-88d0-2dffee32148a.jpg?1783944143"
        ruling("2005-06-01", "If multiple players are tied for the most cards in hand, either when Sokenzan Renegade’s ability triggers or as it resolves, the ability does nothing.")
    }
}
