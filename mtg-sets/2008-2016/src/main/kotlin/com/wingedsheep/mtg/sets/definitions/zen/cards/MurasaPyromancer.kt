package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Murasa Pyromancer
 * {4}{R}{R}
 * Creature — Human Shaman Ally
 * 3/2
 * Whenever this creature or another Ally you control enters, you may have this creature deal damage to target creature equal to the number of Allies you control.
 *
 * Rally trigger shaped like Hagra Diabolist's: an ANY-bound enters trigger over Allies you
 * control, `optional = true` for the printed "you may". The damage source defaults to the
 * ability's source — this creature. The Ally count is taken on resolution.
 */
val MurasaPyromancer = card("Murasa Pyromancer") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Shaman Ally"
    power = 3
    toughness = 2
    oracleText = "Whenever this creature or another Ally you control enters, you may have this creature deal damage to target creature equal to the number of Allies you control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        optional = true
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Ally")).count(),
            creature,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "139"
        artist = "Kekai Kotaki"
        flavorText = "\"Fire is my accomplice. For enough coin, it can be yours as well.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60daf59f-ffba-403b-8028-787ff33f2d6c.jpg"
    }
}
