package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Escaped Null
 * {3}{B}
 * Creature — Zombie Berserker
 * 1/2
 * Lifelink
 * Whenever this creature blocks or becomes blocked, it gets +5/+0 until end of turn.
 *
 * The partner-less "blocks or becomes blocked" wording is a single trigger per combat however many
 * creatures it ends up paired with — `Triggers.self.blocksOrBecomesBlocked()` (Spitting Slug).
 */
val EscapedNull = card("Escaped Null") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Berserker"
    power = 1
    toughness = 2
    oracleText = "Lifelink\nWhenever this creature blocks or becomes blocked, it gets +5/+0 until end of turn."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked()
        effect = Effects.ModifyStats(5, 0, EffectTarget.Self)
        description = "Whenever this creature blocks or becomes blocked, it gets +5/+0 until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "109"
        artist = "Ryan Pancoast"
        flavorText = "Left masterless by Kozilek, it wandered the wilds, raving in its ceaseless hunger."
        imageUri = "https://cards.scryfall.io/normal/front/7/3/7364dbe9-ee9a-4dcc-b058-4e669c75f060.jpg?1783941986"
    }
}
