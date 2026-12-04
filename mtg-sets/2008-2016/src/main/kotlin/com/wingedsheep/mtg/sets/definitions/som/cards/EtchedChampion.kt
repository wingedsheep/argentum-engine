package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Etched Champion — Scars of Mirrodin #154
 * {3} · Artifact Creature — Soldier · 2 / 2
 *
 * Metalcraft — This creature has protection from each color as long as you control three or more
 * artifacts.
 *
 * "Protection from each color" is five [GrantProtection] statics over [GroupFilter.source], one per
 * color — the Favor of the Mighty shape — each gated by the same metalcraft
 * [ConditionalStaticAbility] Chrome Steed uses. The gate is recomputed at projection, so the
 * protection appears and disappears with the third artifact; the Champion counts itself.
 */
val EtchedChampion = card("Etched Champion") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Soldier"
    power = 2
    toughness = 2
    oracleText = "Metalcraft — This creature has protection from each color as long as you control " +
        "three or more artifacts."

    Color.entries.forEach { color ->
        staticAbility {
            ability = ConditionalStaticAbility(
                ability = GrantProtection(color, GroupFilter.source()),
                condition = Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact),
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "154"
        artist = "Matt Cavotta"
        flavorText = "Its predecessors were etched with the wisdom of ancients; its own etchings bear " +
            "warnings of a future fraught with war."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab2242c2-7379-4fff-a745-d180685da6db.jpg"
    }
}
