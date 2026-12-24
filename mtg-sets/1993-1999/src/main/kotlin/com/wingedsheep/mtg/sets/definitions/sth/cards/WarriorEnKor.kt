package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WarriorEnKor = card("Warrior en-Kor") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Warrior Knight"
    power = 2
    toughness = 2
    oracleText = "{0}: The next 1 damage that would be dealt to this creature this turn is dealt to target creature " +
        "you control instead."

    activatedAbility {
        cost = Costs.Mana("{0}")
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.RedirectNextDamage(listOf(EffectTarget.Self), t, amount = 1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "Stephen Daniele"
        flavorText = "Only a matter as vital as destroying Volrath could bring together the reclusive Kor people."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16a9ca33-3e9b-4ed9-b503-a1c09c17ca8b.jpg?1783946570"
        ruling("2013-07-01", "When you redirect combat damage it is still combat damage.")
        ruling("2004-10-04", "It is possible to redirect more damage to a creature than that creature’s toughness.")
        ruling("2004-10-04", "You can use this ability as much as you want prior to damage being dealt.")
        ruling("2004-10-04", "The ability of this card does not do anything to stop Trample damage from being assigned to the defending player.")
        ruling("2004-10-04", "It can redirect damage to itself.")
    }
}
