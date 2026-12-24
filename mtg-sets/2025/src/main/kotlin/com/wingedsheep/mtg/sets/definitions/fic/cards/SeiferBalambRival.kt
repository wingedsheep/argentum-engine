package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SeiferBalambRival = card("Seifer, Balamb Rival") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Human Mercenary"
    power = 4
    toughness = 3
    oracleText = "First strike\n" +
        "Whenever you attack a player, goad target creature that player controls.\n" +
        "Whenever a creature attacking one of your opponents becomes blocked by two or more creatures, " +
        "that attacking creature gains deathtouch until end of turn."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.you.attacksAPlayer()
        val t = target(TargetFilter(GameObjectFilter.Creature.controlledByTriggeringPlayer()))
        effect = Effects.Goad(t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attackingAnOpponent()).becomesBlocked()
        triggerRestriction = Conditions.CompareAmounts(DynamicAmounts.numberOfBlockers(), ComparisonOperator.GTE, 2)
        effect = Effects.GrantKeyword(Keyword.DEATHTOUCH, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "451"
        artist = "Lius Lasahido"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a24c7c8-18c6-4e0d-b49b-05c19deaf31e.jpg?1783904653"
        ruling("2025-10-02", "If the creature doesn't meet any of the above exceptions and can attack, it must attack a player other than the controller of the spell or ability that goaded it if able. If the creature can't attack any of those players but could otherwise attack, it must attack a planeswalker an opponent controls, a battle an opponent protects, or the player that goaded it.")
        ruling("2025-10-02", "If a creature you control has been goaded by multiple opponents, it must attack one of your opponents that hasn't goaded it, as that fulfills the maximum number of goad requirements. If a creature you control has been goaded by each of your opponents, the creature must attack an opponent (rather than a planeswalker or battle), but you choose which opponent it attacks.")
        ruling("2025-10-02", "Attacking with a goaded creature doesn't cause it to stop being goaded. If there is an additional combat phase that turn, or if another player gains control of it before it stops being goaded, it must attack again if able.")
        ruling("2025-10-02", "If, during a player's declare attackers step, a creature that player controls that's been goaded is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack a player, its controller isn't forced to pay that cost, so it doesn't have to attack that player.")
        ruling("2025-10-02", "Seifer's last ability triggers regardless of which player controls the attacking creatures.")
        ruling("2025-10-02", "Once Seifer's last ability has triggered, it doesn't matter what happens to the blocking creatures. The creature will keep deathtouch even if one or more of the creatures blocking it are removed from combat or leave the battlefield.")
        ruling("2025-10-02", "Being goaded isn't an ability the creature has. Once it's been goaded, it must attack as detailed above even if it loses all abilities.")
    }
}
