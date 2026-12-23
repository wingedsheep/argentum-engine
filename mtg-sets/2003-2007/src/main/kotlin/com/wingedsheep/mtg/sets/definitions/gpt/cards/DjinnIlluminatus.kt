package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells

val DjinnIlluminatus = card("Djinn Illuminatus") {
    manaCost = "{5}{U/R}{U/R}"
    colorIdentity = "UR"
    typeLine = "Creature — Djinn"
    power = 3
    toughness = 5
    oracleText = "({U/R} can be paid with either {U} or {R}.)\n" +
        "Flying\n" +
        "Each instant and sorcery spell you cast has replicate. The replicate cost is equal to its mana " +
        "cost. (When you cast it, copy it for each time you paid its replicate cost. You may choose new " +
        "targets for the copies.)"

    keywords(Keyword.FLYING)

    staticAbility {
        ability = GrantKeywordToOwnSpells(keyword = Keyword.REPLICATE, spellFilter = GameObjectFilter.InstantOrSorcery)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "142"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eafc3bb4-657c-46fa-9ad5-c924fdaefc83.jpg?1783943463"
        ruling("2006-02-01", "If you cast an instant or sorcery spell that has {X} in its mana cost, the value of X in the spell's replicate cost will be the same as the value of X you chose for its mana cost.")
        ruling("2006-02-01", "If you cast a spell that already has replicate while you have this creature on the battlefield, the spell will have two replicate abilities: one with a replicate cost as printed on it, and one with a replicate cost equal to its mana cost. (In this set, both costs are always the same.) You may use either ability, or both abilities, to replicate the spell.")
    }
}
