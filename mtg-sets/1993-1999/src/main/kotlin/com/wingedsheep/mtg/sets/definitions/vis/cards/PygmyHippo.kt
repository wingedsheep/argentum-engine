package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerStepScope
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PygmyHippo = card("Pygmy Hippo") {
    manaCost = "{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Hippo"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature attacks and isn't blocked, you may have defending player activate a mana " +
        "ability of each land they control and lose all unspent mana. If you do, this creature assigns no " +
        "combat damage this turn and at the beginning of your next main phase this turn, you add an amount " +
        "of {C} equal to the amount of mana that player lost this way."

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        effect = Effects.May(
            Effects.Pipeline {
                val lands = gather(CardSource.ControlledPermanents(Player.DefendingPlayer, GameObjectFilter.Land))
                run(Effects.ForEachInCollection(lands, Effects.ActivateManaAbility(EffectTarget.IterationEntity)))
                val lost = runStoringNumber {
                    Effects.LoseUnspentMana(EffectTarget.PlayerRef(Player.DefendingPlayer), storeAmountAs = it)
                }
                run(Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self))
                run(Effects.CreateDelayedTrigger(
                    step = Step.POSTCOMBAT_MAIN,
                    stepScope = DelayedTriggerStepScope.ANY_MAIN_PHASE,
                    timing = DelayedTriggerTiming.THIS_TURN_ONLY,
                    fireOnPlayer = EffectTarget.PlayerRef(Player.You),
                    effect = Effects.AddColorlessMana(lost.amount)
                ))
            },
            descriptionOverride = "have the defending player activate their lands and lose unspent mana " +
                "instead of assigning combat damage, then add that much {C} during your next main phase this turn"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "133"
        artist = "Steve White"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e3f6220-6ead-46b4-8663-57609ef5a12e.jpg?1783946978"
        ruling("2013-04-15", "A mana ability is an ability that (1) isn't a loyalty ability, (2) doesn't target, and (3) could add mana when it resolves.")
        ruling("2013-04-15", "An ability that triggers when something \"attacks and isn't blocked\" triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
    }
}
