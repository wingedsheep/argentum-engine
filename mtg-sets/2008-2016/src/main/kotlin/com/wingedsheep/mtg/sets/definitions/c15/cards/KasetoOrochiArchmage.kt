package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KasetoOrochiArchmage = card("Kaseto, Orochi Archmage") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Snake Wizard"
    power = 2
    toughness = 2
    oracleText = "{G}{U}: Target creature can't be blocked this turn. If that creature is a Snake, it gets +2/+2 " +
        "until end of turn."

    activatedAbility {
        cost = Costs.Mana("{G}{U}")
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t) then
            Effects.If(
                Conditions.TargetMatchesFilter(GameObjectFilter.Creature.withSubtype("Snake"), t),
                Effects.ModifyStats(2, 2, t),
            )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "47"
        artist = "Aaron Miller"
        flavorText = "\"Our revered ancestor Seshiro gave us wisdom greater than poison and fangs.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee333196-20e2-4414-8bb4-5cae6b88893e.jpg?1783938107"
        ruling("2015-11-04", "Once a creature has been legally blocked, activating Kaseto’s ability targeting that creature won’t cause it to become unblocked. It will give it +2/+2 if it’s a Snake, though.")
    }
}
