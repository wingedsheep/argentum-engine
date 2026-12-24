package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CommanderDeckRule
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GrizzlegomHurloonHero = card("Grizzlegom, Hurloon Hero") {
    manaCost = "{5}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Minotaur Warrior"
    power = 4
    toughness = 4
    oracleText = "Rulebreaker — A deck with this commander can have any land cards.\n" +
        "Whenever Grizzlegom attacks, create a 1/1 white Soldier creature token for each Plains you " +
        "control. Draw a card for each Island you control. Each opponent loses 1 life for each Swamp you " +
        "control. Put a +1/+1 counter on Grizzlegom for each Mountain you control. You gain 1 life for " +
        "each Forest you control."

    commanderDeckRule = CommanderDeckRule(offIdentity = GameObjectFilter.Land)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Plains")).count(),
            creatureTypes = setOf("Soldier"),
            colors = setOf(Color.WHITE),
        ) then
            Effects.DrawCards(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Island")).count()) then
            Effects.LoseLife(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Swamp")).count(), EffectTarget.PlayerRef(Player.EachOpponent)) then
            Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Mountain")).count(), EffectTarget.Self) then
            Effects.GainLife(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Forest")).count())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9aa1869b-4a5a-4f95-8a45-7a671be1c127.jpg?1792741646"
    }
}
