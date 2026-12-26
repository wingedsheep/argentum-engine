package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShieldDancer = card("Shield Dancer") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Rebel"
    power = 1
    toughness = 3
    oracleText = "{2}{W}: The next time target attacking creature would deal combat damage to this creature this " +
        "turn, that creature deals that damage to itself instead."

    activatedAbility {
        cost = Costs.Mana("{2}{W}")
        val t = target(TargetFilter.Creature.attacking())
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(EffectTarget.Self),
            redirectTo = t,
            fromSource = t,
            damageType = DamageType.Combat
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "Mike Ploog"
        flavorText = "The harder your strike, the stronger her defense."
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d885360-1ce1-4b80-8928-29437731993f.jpg?1783945796"
        ruling("2004-10-04", "If the ability is used twice, it will cause the next two attacks this turn (which only happens if something gives a player two attacks) from the creature to “reflect” back to itself. It will not result in double damage back from a single attack.")
    }
}
