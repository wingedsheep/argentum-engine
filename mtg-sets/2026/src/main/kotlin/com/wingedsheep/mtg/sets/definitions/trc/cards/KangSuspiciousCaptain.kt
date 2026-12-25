package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KangSuspiciousCaptain = card("Kang, Suspicious Captain") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Klingon Warrior Officer"
    power = 4
    toughness = 4
    oracleText = "When Kang enters, choose target creature an opponent controls. Kang and that creature are goaded " +
        "for as long as you control Kang. (They attack each combat if able and attack a player other than " +
        "you if able.)\n" +
        "Whenever one or more goaded creatures attack, put a +1/+1 counter on target creature you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.GrantStaticAbility(
            Goaded(GroupFilter.source()), EffectTarget.Self, Duration.WhileYouControlSource(), gainsAbility = false
        ) then Effects.GrantStaticAbility(
            Goaded(GroupFilter.source()), t, Duration.WhileYouControlSource(), gainsAbility = false
        )
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.attacks(with = GameObjectFilter.Creature.goaded())
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Javier Charro"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1a411f8-f6c2-4a46-861b-a616a9edfb92.jpg?1793197380"
        ruling("2026-10-07", "Being goaded isn't an ability the creature has. Once it's been goaded, it must attack as detailed above even if it loses all abilities.")
        ruling("2026-10-07", "If, during a player's declare attackers step, a creature that player controls that's been goaded is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack a player, its controller isn't forced to pay that cost, so it doesn't have to attack that player.")
        ruling("2026-10-07", "If the creature doesn't meet any of the above exceptions and can attack, it must attack a player other than the controller of the spell or ability that goaded it if able. If the creature can't attack any of those players but could otherwise attack, it must attack a planeswalker an opponent controls, a battle an opponent protects, or the player that goaded it.")
        ruling("2026-10-07", "Attacking with a goaded creature doesn't cause it to stop being goaded. If there is an additional combat phase that turn, or if another player gains control of it before it stops being goaded, it must attack again if able.")
        ruling("2026-10-07", "If a creature you control has been goaded by multiple opponents, it must attack one of your opponents that hasn't goaded it, as that fulfills the maximum number of goad requirements. If a creature you control has been goaded by each of your opponents, the creature must attack an opponent (rather than a planeswalker or battle), but you choose which opponent it attacks.")
    }
}
