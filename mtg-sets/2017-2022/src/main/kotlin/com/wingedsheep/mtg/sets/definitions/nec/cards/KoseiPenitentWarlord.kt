package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KoseiPenitentWarlord = card("Kosei, Penitent Warlord") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Ogre Samurai"
    power = 0
    toughness = 5
    oracleText = "As long as Kosei is enchanted, equipped, and has a counter on it, Kosei has \"Whenever Kosei deals " +
        "combat damage to an opponent, you draw that many cards and Kosei deals that much damage to each " +
        "other opponent.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.dealsCombatDamage(Recipient.Opponent),
                effect = Effects.DrawCards(DynamicAmounts.triggerDamageAmount()) then
                    Effects.ForEachPlayer(
                        Player.EachOpponent,
                        Effects.If(
                            Conditions.Not(Conditions.TriggeringPlayerIs(Player.You)),
                            Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller)
                        )
                    )
            ),
            filter = Filters.Self
        )
        condition = Conditions.SourceMatches(GameObjectFilter.Any.enchanted().equipped().withAnyCounter())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/82291f66-f4f0-4542-992e-8342e90033da.jpg?1783923988"
    }
}
