package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SanguinaryPriest = card("Sanguinary Priest") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Astartes Cleric"
    power = 2
    toughness = 4
    oracleText = "Lifelink\n" +
        "Blood Chalice — Whenever another creature you control dies, this creature deals 1 damage to any " +
        "target."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).dies()
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53★"
        artist = "Games Workshop"
        flavorText = "\"Embrace the strength of your Primarch, but deny the Red Thirst, brothers! There is no return from that darkest of paths.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1e341a97-f056-494b-897a-8a68099dd8ed.jpg?1783920910"
    }
}
