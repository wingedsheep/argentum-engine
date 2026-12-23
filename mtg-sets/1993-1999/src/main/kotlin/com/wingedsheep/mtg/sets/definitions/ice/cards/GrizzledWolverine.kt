package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GrizzledWolverine = card("Grizzled Wolverine") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Wolverine"
    power = 2
    toughness = 2
    oracleText = "{R}: This creature gets +2/+0 until end of turn. Activate only during the declare blockers step, " +
        "only if at least one creature is blocking this creature, and only once each turn."

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(2, 0, EffectTarget.Self)
        restrictions = listOf(
            ActivationRestriction.DuringStep(Step.DECLARE_BLOCKERS),
            ActivationRestriction.OnlyIfCondition(Exists(Player.Each, Zone.BATTLEFIELD, GameObjectFilter.Creature.blockingSource())),
            ActivationRestriction.OncePerTurn
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "192"
        artist = "Cornelius Brudi"
        flavorText = "\"Before you release a Wolverine from the trap, make sure it's really dead.\"\n—Lovisa Coldeyes, Balduvian Chieftain"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95bb17b9-55c4-4cc1-83f6-75490b9a97d0.jpg?1783947488"
        ruling("2004-10-04", "It can only get +2/+0 even if more than one creature blocks it.")
    }
}
