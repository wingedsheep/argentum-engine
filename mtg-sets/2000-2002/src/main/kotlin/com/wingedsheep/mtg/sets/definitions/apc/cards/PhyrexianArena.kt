package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.core.Step


/**
 * Phyrexian Arena
 * {1}{B}{B}
 * Enchantment
 * At the beginning of your upkeep, you draw a card and lose 1 life.
 */
val PhyrexianArena = card("Phyrexian Arena") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you draw a card and lose 1 life."
    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.DrawCards(1) then Effects.LoseLife(1, EffectTarget.Controller)
    }
    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Pete Venters"
        flavorText = "An audience of one with the malice of thousands."
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84e19975-e3e1-453b-b902-a1b1fc1d8504.jpg"
    }
}
