package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val VoiceOfMany = card("Voice of Many") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, draw a card for each opponent who controls fewer creatures than you."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(DynamicAmounts.countPlayersWith(
            Player.EachOpponent,
            Conditions.CompareAmounts(
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count(),
                ComparisonOperator.LT,
                DynamicAmounts.battlefield(Player.ControllerOfSource, GameObjectFilter.Creature).count(),
            ),
        ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "36"
        artist = "Greg Staples"
        flavorText = "His words echo every roar, screech, and howl of the wilds."
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f82328e9-fb4b-4dc9-afd6-fa210e4330bf.jpg?1783932801"
        ruling("2019-08-23", "You compare how many creatures opponents control only as Voice of Many’s triggered ability resolves. If it’s still on the battlefield, it’ll count among the creatures you control.")
        ruling("2019-08-23", "Opponents who have left the game aren’t counted.")
    }
}
