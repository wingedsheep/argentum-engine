package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Oust
 * {W}
 * Sorcery
 * Put target creature into its owner's library second from the top. Its controller gains 3 life.
 *
 * The life gain is sequenced *before* the library move, the same house pattern as Condemn and
 * Swords to Plowshares: `TargetController` reads the live board, so gaining first pays the
 * creature's controller (not its owner) while it is still on the battlefield. The amount is fixed,
 * so the order is otherwise unobservable.
 */
val Oust = card("Oust") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Put target creature into its owner's library second from the top. Its controller gains 3 life."

    spell {
        val creature = target(TargetFilter.Creature)
        // 0-indexed: position 1 = second from the top.
        effect = Effects.GainLife(3, EffectTarget.TargetController) then
            Effects.PutIntoLibraryNthFromTop(creature, 1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Mike Bierek"
        flavorText = "\"'Invincible' is just a word.\"\n—Gideon Jura"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07313dd3-d0dc-40ca-98a3-fa4d39e5bcae.jpg?1783942004"
        ruling("2010-06-15", "If the targeted creature's owner has one or more cards in their library, that creature is put into that library directly under the top card.")
        ruling("2010-06-15", "If the targeted creature's owner has no cards left in their library, that creature is put into that library as the only card there.")
        ruling("2010-06-15", "If the targeted creature is a token, it will cease to exist after it's put into its owner's library.")
        ruling("2010-06-15", "Note that the creature's controller, not its owner, is the one who gains life.")
        ruling("2010-06-15", "If the targeted creature is an illegal target by the time Oust resolves, the spell doesn't resolve. No one gains life.")
    }
}
