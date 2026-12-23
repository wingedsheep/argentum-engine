package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChubToad = card("Chub Toad") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Frog"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature blocks or becomes blocked, it gets +2/+2 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked()
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "229"
        artist = "Daniel Gelon"
        flavorText = "Chub Toad, Chub Toad\nAt the door.\nRun away quick\nOr you'll run no more.\n—Traditional children's rhyme"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6ebcc1d-0c5c-4bc2-ade7-41944f69162e.jpg?1783947481"
    }
}
