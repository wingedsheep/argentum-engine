package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Condemn
 * {W}
 * Instant
 * Put target attacking creature on the bottom of its owner's library.
 * Its controller gains life equal to its toughness.
 *
 * The life gain is sequenced *before* the library move, the same house pattern as Swords to
 * Plowshares: target references read the live board only, so gaining first reads the creature's
 * projected toughness and controller while it is still on the battlefield — the last-known value
 * the card's ruling asks for. The life gained is identical under either order.
 */
val Condemn = card("Condemn") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Put target attacking creature on the bottom of its owner's library. " +
        "Its controller gains life equal to its toughness."

    spell {
        val creature = target(TargetFilter.AttackingCreature)
        effect = Effects.GainLife(DynamicAmounts.toughnessOf(creature), EffectTarget.TargetController) then
            Effects.PutOnBottomOfLibrary(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "8"
        artist = "Daren Bader"
        flavorText = "\"No doubt the arbiters would put you away, after all the documents are signed. " +
            "But I will have justice *now*!\"\n—Alovnek, Boros guildmage"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58d4f5a0-b2d0-4a60-b1e1-bb2140abfd6d.jpg?1783943447"
        ruling("2024-01-12", "Use the creature's toughness as it last existed on the battlefield to determine how much life its controller gains.")
    }
}
