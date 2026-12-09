package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Talara's Battalion
 * {1}{G}
 * Creature — Elf Warrior
 * 4/3
 * Cast this spell only if you've cast another green spell this turn.
 * Trample
 *
 * The restriction is checked while the cast is being validated, before this spell is recorded
 * in the turn's cast history (as Hewed Stone Retainers relies on), so "at least one green spell
 * cast this turn" is exactly "another green spell". It only gates casting — other effects can
 * still put it onto the battlefield.
 */
val TalarasBattalion = card("Talara's Battalion") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Warrior"
    power = 4
    toughness = 3
    oracleText = "Cast this spell only if you've cast another green spell this turn.\nTrample"

    keywords(Keyword.TRAMPLE)

    spell {
        castOnlyIf(
            Conditions.YouCastSpellsThisTurn(
                atLeast = 1,
                filter = GameObjectFilter.Any.withColor(Color.GREEN),
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Todd Lockwood"
        flavorText = "The safewright Talara protects a delicate woodland waterfall. She has vowed to send wave after wave of warriors to slay any who would dare disturb its beauty."
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0d00ea9-1111-47c3-9722-4c68ce3e4d56.jpg?1783942678"
    }
}
