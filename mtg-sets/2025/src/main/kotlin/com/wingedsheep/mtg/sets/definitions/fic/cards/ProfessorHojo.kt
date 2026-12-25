package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbilityReach
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReduceActivatedAbilityCost
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ProfessorHojo = card("Professor Hojo") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Scientist"
    power = 2
    toughness = 2
    oracleText = "The first activated ability you activate during your turn that targets a creature you control " +
        "costs {2} less to activate.\n" +
        "Whenever one or more creatures you control become the target of an activated ability, draw a " +
        "card. This ability triggers only once each turn."

    staticAbility {
        ability = ReduceActivatedAbilityCost(
            filter = GroupFilter(GameObjectFilter.Any),
            amount = DynamicAmounts.fixed(2),
            reach = ActivatedAbilityReach.ACTIVATED_BY_YOU,
            targeting = GroupFilter.AllCreaturesYouControl,
            firstEachTurn = true
        )
        condition = Conditions.IsYourTurn
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.activatesAbility(targeting = Recipient.CreatureYouControl)
        oncePerTurn = true
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Danciao"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/107ffe2e-47eb-43de-bc9e-c68013b62912.jpg?1783906351"
        ruling("2025-06-06", "Professor Hojo's last ability resolves before the activated ability that caused it to trigger. It resolves even if that activated ability is countered or otherwise leaves the stack.")
        ruling("2025-06-06", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keyword abilities (such as equip) are activated abilities and will have a colon in their reminder text.")
        ruling("2025-06-06", "Professor Hojo's first ability reduces only the amount of generic mana in the first activated ability you activate during your turn that targets a creature. For example, it will reduce an activation cost of {2} to {0}, but it will have no effect on an activation cost of {G}.")
    }
}
