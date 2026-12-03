package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanAttackDespiteDefender
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Spire Serpent
 * {4}{U}
 * Creature — Serpent
 * 3/5
 * Defender
 * Metalcraft — As long as you control three or more artifacts, this creature gets +2/+2 and can
 * attack as though it didn't have defender.
 */
val SpireSerpent = card("Spire Serpent") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Serpent"
    power = 3
    toughness = 5
    oracleText = "Defender\n" +
        "Metalcraft — As long as you control three or more artifacts, this creature gets +2/+2 and " +
        "can attack as though it didn't have defender."

    keywords(Keyword.DEFENDER)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(powerBonus = 2, toughnessBonus = 2, filter = GroupFilter.source()),
            condition = Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact),
        )
    }

    staticAbility {
        ability = CanAttackDespiteDefender(
            condition = Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "32"
        artist = "Johann Bodin"
        flavorText = "A mirror to draw its eye, a rod to rouse its rage, and a sword to break its bonds."
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a14e2a4-484b-46e4-a5a1-c66cb13be178.jpg"
    }
}
