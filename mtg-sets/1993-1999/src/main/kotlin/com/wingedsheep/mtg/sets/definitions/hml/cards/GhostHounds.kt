package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GhostHounds = card("Ghost Hounds") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Dog Spirit"
    power = 1
    toughness = 1
    oracleText = "Vigilance\n" +
        "Whenever this creature blocks or becomes blocked by a white creature, this creature gains first " +
        "strike until end of turn."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(GameObjectFilter.Creature.withColor(Color.WHITE))
        effect = Effects.GrantKeyword(Keyword.FIRST_STRIKE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "49"
        artist = "Jeff A. Menges"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1298b43-0b10-4b7c-9d33-786d4d7bd80e.jpg?1783947290"
    }
}
