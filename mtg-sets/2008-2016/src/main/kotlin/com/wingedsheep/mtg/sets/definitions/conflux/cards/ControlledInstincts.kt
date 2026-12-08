package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Controlled Instincts
 * {U}
 * Enchantment — Aura
 * Enchant red or green creature
 * Enchanted creature doesn't untap during its controller's untap step.
 *
 * The enchant restriction is the colour-filtered `auraTarget`; the state-based check re-reads it
 * against the projected host, so the Aura falls off a creature that stops being red or green.
 */
val ControlledInstincts = card("Controlled Instincts") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant red or green creature\n" +
        "Enchanted creature doesn't untap during its controller's untap step."

    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Creature.withAnyColor(Color.RED, Color.GREEN)))

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "Ralph Horsley"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b04e58e8-cb01-49b0-89b7-26536eb44e97.jpg?1783942489"
        ruling("2009-02-01", "Controlled Instincts may target and may enchant an untapped creature.")
        ruling("2009-02-01", "Controlled Instincts can enchant only a creature that's red or green. If at any time the enchanted creature is neither red nor green, Controlled Instincts is put into its owner's graveyard as a state-based action.")
    }
}
