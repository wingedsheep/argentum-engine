package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GrismoldTheDreadsower = card("Grismold, the Dreadsower") {
    manaCost = "{1}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Troll Shaman"
    power = 3
    toughness = 3
    oracleText = "Trample\n" +
        "At the beginning of your end step, each player creates a 1/1 green Plant creature token.\n" +
        "Whenever a creature token dies, put a +1/+1 counter on Grismold."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.ForEachPlayer(Player.Each, Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Plant"),
            imageUri = "https://cards.scryfall.io/normal/front/d/4/d4b6b06c-6ce7-405c-acc1-a2626fcde8ad.jpg?1783932828",
        ))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.token()).dies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Filip Burburan"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8df64c80-9e98-4429-b869-7ac824fe9580.jpg?1783932797"
        ruling("2019-08-23", "If Grismold is dealt lethal damage at the same time as a creature token, Grismold won't receive a counter from its ability in time to save it.")
        ruling("2019-08-23", "In a multiplayer game, if a creature token dies at the same time its controller loses the game, Grismold's last ability triggers.")
        ruling("2019-08-23", "Each Plant token is owned by the player who created it. You don't own them all.")
    }
}
