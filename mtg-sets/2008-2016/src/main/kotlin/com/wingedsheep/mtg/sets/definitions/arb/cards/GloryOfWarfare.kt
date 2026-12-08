package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Glory of Warfare — Alara Reborn #98 (canonical printing)
 * {2}{R}{W} · Enchantment
 *
 * During your turn, creatures you control get +2/+0.
 * During turns other than yours, creatures you control get +0/+2.
 *
 * Two turn-gated group anthems: [ModifyStats] over creatures you control, one under
 * `Conditions.IsYourTurn` and the other under `Conditions.IsNotYourTurn` (Inspiring Paladin's
 * conditional group static, Warden of the Wall's not-your-turn gate).
 */
val GloryOfWarfare = card("Glory of Warfare") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "RW"
    typeLine = "Enchantment"
    oracleText = "During your turn, creatures you control get +2/+0.\n" +
        "During turns other than yours, creatures you control get +0/+2."

    staticAbility {
        condition = Conditions.IsYourTurn
        ability = ModifyStats(2, 0, GroupFilter(GameObjectFilter.Creature.youControl()))
    }

    staticAbility {
        condition = Conditions.IsNotYourTurn
        ability = ModifyStats(0, 2, GroupFilter(GameObjectFilter.Creature.youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "98"
        artist = "Paolo Parente"
        flavorText = "\"Their hopes dashed on our shields! Their victory slashed by our swords!\""
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6117bf5-4084-45bd-82aa-81cf6d9b7eb4.jpg"
    }
}
