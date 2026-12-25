package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Feast of Flesh
 * {B}
 * Sorcery
 * Feast of Flesh deals X damage to target creature and you gain X life, where X is 1 plus the number
 * of cards named Feast of Flesh in all graveyards.
 */
val FeastOfFlesh = card("Feast of Flesh") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Feast of Flesh deals X damage to target creature and you gain X life, where X is 1 plus the " +
        "number of cards named Feast of Flesh in all graveyards."

    spell {
        val creature = target(TargetFilter.Creature)
        val x = 1 + DynamicAmounts.count(
            Player.Each, Zone.GRAVEYARD, GameObjectFilter.Any.named("Feast of Flesh")
        )
        effect = Effects.DealDamage(x, creature) then Effects.GainLife(x)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "56"
        artist = "Volkan Baǵa"
        flavorText = "\"Starving an army that feeds on its enemies is a sound strategy.\"\n—Garza Zol, plague queen"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d344791-5d5c-40c5-99c7-931954ea39d1.jpg?1783943351"
    }
}
