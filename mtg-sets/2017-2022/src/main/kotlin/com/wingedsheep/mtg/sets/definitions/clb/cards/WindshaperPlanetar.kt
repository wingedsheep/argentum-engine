package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WindshaperPlanetar = card("Windshaper Planetar") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 4
    toughness = 4
    oracleText = "Flash\n" +
        "Flying\n" +
        "When this creature enters during the declare attackers step, for each attacking creature, you may " +
        "reselect which player or permanent that creature is attacking. (It can't attack its controller or " +
        "their permanents.)"

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        triggerRestriction = Conditions.IsInStep(Step.DECLARE_ATTACKERS, yoursOnly = false)
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.attacking()), Effects.May(Effects.ReselectAttackDefender(EffectTarget.IterationEntity)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Ben Hill"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2ecf2f5-6d8b-4321-9aa1-d84c291a5c20.jpg?1783922798"
        ruling("2022-06-10", "Reselecting which player or planeswalker a creature is attacking ignores all requirements, restrictions, and costs associated with attacking.")
        ruling("2022-06-10", "If you reselect which player or planeswalker an attacking creature is attacking, that creature is still considered to have attacked the player or planeswalker as declared, but it is now attacking the new player or planeswalker.")
        ruling("2022-06-10", "You may cast Windshaper Planetar outside of a declare attackers step. If Windshaper Planetar enters the battlefield outside of a declare attackers step, its ability simply doesn't trigger.")
        ruling("2022-06-10", "Reselecting which player or planeswalker a creature is attacking doesn't cause “whenever this creature attacks” abilities to trigger.")
        ruling("2022-06-10", "If an ability targets something controlled by the “defending player” of an attacking creature and the defending player for that creature changes before that ability resolves, the ability won't resolve because its target has become illegal.")
    }
}
