package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PlagueReaver = card("Plague Reaver") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Beast"
    power = 6
    toughness = 5
    oracleText = "At the beginning of your end step, sacrifice each other creature you control.\n" +
        "Discard two cards, Sacrifice this creature: Choose target opponent. Return this creature to the " +
        "battlefield under that player's control at the beginning of their next upkeep."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.SacrificeAll(GameObjectFilter.Creature.youControl().notSourceItself())
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Discard(count = 2), Costs.SacrificeSelf)
        val t = target(Targets.Opponent)
        effect = Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            fireOnPlayer = t,
            effect = Effects.Move(
                EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD,
                controllerOverride = EffectTarget.PlayerRef(Player.ActivePlayer),
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Nicholas Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/230b9bc8-29c8-49cb-b4f5-1aceeda8bf45.jpg?1783928829"
        ruling("2020-11-10", "If the chosen opponent leaves the game after the activated ability resolves but before the delayed triggered ability returns Plague Reaver to the battlefield, Plague Reaver stays in the graveyard.")
        ruling("2020-11-10", "If Plague Reaver is put onto the battlefield under the control of someone other than its owner, and that player leaves the game, Plague Reaver is exiled.")
    }
}
