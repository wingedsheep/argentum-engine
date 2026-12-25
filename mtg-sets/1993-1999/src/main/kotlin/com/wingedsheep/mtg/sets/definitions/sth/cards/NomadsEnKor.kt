package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NomadsEnKor = card("Nomads en-Kor") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Nomad Soldier"
    power = 1
    toughness = 1
    oracleText = "{0}: The next 1 damage that would be dealt to this creature this turn is dealt to target creature " +
        "you control instead."

    activatedAbility {
        cost = Costs.Mana("{0}")
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.RedirectNextDamage(listOf(EffectTarget.Self), t, amount = 1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "9"
        artist = "Val Mayerik"
        flavorText = "The Kor forsake roots for the winding of the path; forsake voices for the silence of the mind; forsake all else for the poverty of isolation."
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3a03c68-0ebe-488a-8e6c-7cbf7a448416.jpg?1783946574"
        ruling("2013-07-01", "When you redirect combat damage it is still combat damage.")
        ruling("2004-10-04", "The ability of this card does not do anything to stop Trample damage from being assigned to the defending player.")
        ruling("2004-10-04", "It can redirect damage to itself.")
        ruling("2004-10-04", "It is possible to redirect more damage to a creature than that creature's toughness.")
        ruling("2004-10-04", "You can use this ability as much as you want prior to damage being dealt.")
    }
}
