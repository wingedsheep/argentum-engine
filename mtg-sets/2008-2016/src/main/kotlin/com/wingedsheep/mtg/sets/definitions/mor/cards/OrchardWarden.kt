package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Orchard Warden — Morningtide #131
 * {4}{G}{G} · Creature — Treefolk Shaman · 4/6
 *
 * Whenever another Treefolk creature you control enters, you may gain life equal to that
 * creature's toughness.
 *
 * The toughness is read as the ability resolves off the triggering creature; if it has left the
 * battlefield by then, [DynamicAmounts.triggeringToughness] falls back to its last-known
 * characteristics (2008-04-01 ruling), the same reading as Jaws of Defeat. The "you may" is a
 * costless resolution-time yes/no, so `optional = true`.
 */
val OrchardWarden = card("Orchard Warden") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk Shaman"
    power = 4
    toughness = 6
    oracleText = "Whenever another Treefolk creature you control enters, you may gain life equal to " +
        "that creature's toughness."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl().withSubtype("Treefolk")).enters()
        optional = true
        effect = Effects.GainLife(DynamicAmounts.triggeringToughness())
        description = "Whenever another Treefolk creature you control enters, you may gain life equal to " +
            "that creature's toughness."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "131"
        artist = "Rebecca Guay"
        flavorText = "\"After the Rising, a treefolk's mind is as limber and green as its limbs, and is at " +
            "its most receptive to our teachings.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a4e2c5c-26ad-4b13-934b-e545038b6729.jpg?1783942778"
        ruling(
            "2008-04-01",
            "The creature's toughness is checked as this ability resolves. If the creature has left the " +
                "battlefield, use its last known information."
        )
    }
}
