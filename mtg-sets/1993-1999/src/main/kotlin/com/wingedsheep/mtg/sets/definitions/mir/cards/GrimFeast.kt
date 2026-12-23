package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GrimFeast = card("Grim Feast") {
    manaCost = "{1}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, this enchantment deals 1 damage to you.\n" +
        "Whenever a creature is put into an opponent's graveyard from the battlefield, you gain life equal " +
        "to its toughness."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.DealDamage(1, EffectTarget.Controller)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.ownedByOpponent()).dies()
        effect = Effects.GainLife(DynamicAmounts.triggeringToughness())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "265"
        artist = "Mike Kimble"
        flavorText = "\"Hmmm—midnight snack.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a69dc4ac-7354-465e-b859-d8556f3b1498.jpg?1783947053"
        ruling("2004-10-04", "It affects all opposing players in a multiplayer game.")
    }
}
