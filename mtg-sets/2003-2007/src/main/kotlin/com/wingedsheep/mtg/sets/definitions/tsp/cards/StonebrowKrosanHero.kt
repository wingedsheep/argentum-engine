package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Stonebrow, Krosan Hero — Time Spiral #247
 * {3}{R}{G} · Legendary Creature — Centaur Warrior · 4/4 · Rare
 *
 * Trample
 * Whenever a creature you control with trample attacks, it gets +2/+2 until end of turn.
 */
val StonebrowKrosanHero = card("Stonebrow, Krosan Hero") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Centaur Warrior"
    power = 4
    toughness = 4
    oracleText = "Trample\n" +
        "Whenever a creature you control with trample attacks, it gets +2/+2 until end of turn."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withKeyword(Keyword.TRAMPLE)).attacks()
        effect = Effects.ModifyStats(2, 2, EffectTarget.TriggeringEntity)
        description = "Whenever a creature you control with trample attacks, it gets +2/+2 until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "247"
        artist = "Ron Spears"
        flavorText = "Moments after a fickle rift dropped Stonebrow in the waste of his beloved Krosa, he took up his axe in rage-blind vengeance."
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95c62102-0562-4b09-a05d-986aa4212f44.jpg?1783943201"
    }
}
