package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Rusted Relic — Scars of Mirrodin #199
 * {4} · Artifact
 *
 * Metalcraft — This artifact is a 5/5 Golem artifact creature as long as you control three or more
 * artifacts.
 *
 * "Metalcraft" is an ability word (CR 207.2c), so only the oracle line records it. The animation is
 * the Warden of the Wall shape gated by [Conditions.YouControlAtLeast] instead of a turn condition:
 * conditional statics on the source that add the creature type and the Golem subtype and set base
 * P/T to 5/5, recomputed at projection so the Relic stops being a creature the moment the third
 * artifact leaves. It stays an artifact throughout and counts itself toward metalcraft.
 */
val RustedRelic = card("Rusted Relic") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Metalcraft — This artifact is a 5/5 Golem artifact creature as long as you control three or more artifacts."

    staticAbility {
        condition = Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact)
        ability = GrantCardType("CREATURE", GroupFilter.source())
    }
    staticAbility {
        condition = Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact)
        ability = GrantSubtype("Golem", GroupFilter.source())
    }
    staticAbility {
        condition = Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact)
        ability = SetBasePowerToughnessStatic(5, 5, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "199"
        artist = "Igor Kieryluk"
        flavorText = "\"We consider rust a curable disease.\"\n—Tarrin, Hammer-Tribe shaman"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2419dd5-9c31-42b2-b6ef-bbdf11c558ac.jpg?1783941698"
    }
}
