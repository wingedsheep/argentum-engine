package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Detainment Spell
 * {W}
 * Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature's activated abilities can't be activated.
 * {1}{W}: Attach this Aura to target creature.
 *
 * Arrest's activation lock without the combat half: [PreventActivatedAbilities] scoped to this
 * Aura's host via `attachedToBySource()`, so the lock follows the Aura when it moves. Mana
 * abilities are locked too (per the 2006 ruling), so `abilities` stays `ALL`; turning a face-down
 * creature face up is a special action, not an activated ability, and stays legal.
 *
 * Moving the Aura is Stasis Cell's shape: `Effects.AttachEquipment` is attachment-generic and
 * detaches from the previous host first.
 */
val DetainmentSpell = card("Detainment Spell") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature's activated abilities can't be activated.\n" +
        "{1}{W}: Attach this Aura to target creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = PreventActivatedAbilities(
            filter = GameObjectFilter.Permanent.attachedToBySource(),
        )
    }

    activatedAbility {
        val creature = target(TargetFilter.Creature)
        cost = Costs.Mana("{1}{W}")
        effect = Effects.AttachEquipment(creature)
        description = "{1}{W}: Attach this Aura to target creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "12"
        artist = "Darrell Riche"
        flavorText = "Bind the mind rather than the wrist, and you stop the intent to harm before it starts."
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c467446b-0168-4c7d-9ab6-57ad8b664877.jpg?1783943257"
        ruling("2006-09-25", "Detainment Spell prevents mana abilities of the enchanted creature from being activated.")
        ruling(
            "2006-09-25",
            "Morph isn't an activated ability, so Detainment Spell doesn't prevent face-down creatures " +
                "from being able to turn face up."
        )
        ruling(
            "2006-09-25",
            "Responding to a creature's activated ability being activated by moving Detainment Spell onto " +
                "that creature won't affect the ability that was just activated."
        )
    }
}
