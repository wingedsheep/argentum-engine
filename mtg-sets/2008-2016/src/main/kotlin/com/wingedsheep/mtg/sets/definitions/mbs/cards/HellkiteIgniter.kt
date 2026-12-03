package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hellkite Igniter
 * {5}{R}{R}
 * Creature — Dragon
 * 5/5
 * Flying, haste
 * {1}{R}: This creature gets +X/+0 until end of turn, where X is the number of artifacts you control.
 *
 * X is counted as the ability resolves and locked in for the turn.
 */
val HellkiteIgniter = card("Hellkite Igniter") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying, haste\n" +
        "{1}{R}: This creature gets +X/+0 until end of turn, where X is the number of artifacts you control."

    keywords(Keyword.FLYING, Keyword.HASTE)

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        effect = Effects.ModifyStats(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count(),
            DynamicAmounts.fixed(0),
            EffectTarget.Self
        )
        description = "{1}{R}: This creature gets +X/+0 until end of turn, where X is the number of artifacts you control."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Jason Chan"
        flavorText = "Its flight sets the sky itself on fire."
        imageUri = "https://cards.scryfall.io/normal/front/8/3/83715873-9330-4d29-b106-cf1e6a66d1e9.jpg"
    }
}
