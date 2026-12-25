package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SpiritEnKor = card("Spirit en-Kor") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Spirit"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "{0}: The next 1 damage that would be dealt to this creature this turn is dealt to target creature " +
        "you control instead."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{0}")
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.RedirectNextDamage(listOf(EffectTarget.Self), t, amount = 1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "19"
        artist = "John Matson"
        flavorText = "Death free throat from thirst, mouth from speech, feet from earth.\n—Kor requiem"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8adc368-ede3-4b1c-af93-a5e0f2e24d83.jpg?1783946571"
        ruling("2013-07-01", "When you redirect combat damage it is still combat damage.")
        ruling("2004-10-04", "The ability of this card does not do anything to stop Trample damage from being assigned to the defending player.")
        ruling("2004-10-04", "It can redirect damage to itself.")
        ruling("2004-10-04", "It is possible to redirect more damage to a creature than that creature’s toughness.")
        ruling("2004-10-04", "You can use this ability as much as you want prior to damage being dealt.")
    }
}
