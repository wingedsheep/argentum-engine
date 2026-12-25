package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GalvanizingTenor = card("Galvanizing Tenor") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Klingon Performer"
    power = 4
    toughness = 3
    oracleText = "Menace\n" +
        "Battlefront — Whenever this creature attacks, goad up to X target creatures, where X is the " +
        "number of opponents you attacked this turn. (Until your next turn, those creatures attack each " +
        "combat if able and attack a player other than you if able.)"

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachTargetOf(
            targets(TargetFilter.Creature, optional = true, dynamicMaxCount = DynamicAmounts.opponentsAttackedThisTurn()),
            Effects.Goad(EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Wonchun Choi"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/6727d111-d99b-4027-ad5d-81568e366b6e.jpg?1793197009"
        ruling("2026-10-07", "Opponents you attacked this turn that left the game later in the turn are still counted by battlefront abilities. For example, if you attack three opponents and one of them loses the game as a result, then you cast Own the Day during your second main phase, it will cost {3} less to cast.")
        ruling("2026-10-07", "If, during a player's declare attackers step, a creature that player controls that's been goaded is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack a player, its controller isn't forced to pay that cost, so it doesn't have to attack that player.")
        ruling("2026-10-07", "If a creature you control has been goaded by multiple opponents, it must attack one of your opponents that hasn't goaded it, as that fulfills the maximum number of goad requirements. If a creature you control has been goaded by each of your opponents, the creature must attack an opponent (rather than a planeswalker or battle), but you choose which opponent it attacks.")
        ruling("2026-10-07", "Attacking with a goaded creature doesn't cause it to stop being goaded. If there is an additional combat phase that turn, or if another player gains control of it before it stops being goaded, it must attack again if able.")
        ruling("2026-10-07", "If the creature doesn't meet any of the above exceptions and can attack, it must attack a player other than the controller of the spell or ability that goaded it if able. If the creature can't attack any of those players but could otherwise attack, it must attack a planeswalker an opponent controls, a battle an opponent protects, or the player that goaded it.")
        ruling("2026-10-07", "Being goaded isn't an ability the creature has. Once it's been goaded, it must attack as detailed above even if it loses all abilities.")
        ruling("2026-10-07", "Battlefront abilities won't count an opponent if you attacked only planeswalkers that player controlled and/or battles that player protected and not the player themself.")
    }
}
