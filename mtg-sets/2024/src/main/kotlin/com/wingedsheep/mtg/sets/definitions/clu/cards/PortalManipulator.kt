package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PortalManipulator = card("Portal Manipulator") {
    manaCost = "{2}{W/U}{W/U}"
    colorIdentity = "UW"
    typeLine = "Creature — Human Wizard"
    power = 3
    toughness = 2
    oracleText = "Flash\n" +
        "When this creature enters during the declare attackers step, choose target player and any number of target attacking creatures their opponents control. Those creatures are now attacking that player."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        triggerRestriction = Conditions.IsInStep(Step.DECLARE_ATTACKERS, yoursOnly = false)
        val player = target(Targets.Player)
        val attackers = targets(
            TargetFilter(GameObjectFilter.Creature.attacking().opponentOfTargetPlayerControls(player)),
            unlimited = true, optional = true
        )
        effect = Effects.ForEachTargetOf(
            attackers,
            Effects.ReselectAttackDefender(EffectTarget.IterationEntity, defender = player)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Miranda Meeks"
        flavorText = "\"The next punch you throw hits the back of your own head.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a17c0eb0-86b0-471f-bd54-7b3c36e5833f.jpg?1783912571"
        ruling("2024-02-02", "Portal Manipulator's triggered ability doesn't cause \"whenever this creature attacks\" abilities to trigger.")
        ruling("2024-02-02", "If an ability targets something controlled by the \"defending player\" of an attacking creature and the defending player for that creature changes before that ability resolves, the ability won't resolve because its target has become illegal.")
        ruling("2024-02-02", "Once Portal Manipulator's triggered ability resolves, the target attacking creatures are still considered to have attacked the player, planeswalker, or battle they were initially declared as attacking, but they are now attacking the target player.")
        ruling("2024-02-02", "Portal Manipulator's triggered ability ignores all requirements, restrictions, and costs associated with attacking.")
        ruling("2024-02-02", "You may cast Portal Manipulator outside of a declare attackers step. If Portal Manipulator enters the battlefield outside of a declare attackers step, its ability simply doesn't trigger.")
    }
}
