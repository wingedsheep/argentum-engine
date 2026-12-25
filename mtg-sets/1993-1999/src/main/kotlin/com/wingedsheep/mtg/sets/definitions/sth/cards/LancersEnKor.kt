package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LancersEnKor = card("Lancers en-Kor") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Soldier"
    power = 3
    toughness = 3
    oracleText = "Trample\n" +
        "{0}: The next 1 damage that would be dealt to this creature this turn is dealt to target creature " +
        "you control instead."

    keywords(Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.Mana("{0}")
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.RedirectNextDamage(listOf(EffectTarget.Self), t, amount = 1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "8"
        artist = "Pete Venters"
        flavorText = "Nearly all sets of Kor twins are trained as lancers."
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7cd99c2-6d4a-48e8-8848-6fdc0788525d.jpg?1783946574"
        ruling("2013-07-01", "When you redirect combat damage it is still combat damage.")
        ruling("2004-10-04", "The ability of this card does not do anything to stop Trample damage from being assigned to the defending player.")
        ruling("2004-10-04", "It can redirect damage to itself.")
        ruling("2004-10-04", "It is possible to redirect more damage to a creature than that creature’s toughness.")
        ruling("2004-10-04", "You can use this ability as much as you want prior to damage being dealt.")
    }
}
