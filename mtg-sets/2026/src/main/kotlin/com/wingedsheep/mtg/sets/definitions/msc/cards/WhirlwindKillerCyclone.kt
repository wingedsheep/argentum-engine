package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WhirlwindKillerCyclone = card("Whirlwind, Killer Cyclone") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Mutant Villain"
    power = 2
    toughness = 3
    oracleText = "Haste\n" +
        "Whenever one or more creatures you control that entered this turn attack a player, target " +
        "creature that player controls can't block this turn."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.you.attacksAPlayer(with = GameObjectFilter.Creature.enteredThisTurn())
        val t = target(TargetFilter(GameObjectFilter.Creature.controlledByTriggeringPlayer()))
        effect = Effects.CantBlock(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "709"
        artist = "Ben Harvey"
        flavorText = "\"The wind is unstoppable. Just like me!\""
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00d2ac03-a0ef-4f03-bb99-3514305b6d1f.jpg?1783903042"
    }
}
