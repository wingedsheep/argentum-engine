package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val AuroraChampion = card("Aurora Champion") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elf Warrior"
    power = 3
    toughness = 2
    oracleText = "Whenever this creature attacks, if your team controls another Warrior, tap target creature."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Permanent.withSubtype(Subtype.WARRIOR).yourTeamControls().notSourceItself()).count(),
            ComparisonOperator.GT, 0
        )
        val creature = target(TargetFilter.Creature)
        effect = Effects.Tap(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "Uriah Voth"
        flavorText = "Many combatants at Valor's Reach wield glowing weapons to distract their enemies and delight the crowd."
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35bb9e4e-3cfb-4794-bd03-04840b5fe1dc.jpg?1783934871"
    }
}
