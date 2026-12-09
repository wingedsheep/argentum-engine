package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Tilling Treefolk
 * {2}{G}
 * Creature — Treefolk Druid
 * 1/3
 * When this creature enters, you may return up to two target land cards from your graveyard to
 * your hand.
 *
 * Baloth Null's "up to two target cards from your graveyard" ETB over land cards, with the
 * "you may" of Hoverguard Sweepers.
 */
val TillingTreefolk = card("Tilling Treefolk") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk Druid"
    power = 1
    toughness = 3
    oracleText = "When this creature enters, you may return up to two target land cards from your graveyard to your hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        targets(TargetFilter(GameObjectFilter.Land.ownedByYou(), zone = Zone.GRAVEYARD), count = 2, optional = true)
        effect = Effects.ForEachTarget(
            Effects.Move(EffectTarget.ContextTarget(0), Zone.HAND),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "rk post"
        flavorText = "He digs his roots into barren ground, searching for old seeds that never had the chance to sprout."
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e4a10d0-214d-4e7b-9683-c84034f8f6b7.jpg?1783942678"
    }
}
