package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShamanEnKor = card("Shaman en-Kor") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Cleric Shaman"
    power = 1
    toughness = 2
    oracleText = "{0}: The next 1 damage that would be dealt to this creature this turn is dealt to target creature " +
        "you control instead.\n" +
        "{1}{W}: The next time a source of your choice would deal damage to target creature this turn, " +
        "that damage is dealt to this creature instead."

    activatedAbility {
        cost = Costs.Mana("{0}")
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.RedirectNextDamage(listOf(EffectTarget.Self), t, amount = 1)
    }

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        val t = target(TargetFilter.Creature)
        effect = Effects.RedirectDamageFromChosenSource(protectedTarget = t, redirectTo = EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Jeff Miracola"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9a13c4c-d5c0-4947-bb68-d2e9611bcdea.jpg?1783946573"
        ruling("2013-07-01", "When you redirect combat damage it is still combat damage.")
        ruling("2004-10-04", "The ability of this card does not do anything to stop Trample damage from being assigned to the defending player.")
        ruling("2004-10-04", "It can redirect damage to itself.")
        ruling("2004-10-04", "It is possible to redirect more damage to a creature than that creature’s toughness.")
        ruling("2004-10-04", "You can use this ability as much as you want prior to damage being dealt.")
    }
}
