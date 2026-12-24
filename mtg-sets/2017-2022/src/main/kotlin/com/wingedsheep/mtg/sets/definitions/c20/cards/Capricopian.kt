package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.AttackAssignment
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Capricopian = card("Capricopian") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Goat Hydra"
    power = 0
    toughness = 0
    oracleText = "This creature enters with X +1/+1 counters on it.\n" +
        "{2}: Put a +1/+1 counter on this creature, then you may reselect which player this creature is " +
        "attacking. Only the player this creature is attacking may activate this ability and only during " +
        "the declare attackers step. (It can't attack its controller.)"

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.castX()))

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.May(
            Effects.ReselectAttackDefender(EffectTarget.Self, AttackAssignment.RESELECT_PLAYER),
            prompt = "Reselect the player this creature is attacking?",
        )
        restrictions = listOf(
            ActivationRestriction.AnyPlayerMay,
            ActivationRestriction.DuringStep(Step.DECLARE_ATTACKERS),
            ActivationRestriction.OnlyIfCondition(Conditions.SourceMatches(GameObjectFilter.Creature.attackingPlayer(EffectTarget.Controller))),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Nicholas Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b81f82a-f004-44f3-9dad-1675941fe57b.jpg?1783931211"
        ruling("2020-04-17", "If you reselect which player an attacking creature is attacking, that creature is still considered to have attacked the player as declared, but it is now attacking the new player.")
        ruling("2020-04-17", "The player Capricopian is attacking can’t reselect it to attack a planeswalker instead. If Capricopian is attacking a planeswalker, no player may activate its last ability.")
        ruling("2020-04-17", "Reselecting which player a creature is attacking doesn’t cause “whenever this creature attacks” abilities to trigger.")
        ruling("2020-04-17", "Reselecting which player a creature is attacking ignores all requirements, restrictions, and costs associated with attacking.")
        ruling("2020-04-17", "The player Capricopian becomes attacking may activate its ability, perhaps sending Capricopian right back towards its original destination.")
    }
}
