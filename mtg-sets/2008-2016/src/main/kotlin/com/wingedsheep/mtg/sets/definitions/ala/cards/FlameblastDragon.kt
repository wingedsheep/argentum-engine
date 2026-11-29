package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Flameblast Dragon
 * {4}{R}{R}
 * Creature — Dragon
 * 5 / 5
 *
 * Flying
 * Whenever this creature attacks, you may pay {X}{R}. If you do, it deals X damage to any target.
 *
 * "You may pay {X}{R}" is [Effects.MayPayX] with the fixed {R} as `additionalManaCost`, so X is
 * chosen and paid on resolution and bound as `DynamicAmount.XValue` for the damage.
 */
val FlameblastDragon = card("Flameblast Dragon") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    oracleText = "Flying\nWhenever this creature attacks, you may pay {X}{R}. If you do, it deals X damage to any target."
    power = 5
    toughness = 5

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(Targets.Any)
        effect = Effects.MayPayX(
            then = Effects.DealDamage(DynamicAmounts.xValue(), t),
            additionalManaCost = ManaCost.parse("{R}")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Jaime Jones"
        flavorText = "Dragon lords of Jund rule by edicts of flame."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/5544b26b-0bc4-4c1b-9616-613e9bf08557.jpg"
    }
}
