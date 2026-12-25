package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GreyHostReinforcements = card("Grey Host Reinforcements") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit Soldier"
    power = 1
    toughness = 1
    oracleText = "Flying, ward {3}\n" +
        "When this creature enters, exile target player's graveyard. Put a number of +1/+1 counters on " +
        "this creature equal to the number of creature cards exiled this way."

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{3}")))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val cards = gather(Zone.GRAVEYARD, t.asPlayer)
            exile(cards)
            val creatures = filter(cards, GameObjectFilter.Creature)
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, creatures.count, EffectTarget.Self))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Patrik Hell"
        flavorText = "\"I hope they haven't forgotten how to fight.\"\n—Gimli"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d72498c-7ac0-41f7-8f8a-47fda31d99e5.jpg?1783916033"
    }
}
