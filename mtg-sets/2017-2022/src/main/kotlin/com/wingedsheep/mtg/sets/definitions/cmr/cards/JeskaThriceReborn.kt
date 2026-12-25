package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DoubleDamage
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JeskaThriceReborn = card("Jeska, Thrice Reborn") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Planeswalker — Jeska"
    oracleText = "Jeska enters with a loyalty counter on her for each time you've cast a commander from the command " +
        "zone this game.\n" +
        "0: Choose target creature. Until your next turn, if that creature would deal combat damage to one " +
        "of your opponents, it deals triple that damage to that player instead.\n" +
        "−X: Jeska deals X damage to each of up to three targets.\n" +
        "Jeska, Thrice Reborn can be your commander.\n" +
        "Partner"

    keywordAbility(KeywordAbility.partner())

    startingLoyalty = 0
    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.LOYALTY,
            count = DynamicAmounts.commanderCastCount(),
            appliesTo = EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Permanent, to = Zone.BATTLEFIELD),
        ),
    )

    loyaltyAbility(0) {
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantReplacementEffect(
            DoubleDamage(
                appliesTo = EventPattern.DamageEvent(
                    recipient = Recipient.Opponent,
                    source = GameObjectFilter.Creature.sourceItself(),
                    damageType = DamageType.Combat,
                ),
                multiplier = 3,
            ),
            target = t,
            duration = Duration.UntilYourNextTurn,
            yours = true,
        )
    }

    loyaltyAbilityX {
        target(AnyTarget(count = 3, minCount = 0))
        effect = Effects.ForEachTarget(Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "186"
        artist = "Yongjae Choi"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48caf4c4-745c-4072-bf3d-1a3fa7c3bc9c.jpg?1783928812"
        ruling("2020-11-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2020-11-10", "If you cast Jeska, Thrice Reborn and she is your commander, that casting counts for her first ability.")
        ruling("2020-11-10", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2020-11-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2020-11-10", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Falthis and Kediss are your commanders, your deck may contain cards with black and/or red in their color identity, but not cards with green, white, or blue.")
        ruling("2020-11-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2020-11-10", "If a creature is targeted by Jeska's second ability twice, combat damage it would deal one of your opponents is multiplied by nine. Three abilities multiply the damage by twenty-seven, and so on.")
        ruling("2020-11-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
        ruling("2020-11-10", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2020-11-10", "For a creature affected by Jeska's second ability, if that creature has trample, only the damage dealt to the defending player is tripled (as long as that player is one of your opponents). For example, say you activate that ability targeting a 5/5 creature with trample, attack one of your opponents with that creature, and that creature is blocked by a 3/3 creature. You could assign 3 damage to the blocking creature and 2 damage to the defending player. If you did, your attacker would deal 3 damage to the blocking creature and 6 damage (2 damage tripled) to the defending player. All of the damage remains combat damage.")
    }
}
