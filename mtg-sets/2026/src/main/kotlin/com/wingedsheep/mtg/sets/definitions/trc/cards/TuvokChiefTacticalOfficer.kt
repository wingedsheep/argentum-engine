package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TuvokChiefTacticalOfficer = card("Tuvok, Chief Tactical Officer") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Vulcan Officer"
    power = 2
    toughness = 3
    oracleText = "Flash\n" +
        "When Tuvok enters during the declare attackers step, choose up to two target attacking creatures. " +
        "For each of them, you may reselect which player or permanent that creature is attacking. (A " +
        "creature can't attack its controller.)"

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        triggerRestriction = Conditions.IsInStep(Step.DECLARE_ATTACKERS, yoursOnly = false)
        effect = Effects.ForEachTargetOf(targets(TargetFilter(GameObjectFilter.Creature.attacking()), count = 2, optional = true),
            Effects.May(Effects.ReselectAttackDefender(EffectTarget.IterationEntity)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Flavio Greco Paglia"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9af25808-e7a9-42d6-be70-f985dfadc3c3.jpg?1793111741"
        ruling("2026-10-07", "Reselecting which player or permanent a creature is attacking doesn't cause \"whenever this creature attacks\" abilities to trigger.")
        ruling("2026-10-07", "Reselecting which player or permanent a creature is attacking ignores all requirements, restrictions, and costs associated with attacking.")
        ruling("2026-10-07", "If you reselect which player or permanent an attacking creature is attacking, that creature is still considered to have attacked the player or permanent as declared, but it is now attacking the new player or permanent.")
        ruling("2026-10-07", "If an ability targets something controlled by the \"defending player\" of an attacking creature and the defending player for that creature changes before that ability resolves, the ability won't resolve because its target has become illegal.")
    }
}
