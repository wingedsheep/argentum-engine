package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Indomitable Archangel — Scars of Mirrodin #11
 * {2}{W}{W} · Creature — Angel · 4 / 4
 *
 * Flying
 * Metalcraft — Artifacts you control have shroud as long as you control three or more artifacts.
 *
 * Metalcraft is an ability word: the static is a layer-6 [GrantKeyword] of shroud over the artifacts
 * you control, gated by [Conditions.YouControlAtLeast] and recomputed at projection, so the shroud
 * comes and goes with the third artifact.
 */
val IndomitableArchangel = card("Indomitable Archangel") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Metalcraft — Artifacts you control have shroud as long as you control three or more artifacts. " +
        "(An artifact with shroud can't be the target of spells or abilities.)"

    keywords(Keyword.FLYING)

    staticAbility {
        condition = Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact)
        ability = GrantKeyword(Keyword.SHROUD, GroupFilter(GameObjectFilter.Artifact.youControl()))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "11"
        artist = "Allen Williams"
        flavorText = "\"Every sword drawn to defend is an angelic blade, guided to justice by an angelic hand.\"\n—Auriok proverb"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a50e72a2-1e94-43cf-a605-bf3bb456d12f.jpg?1783941744"
    }
}
