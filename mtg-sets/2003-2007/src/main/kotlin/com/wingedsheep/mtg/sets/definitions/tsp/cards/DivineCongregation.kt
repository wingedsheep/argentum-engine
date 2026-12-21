package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Divine Congregation
 * {3}{W}
 * Sorcery
 * You gain 2 life for each creature target player controls.
 * Suspend 5—{1}{W}
 *
 * The creature count is read on resolution from the targeted player's battlefield; the target
 * is chosen when the spell is cast (from hand, or off suspend once the last counter comes off).
 */
val DivineCongregation = card("Divine Congregation") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "You gain 2 life for each creature target player controls.\n" +
        "Suspend 5—{1}{W} (Rather than cast this card from your hand, you may pay {1}{W} and exile it with five time counters on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost.)"

    spell {
        val player = target(Targets.Player)
        effect = Effects.GainLife(
            DynamicAmounts.battlefield(player.asPlayer, GameObjectFilter.Creature).count() * 2
        )
    }

    keywordAbility(KeywordAbility.suspend("{1}{W}", 5))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "13"
        artist = "Jeremy Jarvis"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f781071-e9bc-49ee-ac94-23490134b909.jpg?1783943256"
        ruling(
            "2024-02-02",
            "If the spell requires any targets, those targets are chosen when the spell is finally cast, not when it's exiled."
        )
    }
}
