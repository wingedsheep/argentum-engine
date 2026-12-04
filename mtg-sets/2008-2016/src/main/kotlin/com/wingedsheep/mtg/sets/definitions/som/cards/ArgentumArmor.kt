package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Argentum Armor — Scars of Mirrodin #137
 * {6} · Artifact — Equipment
 *
 * Equipped creature gets +6/+6.
 * Whenever equipped creature attacks, destroy target permanent.
 * Equip {6}
 *
 * The attack trigger is the Equipment's own ability (`Triggers.attached.attacks()`), so its
 * controller chooses the target — any permanent, including one they control.
 */
val ArgentumArmor = card("Argentum Armor") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +6/+6.\n" +
        "Whenever equipped creature attacks, destroy target permanent.\n" +
        "Equip {6}"

    staticAbility {
        ability = ModifyStats(6, 6, GroupFilter.attachedCreature())
    }

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        val t = target(TargetFilter.Permanent)
        effect = Effects.Destroy(t)
        description = "Whenever equipped creature attacks, destroy target permanent."
    }

    equipAbility("{6}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Matt Cavotta"
        flavorText = "Mirrodin's creator still lives, still shapes metal, and still commands world-shaking power."
        imageUri = "https://cards.scryfall.io/normal/front/1/2/1283c05a-905b-421a-9096-e86b9c807aaf.jpg?1783941714"
    }
}
