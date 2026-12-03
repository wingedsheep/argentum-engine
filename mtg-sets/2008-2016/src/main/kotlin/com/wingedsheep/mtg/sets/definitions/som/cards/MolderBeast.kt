package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Molder Beast
 * {4}{G}
 * Creature — Beast
 * 5/3
 * Trample
 * Whenever an artifact is put into a graveyard from the battlefield, this creature gets +2/+0
 * until end of turn.
 */
val MolderBeast = card("Molder Beast") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 5
    toughness = 3
    oracleText = "Trample\n" +
        "Whenever an artifact is put into a graveyard from the battlefield, this creature gets +2/+0 until end of turn."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact).dies()
        effect = Effects.ModifyStats(2, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "125"
        artist = "Randis Albion"
        flavorText = "\"A trail of scrap metal can lead it into an ambush. But take care not to overfeed it.\"\n—Adaran, Tangle hunter"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1340a63-f549-440b-aad3-14247113896a.jpg?1783941717"
    }
}
