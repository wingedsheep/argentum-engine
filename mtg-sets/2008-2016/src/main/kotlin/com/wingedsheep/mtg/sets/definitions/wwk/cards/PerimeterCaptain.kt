package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Perimeter Captain
 * {W}
 * Creature — Human Soldier
 * 0/4
 * Defender
 * Whenever a creature you control with defender blocks, you may gain 2 life.
 *
 * The trigger is `Triggers.a(Creature you control with defender).blocks()` — one trigger per
 * declared blocker matching the filter (Perimeter Captain itself included), as Doran, Besieged by
 * Time's "whenever a creature you control blocks" spells it.
 */
val PerimeterCaptain = card("Perimeter Captain") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    oracleText = "Defender\nWhenever a creature you control with defender blocks, you may gain 2 life."
    power = 0
    toughness = 4

    keywords(Keyword.DEFENDER)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withKeyword(Keyword.DEFENDER)).blocks()
        optional = true
        effect = Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Steven Belledin"
        flavorText = "\"We stand between the jaws of chaos and the mantle of order.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e532309-5cf9-4d12-b673-f9baad30b800.jpg?1783942065"
    }
}
