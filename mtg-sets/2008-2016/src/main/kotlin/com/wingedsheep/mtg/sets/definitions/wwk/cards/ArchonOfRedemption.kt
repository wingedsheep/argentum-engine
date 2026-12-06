package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Archon of Redemption
 * {3}{W}{W}
 * Creature — Archon
 * 3/4
 * Flying
 * Whenever this creature or another creature you control with flying enters, you may gain life
 * equal to that creature's power.
 *
 * The entering creature is the triggering entity; its power is read on resolution through
 * `EntityProperty(TriggeringEntity, Power)`, which falls back to last-known information if it has
 * already left the battlefield (2010-03-01 ruling).
 */
val ArchonOfRedemption = card("Archon of Redemption") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Archon"
    oracleText = "Flying\nWhenever this creature or another creature you control with flying enters, " +
        "you may gain life equal to that creature's power."
    power = 3
    toughness = 4

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withKeyword(Keyword.FLYING)).enters()
        optional = true
        effect = Effects.GainLife(DynamicAmounts.powerOf(EffectTarget.TriggeringEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Steven Belledin"
        flavorText = "Until Emeria is freed, he raises his sword in her name."
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f7dfcf6-c41b-48d6-a3b4-4b4a7bed82eb.jpg?1783942070"
        ruling(
            "2010-03-01",
            "The creature's power is determined as the triggered ability resolves, so it will take into account " +
                "any effects that modify it. If the creature has left the battlefield by the time the triggered " +
                "ability resolves, its last existence on the battlefield is checked to determine its power.",
        )
    }
}
