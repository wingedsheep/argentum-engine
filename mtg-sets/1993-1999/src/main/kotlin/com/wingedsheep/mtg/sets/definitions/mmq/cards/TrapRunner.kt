package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TrapRunner = card("Trap Runner") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 3
    oracleText = "{T}: Target unblocked attacking creature becomes blocked. Activate only during combat after " +
        "blockers are declared. (This ability works on creatures that can't be blocked.)"

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.AttackingCreature.unblocked())
        effect = Effects.BecomeBlocked(t)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.IsInStep(Step.DECLARE_BLOCKERS, Step.FIRST_STRIKE_COMBAT_DAMAGE, Step.COMBAT_DAMAGE, Step.END_COMBAT, yoursOnly = false)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "55"
        artist = "Ron Spencer"
        flavorText = "\"How could I catch her when the trees conspired to stop me?\""
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eba97681-1d1f-4ab6-a21b-fbbbe63a1c74.jpg?1783945972"
        ruling("2013-09-20", "If a turn has multiple combat phases, the ability can be activated during any of them as long as it’s after the beginning of that phase’s Declare Blockers Step.")
        ruling("2004-10-04", "If the ability is used on a creature with Trample, the damage still comes through.")
        ruling("2004-10-04", "This ability will trigger any creature’s “whenever this becomes blocked” ability.")
    }
}
