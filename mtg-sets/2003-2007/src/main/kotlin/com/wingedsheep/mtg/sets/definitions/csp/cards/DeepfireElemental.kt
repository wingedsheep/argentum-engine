package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DeepfireElemental = card("Deepfire Elemental") {
    manaCost = "{4}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 4
    oracleText = "{X}{X}{1}: Destroy target artifact or creature with mana value X."

    activatedAbility {
        cost = Costs.Mana("{X}{X}{1}")
        val t = target(TargetFilter(GameObjectFilter.CreatureOrArtifact.manaValueEqualsX()))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "127"
        artist = "Joel Thomas"
        flavorText = "\"There are deep, deep places in this world that have long burned hot with little regard for the whitening of the earth's thin skin.\"\n—Sek'Kuar, Deathkeeper"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a26cf431-b79b-4619-9d19-bc4557f2f9bf.jpg?1783943324"
        ruling("2006-07-15", "For example, for Deepfire Elemental to destroy a creature with mana value 4 would cost {4}+{4}+{1} = {9}.")
    }
}
