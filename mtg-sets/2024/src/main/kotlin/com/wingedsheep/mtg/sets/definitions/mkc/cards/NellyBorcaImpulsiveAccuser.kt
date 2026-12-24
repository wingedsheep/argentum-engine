package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NellyBorcaImpulsiveAccuser = card("Nelly Borca, Impulsive Accuser") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Human Detective"
    power = 2
    toughness = 4
    oracleText = "Vigilance\n" +
        "Whenever Nelly Borca attacks, suspect target creature. Then goad all suspected creatures. (A " +
        "suspected creature has menace and can't block.)\n" +
        "Whenever one or more creatures an opponent controls deal combat damage to one or more of your " +
        "opponents, you and the controller of those creatures each draw a card."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature)
        effect = Effects.Suspect(t) then Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.suspected()), Effects.Goad(EffectTarget.IterationEntity),
        )
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.opponentControls()).dealCombatDamageToOneOrMoreOpponents(anyController = true)
        effect = Effects.DrawCards(1) then Effects.DrawCards(1, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "James Ryman"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2ef59aa9-f5e1-413a-869b-d287db95efd0.jpg?1783913057"
        ruling("2024-02-02", "Being suspected isn't a copiable value. If a permanent becomes a copy of a suspected creature, it won't be suspected.")
        ruling("2024-02-02", "When an effect suspects a creature, it becomes suspected. It gains menace and \"This creature can't block\" for as long as it's suspected. It stays suspected until it leaves the battlefield or another effect causes it to no longer be suspected.")
        ruling("2024-02-02", "If a suspected creature loses all abilities, it will lose menace and \"This creature can't block\", but it won't stop being suspected.")
        ruling("2024-02-02", "There's no limit to the number of creatures that can be suspected simultaneously. Suspecting a new creature doesn't cause other creatures to stop being suspected.")
        ruling("2024-02-02", "You can target a creature that's already suspected with Nelly Borca, Impulsive Accuser's second ability.")
        ruling("2024-02-02", "If a creature is already suspected, suspecting it again won't have any effect.")
    }
}
