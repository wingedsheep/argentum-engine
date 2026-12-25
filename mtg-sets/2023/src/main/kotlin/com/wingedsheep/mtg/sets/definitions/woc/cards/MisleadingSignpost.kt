package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MisleadingSignpost = card("Misleading Signpost") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Artifact"
    oracleText = "Flash\n" +
        "When this artifact enters during the declare attackers step, you may reselect which player or " +
        "permanent target attacking creature is attacking. (It can't attack its controller or their " +
        "permanents.)\n" +
        "{T}: Add {U}."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        triggerRestriction = Conditions.IsInStep(Step.DECLARE_ATTACKERS, yoursOnly = false)
        val t = target(TargetFilter.AttackingCreature)
        effect = Effects.May(Effects.ReselectAttackDefender(t))
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Julian Kok Joon Wen"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c15dfe35-c570-4aaf-b82d-270c15464fe2.jpg?1783914988"
        ruling("2023-09-01", "Reselecting which player or permanent a creature is attacking doesn't cause \"whenever this creature attacks\" abilities to trigger.")
        ruling("2023-09-01", "You may cast Misleading Signpost outside of a declare attackers step. If Misleading Signpost enters the battlefield outside of a declare attackers step, its ability simply doesn't trigger.")
        ruling("2023-09-01", "If an ability targets something controlled by the \"defending player\" of an attacking creature and the defending player for that creature changes before that ability resolves, the ability won't resolve because its target has become illegal.")
        ruling("2023-09-01", "If you reselect which player or permanent an attacking creature is attacking, that creature is still considered to have attacked the player or permanent as declared, but it is now attacking the new player or permanent.")
        ruling("2023-09-01", "Reselecting which player or permanent a creature is attacking ignores all requirements, restrictions, and costs associated with attacking.")
    }
}
