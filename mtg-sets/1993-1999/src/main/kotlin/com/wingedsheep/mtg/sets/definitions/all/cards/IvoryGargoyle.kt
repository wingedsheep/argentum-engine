package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IvoryGargoyle = card("Ivory Gargoyle") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Gargoyle"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature dies, return it to the battlefield under its owner's control at the beginning " +
        "of the next end step and you skip your next draw step.\n" +
        "{4}{W}: Exile this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
        ) then Effects.SkipNextStepOrPhase(TurnPart.DRAW_STEP, EffectTarget.Controller)
        description = "When this creature dies, return it to the battlefield under its owner's " +
            "control at the beginning of the next end step and you skip your next draw step."
    }

    activatedAbility {
        cost = Costs.Mana("{4}{W}")
        effect = Effects.Exile(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Quinton Hoover"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/365820e4-7b43-423b-98ce-f383eb4d2a96.jpg?1783947203"
        ruling("2008-10-01", "The player who controlled Ivory Gargoyle when it was put into a graveyard will skip their next draw step even if Ivory Gargoyle is returned to the battlefield under a different player’s control (because it’s owned by someone else) or isn’t returned to the battlefield at all (because it left the graveyard before the end of the turn, for example).")
        ruling("2008-10-01", "The second ability can be activated only if Ivory Gargoyle is on the battlefield.")
    }
}
