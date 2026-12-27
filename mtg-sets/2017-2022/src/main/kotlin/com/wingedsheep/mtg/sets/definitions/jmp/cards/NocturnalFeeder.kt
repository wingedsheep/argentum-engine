package com.wingedsheep.mtg.sets.definitions.jmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NocturnalFeeder = card("Nocturnal Feeder") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Rogue"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "When this creature dies, each opponent loses 2 life and you gain 2 life."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "16"
        artist = "Cristi Balanescu"
        flavorText = "A living pulse is an irresistible temptation."
        imageUri = "https://cards.scryfall.io/normal/front/4/8/487aced8-e018-4c93-8e13-bb68b43096a4.jpg?1783930505"
        ruling("2020-06-23", "In a Two-Headed Giant game, Nocturnal Feeder’s ability causes the opposing team to lose 4 life and you to gain 2 life.")
        ruling("2020-06-23", "If your life total is brought to 0 or less at the same time that Nocturnal Feeder is dealt lethal damage, you lose the game before its ability goes on the stack.")
    }
}
