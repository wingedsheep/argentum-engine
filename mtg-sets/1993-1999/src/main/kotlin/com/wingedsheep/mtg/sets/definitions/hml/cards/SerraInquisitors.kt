package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SerraInquisitors = card("Serra Inquisitors") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature blocks or becomes blocked by one or more black creatures, this creature " +
        "gets +2/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(GameObjectFilter.Creature.withColor(Color.BLACK), oncePerCombat = true)
        effect = Effects.ModifyStats(2, 0, EffectTarget.Self)
        description = "Whenever this creature blocks or becomes blocked by one or more black creatures, " +
            "this creature gets +2/+0 until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Dennis Detwiller"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1fbe3c8-92fb-41b9-b778-726d22c63054.jpg?1783947300"
    }
}
