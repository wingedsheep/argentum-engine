package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Kor Duelist — Zendikar #19
 * {W} · Creature — Kor Soldier · 1/1
 *
 * As long as this creature is equipped, it has double strike.
 *
 * Same shape as Sunspear Shikari: a static gated on [Conditions.SourceMatches] over `equipped()`,
 * re-evaluated during projection.
 */
val KorDuelist = card("Kor Duelist") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Soldier"
    power = 1
    toughness = 1
    oracleText = "As long as this creature is equipped, it has double strike. " +
        "(It deals both first-strike and regular combat damage.)"

    staticAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Any.equipped())
        ability = GrantKeyword(Keyword.DOUBLE_STRIKE, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "19"
        artist = "Izzy"
        flavorText = "\"Swords cannot reach far enough. Chains cannot strike hard enough. " +
            "An eternal dilemma, but a simple one.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4fd1af74-ba3b-4528-9490-99edd54e9fe1.jpg?1783942172"
    }
}
