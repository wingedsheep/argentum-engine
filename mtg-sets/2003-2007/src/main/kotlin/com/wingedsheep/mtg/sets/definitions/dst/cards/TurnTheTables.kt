package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.RedirectScope
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TurnTheTables = card("Turn the Tables") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "All combat damage that would be dealt to you this turn is dealt to target attacking creature " +
        "instead."

    spell {
        val t = target(TargetFilter.AttackingCreature)
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(EffectTarget.Controller),
            redirectTo = t,
            scope = RedirectScope.CONTINUOUS,
            damageType = DamageType.Combat
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Christopher Moeller"
        flavorText = "\"Your arrogance is my best weapon.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f79b38c5-4be1-4f33-92e8-6fe0476b5299.jpg?1783944450"
        ruling("2004-12-01", "If the targeted creature isn’t on the battlefield when the combat damage would be dealt, the damage isn’t redirected.")
        ruling("2004-12-01", "If the targeted creature has been removed from combat but is still on the battlefield, the damage will be redirected.")
    }
}
