package com.wingedsheep.mtg.sets.definitions.unf.cards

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

val StrengthTestingHammer = card("Strength-Testing Hammer") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Whenever equipped creature attacks, roll a six-sided die. That creature gets +X/+0 until end of turn, where X is the result. Then if it has the greatest power or is tied for greatest power among creatures on the battlefield, draw a card.\n" +
        "Equip {3}"

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        effect = Effects.Pipeline {
            val attacker = EffectTarget.TriggeringEntity
            val result = rollDiceResult()
            run(Effects.ModifyStats(result.amount, DynamicAmounts.fixed(0), attacker))
            ifThen(Conditions.All(
                Conditions.EntityMatches(attacker, GameObjectFilter.Creature.onBattlefield()),
                Conditions.CompareAmounts(
                    DynamicAmounts.powerOf(attacker),
                    ComparisonOperator.GTE,
                    DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature).maxPower()
                )
            )) { run(Effects.DrawCards(1)) }
        }
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "193"
        artist = "Gaboleps"
        flavorText = "\"I don't know you, but that hammer rings a bell.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b654514f-b1a0-4d96-8d05-55e2cf386518.jpg?1783920530"
    }
}
