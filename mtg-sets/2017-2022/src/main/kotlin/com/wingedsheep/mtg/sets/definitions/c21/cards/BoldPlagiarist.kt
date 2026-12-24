package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BoldPlagiarist = card("Bold Plagiarist") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Rogue"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "Whenever an opponent puts one or more counters on a creature they control, they put the same " +
        "number and kind of counters on this creature."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls()).getsCounters(
            by = Player.ControllerOfTriggeringEntity,
        )
        effect = Effects.ForEachPlayer(Player.TriggeringPlayer, Effects.RepeatCounterPlacement(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Miguel Mercado"
        flavorText = "\"I know a good idea when I see one.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0e0f5f6-8b63-4c63-bd1d-445613bc106b.jpg?1783927598"
        ruling("2021-04-16", "Your opponent places the counters on both permanents. Therefore, if they also control a Bold Plagiarist, its ability will not trigger.")
    }
}
