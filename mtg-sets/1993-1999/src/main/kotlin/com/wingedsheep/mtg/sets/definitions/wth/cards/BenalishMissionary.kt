package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BenalishMissionary = card("Benalish Missionary") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "{1}{W}, {T}: Prevent all combat damage that would be dealt by target blocked creature this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.Tap)
        val creature = target(TargetFilter.BlockedCreature)
        effect = Effects.PreventAllDamageDealtBy(creature, scope = PreventionScope.CombatOnly)
        description = "{1}{W}, {T}: Prevent all combat damage that would be dealt by target blocked creature this turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10"
        artist = "Pete Venters"
        flavorText = "\"These horn-haters say no gods but theirs exist. I say let him find out for himself—right now!\"\n—Tahngarth of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9ac1992-6212-4f05-af16-c892dfc40643.jpg?1783946749"
        ruling("2004-10-04", "Works even if the creature is “blocked” by an effect rather than actual creatures.")
    }
}
