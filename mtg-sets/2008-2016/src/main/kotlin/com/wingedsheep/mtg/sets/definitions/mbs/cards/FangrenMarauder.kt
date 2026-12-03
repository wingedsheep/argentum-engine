package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Fangren Marauder
 * {5}{G}
 * Creature — Beast
 * 5/5
 * Whenever an artifact is put into a graveyard from the battlefield, you may gain 5 life.
 */
val FangrenMarauder = card("Fangren Marauder") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 5
    toughness = 5
    oracleText = "Whenever an artifact is put into a graveyard from the battlefield, you may gain 5 life."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact).dies()
        effect = Effects.May(Effects.GainLife(5))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "James Ryman"
        flavorText = "\"The fangren fight without comfort of any kind. We can ask no less of ourselves.\"\n—Tilien, Sylvok partisan"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5cf62a2-d03a-495d-924a-bf79524175fa.jpg"
    }
}
