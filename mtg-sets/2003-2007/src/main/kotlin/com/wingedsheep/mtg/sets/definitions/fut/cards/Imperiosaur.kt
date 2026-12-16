package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Imperiosaur
 * {2}{G}{G}
 * Creature — Dinosaur
 * 5/5
 *
 * Spend only mana produced by basic lands to cast this spell.
 */
val Imperiosaur = card("Imperiosaur") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dinosaur"
    oracleText = "Spend only mana produced by basic lands to cast this spell."
    power = 5
    toughness = 5

    castManaSources = GameObjectFilter.BasicLand

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "145"
        artist = "Lars Grant-West"
        flavorText = "\"An ancient, powerful force has overtaken the valley. I sympathize for its former inhabitants, but I rejoice for the land itself.\"\n—Olanti, Muraganda druid"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c5136f8-1616-4463-8aa7-122cde6dcddb.jpg?1783943096"
    }
}
