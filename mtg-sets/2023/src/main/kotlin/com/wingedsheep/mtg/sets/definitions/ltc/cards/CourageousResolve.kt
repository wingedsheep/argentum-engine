package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GrantCantLoseGame
import com.wingedsheep.sdk.scripting.GrantCantWinGame
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CourageousResolve = card("Courageous Resolve") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Up to one target creature you control gains protection from each of your opponents until end of " +
        "turn. Draw a card. (It can't be blocked, targeted, dealt damage, enchanted, or equipped by " +
        "anything controlled by those players.)\n" +
        "Fateful hour — If you have 5 or less life, you can't lose life this turn, you can't lose the game " +
        "this turn, and your opponents can't win the game this turn."

    spell {
        val t = target(TargetFilter.CreatureYouControl, optional = true)
        effect = Effects.GrantKeyword(Keyword.PROTECTION_FROM_EACH_OPPONENT, t) then
            Effects.DrawCards(1) then Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.lifeTotal(Player.You), ComparisonOperator.LTE, 5),
                Effects.LockLifeLoss(EffectTarget.Controller, Duration.EndOfTurn) then
                    Effects.GrantStaticAbility(GrantCantLoseGame(), EffectTarget.Controller) then
                    Effects.GrantStaticAbility(GrantCantWinGame(), EffectTarget.Controller)
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "506"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e6ce397-e888-46a6-aa1f-0954df95179f.jpg?1783914196"
        ruling("2023-11-03", "Courageous Resolve doesn't prevent damage. Rather, it changes the results of that damage. For example, if a creature with lifelink deals damage to you, you won't lose any life, but its controller will still gain that much life. Similarly, if a creature with infect deals damage to you, you'll still receive that many poison counters.")
        ruling("2023-11-03", "Spells and abilities that would normally cause you to lose life still resolve, but the life-loss part simply has no effect.")
        ruling("2023-11-03", "Protection from your opponents means that the target creature has protection from each object controlled by those opponents. If an object has no controller (such as a card in a graveyard), its owner is considered its controller for this purpose.")
        ruling("2023-11-03", "In a Commander game, combat damage you're dealt by a commander is still tracked, even if you don't lose life as a result.")
        ruling("2023-11-03", "Courageous Resolve checks your life total only at the time it resolves. If it's 5 or less at that time, even if you gain life later in the turn, you'll still be unable to lose life or lose the game that turn, and your opponents will still be unable to win the game that turn.")
        ruling("2023-11-03", "If you cast Courageous Resolve in a Two-Headed Giant game and your team's life total is 5 or less when it resolves, your team can't lose the game that turn and the opposing team can't win the game that turn.")
        ruling("2023-11-03", "Effects that replace an event with having you lose life (such as Tainted Remedy) will end up replacing the event with nothing.")
        ruling("2023-11-03", "Other circumstances can still cause you to lose the game. For example, you will lose a game if you concede or if you're penalized with a Game Loss or a Match Loss during a sanctioned tournament due to a tournament rules infraction.")
        ruling("2023-11-03", "You can't pay a cost that includes the payment of any amount of life other than 0 life. However, you can choose to be dealt damage, even though that damage won't result in your life total changing.")
        ruling("2023-11-03", "If an effect would cause you to exchange life totals with another player whose life total is lower than yours, the exchange won't happen. Neither player's life total changes.")
        ruling("2023-11-03", "If an effect says to set your life total to a certain number and that number is less than your current life total, that part of the effect won't do anything.")
        ruling("2023-11-03", "If you cast Courageous Resolve and your life total is 5 or less when it resolves, for the rest of that turn, no game effect can cause you to lose the game or cause any opponent to win the game. It doesn't matter whether you have 0 or less life, you're forced to draw a card while your library is empty, you have ten or more poison counters, you're at the end of your Nine Lives, your opponent is a Triskaidekaphile, and so on. You keep playing.")
        ruling("2023-11-03", "You can choose not to target a creature just to draw a card and, if you have 5 or less life, to get the additional effects listed. However, if you do choose a target, and that target is illegal at the time Courageous Resolve tries to resolve, it won't resolve and none of its effects will happen. You won't draw a card, and the additional effects won't occur even if you have 5 or less life.")
        ruling("2023-11-03", "Abilities that trigger whenever damage is dealt to you will still trigger because that damage is still dealt, even though your life total won't change as a result.")
    }
}
