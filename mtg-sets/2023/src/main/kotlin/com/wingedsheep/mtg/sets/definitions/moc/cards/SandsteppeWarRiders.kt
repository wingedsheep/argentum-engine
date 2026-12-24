package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val SandsteppeWarRiders = card("Sandsteppe War Riders") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Warrior"
    power = 4
    toughness = 4
    oracleText = "Trample\n" +
        "At the beginning of combat on your turn, bolster X, where X is the number of differently named " +
        "artifact tokens you control. (Choose a creature with the least toughness among creatures you " +
        "control and put X +1/+1 counters on it.)"

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Patterns.Mechanic.bolster(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact.token()).distinctNames())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Kekai Kotaki"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/eed8f00b-0d77-48d4-a7b8-979a8ebc2210.jpg?1783917276"
        ruling("2023-04-14", "A token’s name is its subtypes plus the word “Token” unless it’s copying another object or it was given a specific name by the effect that created it. For example, Myr tokens are named “Myr Token,” and they have a different name than Phyrexian Myr tokens, which are named “Phyrexian Myr Token.”")
        ruling("2023-04-14", "To determine the number of differently named artifact tokens you control, count each artifact token you control once, but only if its English name isn’t exactly the same as another artifact token you’ve already counted this way.")
    }
}
