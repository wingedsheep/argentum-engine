package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Color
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

val NameStickerGoblin = card("\"Name Sticker\" Goblin") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Guest"
    power = 2
    toughness = 2
    oracleText = "When this creature enters from anywhere other than a graveyard or exile, if it's on the battlefield and you control 9 or fewer creatures named \"Name Sticker\" Goblin, roll a 20-sided die.\n" +
        "1-6 | Add {R}{R}{R}{R}.\n" +
        "7-14 | Add {R}{R}{R}{R}{R}.\n" +
        "15-20 | Add {R}{R}{R}{R}{R}{R}."

    triggeredAbility {
        trigger = Triggers.self.enters(excludeFrom = setOf(Zone.GRAVEYARD, Zone.EXILE))
        interveningIf = Conditions.All(
            Conditions.SourceInZone(Zone.BATTLEFIELD),
            Conditions.CompareAmounts(
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.named("\"Name Sticker\" Goblin")).count(),
                ComparisonOperator.LTE, 9
            )
        )
        effect = Effects.Pipeline {
            val result = rollDiceResult(sides = 20)
            fun between(low: Int, high: Int) = Conditions.All(
                Conditions.CompareAmounts(result.amount, ComparisonOperator.GTE, low),
                Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, high)
            )
            ifThen(between(1, 6)) { run(Effects.AddMana(Color.RED, 4)) }
            ifThen(between(7, 14)) { run(Effects.AddMana(Color.RED, 5)) }
            ifThen(between(15, 20)) { run(Effects.AddMana(Color.RED, 6)) }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "107m"
        artist = "Chuck Lukacs"
        flavorText = "The Astrotorium has never been a place for self-restraint."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd1442b4-da59-4042-835f-143c8dcaa73b.jpg?1783920572"
    }
}
