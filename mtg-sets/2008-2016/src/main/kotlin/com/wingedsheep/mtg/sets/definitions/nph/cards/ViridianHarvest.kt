package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Viridian Harvest
 * {G}
 * Enchantment — Aura
 * Enchant artifact
 * When enchanted artifact is put into a graveyard, you gain 6 life.
 *
 * "Put into a graveyard" from the battlefield is the same zone-change event as "dies", so
 * [Triggers.attached] `.dies()` covers a noncreature artifact (as on Gremlin Infestation).
 */
val ViridianHarvest = card("Viridian Harvest") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant artifact\n" +
        "When enchanted artifact is put into a graveyard, you gain 6 life."

    auraTarget = TargetObject(filter = TargetFilter.Artifact)

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.GainLife(6)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "125"
        artist = "Johann Bodin"
        flavorText = "\"In the midst of horror beyond imagining, I still see things that lift my heart.\"\n—Ezuri"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/666eb9a5-b105-45c1-be3e-7ac5cc650338.jpg?1783941299"
        ruling(
            "2011-06-01",
            "If the enchanted artifact and Viridian Harvest are put into the graveyard at the same time, you'll still gain 6 life."
        )
    }
}
