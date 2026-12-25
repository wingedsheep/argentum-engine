package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TifaMartialArtist = card("Tifa, Martial Artist") {
    manaCost = "{1}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Human Monk"
    power = 4
    toughness = 4
    oracleText = "Melee (Whenever this creature attacks, it gets +1/+1 until end of turn for each opponent you " +
        "attacked this combat.)\n" +
        "Whenever one or more creatures you control with power 7 or greater deal combat damage to a " +
        "player, untap all creatures you control. If it's the first combat phase of your turn, there is an " +
        "additional combat phase after this phase."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(DynamicAmounts.opponentsAttackedThisCombat(), DynamicAmounts.opponentsAttackedThisCombat(), EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.youControl().powerAtLeast(7)).dealCombatDamageToAPlayer()
        effect = Patterns.Group.untapGroup(GroupFilter.AllCreaturesYouControl) then
            Effects.If(Conditions.All(Conditions.IsYourTurn, Conditions.IsFirstCombatPhaseOfTurn), Effects.AddCombatPhase)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "6"
        artist = "Yumi Yaoshida"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31513afc-329c-4913-8fcd-945c39ec82b2.jpg?1783906372"
        ruling("2025-06-06", "Tifa's last ability doesn't give you any additional main phases. This means that you will move directly from the end of combat step of one combat phase to the beginning of combat step of the next one.")
        ruling("2025-06-06", "You determine the size of the bonus as the melee ability resolves. Count each opponent that you attacked with one or more creatures. It doesn't matter if the attacking creatures are still attacking or even if they are still on the battlefield. It also doesn't matter if the opponent you attacked is still in the game.")
        ruling("2025-06-06", "It doesn't matter how many creatures you attacked a player with, only that you attacked a player with at least one creature. For example, if you attack one player with Tifa and another player with five creatures, Tifa will get +2/+2 until end of turn.")
        ruling("2025-06-06", "Tifa's last ability cares about the power of each individual creature that dealt combat damage to a player, not their total power.")
        ruling("2025-06-06", "Creatures that enter the battlefield attacking were never declared as attackers, so they won't count toward melee's effect. Similarly, if a creature with melee enters the battlefield attacking, melee won't trigger.")
        ruling("2025-06-06", "Melee will trigger if the creature with melee attacks a planeswalker or battle. However, the effect counts only opponents (and not planeswalkers or battles) that you attacked with a creature when determining the bonus.")
    }
}
