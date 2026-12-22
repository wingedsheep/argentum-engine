package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Delirium = card("Delirium") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Instant"
    oracleText = "Cast this spell only during an opponent's turn.\n" +
        "Tap target creature that player controls. That creature deals damage equal to its power to the " +
        "player. Prevent all combat damage that would be dealt to and dealt by the creature this turn."

    spell {
        castOnlyIf(Conditions.IsOpponentsTurn)
        val creature = target(TargetFilter(GameObjectFilter.Creature.controlledByActivePlayer()))
        effect = Effects.Tap(creature) then Effects.DealDamage(
            DynamicAmounts.powerOf(creature), EffectTarget.PlayerRef(Player.ActivePlayer), damageSource = creature
        ) then Effects.PreventCombatDamageToAndBy(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "260"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c52981ea-1173-4f4b-a929-705a11c6e381.jpg?1783947054"
        ruling("2004-10-04", "Tapping the creature is part of the effect and not the cost, therefore you can cast this targeting a tapped creature.")
    }
}
