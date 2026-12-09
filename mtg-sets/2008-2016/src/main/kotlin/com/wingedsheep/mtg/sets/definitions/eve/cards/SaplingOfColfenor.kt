package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Sapling of Colfenor
 * {3}{B/G}{B/G}
 * Legendary Creature — Treefolk Shaman
 * 2/5
 * Indestructible
 * Whenever Sapling of Colfenor attacks, reveal the top card of your library. If it's a creature
 * card, you gain life equal to that card's toughness, lose life equal to its power, then put it
 * into your hand.
 *
 * Nissa's Revelation's reveal-then-creature-check shape. Both amounts are read while the revealed
 * card is still on top of the library, before it moves to hand; a noncreature card stays on top
 * (revealing doesn't move it). Power or toughness of 0 or less gains / loses nothing.
 */
val SaplingOfColfenor = card("Sapling of Colfenor") {
    manaCost = "{3}{B/G}{B/G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Treefolk Shaman"
    power = 2
    toughness = 5
    oracleText = "Indestructible\nWhenever Sapling of Colfenor attacks, reveal the top card of your library. " +
        "If it's a creature card, you gain life equal to that card's toughness, lose life equal to its power, " +
        "then put it into your hand."

    keywords(Keyword.INDESTRUCTIBLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.You))
            reveal(top)
            ifNotEmpty(top, GameObjectFilter.Creature) {
                run(Effects.GainLife(DynamicAmounts.nonNegative(DynamicAmounts.toughnessOf(top.asTarget(0)))))
                run(Effects.LoseLife(DynamicAmounts.nonNegative(DynamicAmounts.powerOf(top.asTarget(0))), EffectTarget.Controller))
                toHand(top)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "John Avon"
        flavorText = "Her plans may yet bear fruit."
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b3c373d-9733-425b-8ff5-2862a96f5188.jpg?1783942665"
    }
}
