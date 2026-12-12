package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Soultether Golem
 * {2}
 * Artifact Creature — Golem
 * 3/3
 *
 * Vanishing 1 (This creature enters with a time counter on it. At the beginning of your upkeep, remove a time counter from it. When the last is removed, sacrifice it.)
 * Whenever another creature you control enters, put a time counter on this creature.
 *
 * Vanishing 1 is declared once as the keyword ability; the engine derives the counter, the upkeep
 * countdown and the sacrifice from it.
 */
val SoultetherGolem = card("Soultether Golem") {
    manaCost = "{2}"
    typeLine = "Artifact Creature — Golem"
    power = 3
    toughness = 3
    oracleText = "Vanishing 1 (This creature enters with a time counter on it. At the beginning of your upkeep, remove a time counter from it. When the last is removed, sacrifice it.)\n" +
        "Whenever another creature you control enters, put a time counter on this creature."

    keywordAbility(KeywordAbility.vanishing(1))

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).enters()
        effect = Effects.AddCounters(CounterType.TIME, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "164"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6efa61f0-c7bd-49e2-9d66-bf15ad0e9d03.jpg"
    }
}
