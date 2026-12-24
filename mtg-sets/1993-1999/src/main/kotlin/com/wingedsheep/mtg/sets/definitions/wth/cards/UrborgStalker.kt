package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UrborgStalker = card("Urborg Stalker") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 2
    toughness = 4
    oracleText = "At the beginning of each player's upkeep, if that player controls a nonblack, nonland permanent, " +
        "this creature deals 1 damage to that player."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.count(Player.TriggeringPlayer, Zone.BATTLEFIELD, GameObjectFilter.NonlandPermanent.notColor(Color.BLACK)),
            ComparisonOperator.GTE, 1
        )
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
        description = "At the beginning of each player's upkeep, if that player controls a nonblack, nonland permanent, this creature deals 1 damage to that player."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Cliff Nielsen"
        flavorText = "\"May you be a stalker's dream.\"\n—Urborg curse"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d33e3d5-c608-4ba8-8614-0b9d0385af64.jpg?1783946730"
        ruling("2008-04-01", "Urborg Stalker’s ability will trigger at the beginning of your upkeep as well.")
        ruling("2008-04-01", "This ability checks whether the player controls any nonblack, nonland permanents twice: once when it would trigger, and once when it resolves. If all the player’s nonland permanents are black at the time the ability would trigger, it doesn’t trigger at all. If all the player’s nonland permanents are black at the time the ability would resolve, it’s countered.")
    }
}
