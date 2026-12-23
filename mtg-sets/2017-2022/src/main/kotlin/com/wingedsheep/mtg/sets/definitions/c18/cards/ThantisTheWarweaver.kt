package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThantisTheWarweaver = card("Thantis, the Warweaver") {
    manaCost = "{3}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Spider"
    power = 5
    toughness = 5
    oracleText = "Reach, vigilance\n" +
        "All creatures attack each combat if able.\n" +
        "Whenever a creature attacks you or a planeswalker you control, put a +1/+1 counter on Thantis."

    keywords(Keyword.REACH, Keyword.VIGILANCE)

    staticAbility {
        ability = MustAttack(GroupFilter.AllCreatures)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attackingYouOrYourPlaneswalkers()).attacks()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "46"
        artist = "Jehan Choo"
        flavorText = "She spins a web few can resist. Its sweet aroma sparks chaos in every heart."
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91c54ac0-0edc-406f-8a22-f2996f604f36.jpg?1783934328"
        ruling("2018-07-13", "If a creature can't attack for any reason (such as being tapped or having come under that player's control that turn), then it doesn't attack. If there's a cost associated with having it attack, the player isn't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2018-07-13", "Each creature's controller still chooses which player or planeswalker the creature attacks.")
        ruling("2018-07-13", "You can't attack yourself or your own planeswalkers to give Thantis +1/+1 counters, but Thantis appreciates the way you think.")
    }
}
