package com.wingedsheep.mtg.sets.definitions.yblb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EuruAcornScrounger = card("Euru, Acorn Scrounger") {
    manaCost = "{2}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Squirrel Soldier"
    power = 3
    toughness = 3
    oracleText = "When Euru enters, you may forage. When you do, conjure a card named Chitterspitter onto the " +
        "battlefield. (To forage, exile three cards from your graveyard or sacrifice a Food.)\n" +
        "Whenever one or more Squirrels you control deal combat damage to a player, you may sacrifice a " +
        "token. If you do, put an acorn counter on each permanent you control named Chitterspitter."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ReflexiveTrigger(
            action = Patterns.Mechanic.forage(),
            reflexiveEffect = Effects.Conjure("Chitterspitter", Zone.BATTLEFIELD)
        )
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.youControl().withSubtype("Squirrel")).dealCombatDamageToAPlayer()
        effect = Effects.MayPay(Effects.SacrificeOwn(GameObjectFilter.Permanent.token()), Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.youControl().named("Chitterspitter")), Effects.AddCounters(CounterType.ACORN, 1, EffectTarget.IterationEntity)))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "24"
        artist = "Dave Kendall"
        flavorText = "No harvest method is too nuts."
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c6c8540-9f2d-4abe-8acf-1d6670608364.jpg?1793866077"
    }
}
