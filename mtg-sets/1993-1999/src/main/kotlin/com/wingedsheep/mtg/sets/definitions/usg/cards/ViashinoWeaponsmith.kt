package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ViashinoWeaponsmith = card("Viashino Weaponsmith") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature becomes blocked by a creature, this creature gets +2/+2 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked(by = GameObjectFilter.Creature)
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "226"
        artist = "Dermot Power"
        flavorText = "Within the rig settlement, those who have mastered the making of weapons earn highest honor."
        imageUri = "https://cards.scryfall.io/normal/front/d/e/def316ed-b080-4d1d-b946-d7a86ebb8ad9.jpg?1783946322"
    }
}
