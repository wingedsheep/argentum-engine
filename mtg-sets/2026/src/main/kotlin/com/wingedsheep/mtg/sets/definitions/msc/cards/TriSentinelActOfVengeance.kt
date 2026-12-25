package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TriSentinelActOfVengeance = card("Tri-Sentinel, Act of Vengeance") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Legendary Artifact Creature — Robot Villain"
    power = 7
    toughness = 7
    oracleText = "Flying, menace, trample\n" +
        "When Tri-Sentinel enters, for each opponent, Tri-Sentinel deals 3 damage to up to one target " +
        "creature that player controls.\n" +
        "Unearth {7} ({7}: Return this card from your graveyard to the battlefield. It gains haste. Exile " +
        "it at the beginning of the next end step or if it would leave the battlefield. Unearth only as a " +
        "sorcery.)"

    keywords(Keyword.FLYING, Keyword.MENACE, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(
            TargetFilter(GameObjectFilter.Creature.opponentControls()),
            optional = true,
            dynamicMaxCount = DynamicAmounts.playerCount(Player.EachOpponent),
            differentControllers = true,
        )
        effect = Effects.ForEachTarget(Effects.DealDamage(3, EffectTarget.ContextTarget(0)))
    }

    unearth("{7}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "115"
        artist = "Nathaniel Himawan"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4960ab8-fac3-4a11-a3f6-46527cf228ea.jpg?1783903254"
    }
}
