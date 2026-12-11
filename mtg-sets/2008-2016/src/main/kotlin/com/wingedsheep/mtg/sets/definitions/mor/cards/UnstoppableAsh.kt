package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.champion
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Unstoppable Ash
 * {3}{G}
 * Creature — Treefolk Warrior
 * 5/5
 *
 * Trample
 * Champion a Treefolk or Warrior
 * Whenever a creature you control becomes blocked, it gets +0/+5 until end of turn.
 */
val UnstoppableAsh = card("Unstoppable Ash") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk Warrior"
    power = 5
    toughness = 5
    oracleText = "Trample\nChampion a Treefolk or Warrior (When this enters, sacrifice it unless you exile " +
        "another Treefolk or Warrior you control. When this leaves the battlefield, that card returns to " +
        "the battlefield.)\nWhenever a creature you control becomes blocked, it gets +0/+5 until end of turn."

    keywords(Keyword.TRAMPLE)

    champion(
        quality = GameObjectFilter.Permanent.withAnySubtype("Treefolk", "Warrior"),
        qualityDescription = "a Treefolk or Warrior"
    )

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).becomesBlocked()
        effect = Effects.ModifyStats(0, 5, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9de6380-6203-41ae-b134-8633eb5df076.jpg?1783942777"
    }
}
