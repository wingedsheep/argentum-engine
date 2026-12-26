package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AmphibiousKavu = card("Amphibious Kavu") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Kavu"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature blocks or becomes blocked by one or more blue and/or black creatures, this " +
        "creature gets +3/+3 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(
            by = GameObjectFilter.Creature.withAnyColor(Color.BLUE, Color.BLACK),
            oncePerCombat = true
        )
        effect = Effects.ModifyStats(3, 3, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Wayne England"
        flavorText = "Merfolk raided the shores untroubled for years . . . until the shores started fighting back."
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37d94fb2-958c-487e-9f64-52d2771c6ea4.jpg?1783945613"
        ruling("2004-10-04", "The ability only triggers once per combat.")
    }
}
