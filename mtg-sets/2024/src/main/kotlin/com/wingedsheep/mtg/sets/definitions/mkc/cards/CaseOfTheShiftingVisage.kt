package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.solvedTriggeredAbility
import com.wingedsheep.sdk.dsl.toSolve
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CaseOfTheShiftingVisage = card("Case of the Shifting Visage") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Case"
    oracleText = "At the beginning of your upkeep, surveil 1.\n" +
        "To solve — There are fifteen or more cards in your graveyard. (If unsolved, solve at the " +
        "beginning of your end step.)\n" +
        "Solved — Whenever you cast a nonlegendary creature spell, copy that spell. (The copy becomes a " +
        "token.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Surveil(1)
    }

    toSolve(Conditions.CardsInGraveyardAtLeast(15))

    solvedTriggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature.nonlegendary())
        effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, mayChooseNewTargets = false)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Chris Seaman"
        imageUri = "https://cards.scryfall.io/normal/front/6/5/65463a1b-39c1-4fc8-8de2-85224de810ac.jpg?1783913049"
        ruling("2024-02-02", "“To Solve — [condition]” means “At the beginning of your end step, if [condition] and this Case is not solved, it becomes solved.”")
        ruling("2024-02-02", "If the spell that’s copied has an X whose value was determined as it was cast, the copy has the same value of X.")
        ruling("2024-02-02", "You can’t choose to pay any additional costs for a copied spell. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
        ruling("2024-02-02", "If a permanent spell is copied, it’s put onto the battlefield as a token as the spell resolves rather than putting the copy of the spell onto the battlefield. The rules that apply to a permanent spell becoming a permanent apply to a copy of a spell becoming a token.")
        ruling("2024-02-02", "Each Case has two special keyword abilities: to solve and solved.")
        ruling("2024-02-02", "The token that a resolving copy of a permanent spell becomes isn’t “created” and won’t interact with abilities that care about tokens being created, such as that of Case of the Pilfered Proof.")
        ruling("2024-02-02", "“To solve” abilities will check for their condition twice: once when the ability would trigger, and once when it resolves. If the condition isn’t true at the beginning of your end step, the ability won’t trigger at all. If the condition isn’t true when the ability resolves, the Case won’t become solved.")
        ruling("2024-02-02", "“Solved — [static ability]” means “As long as this Case is solved, [static ability].” Static abilities are written as statements, such as “Creatures you control get +1/+1” or “Instant and sorcery spells you cast cost {1} less to cast.”")
        ruling("2024-02-02", "The copy is created on the stack, so it’s not “cast.” Creating the copy won’t cause abilities that trigger when a player casts a spell to trigger.")
        ruling("2024-02-02", "Being solved is not part of a permanent’s copiable values. A permanent that becomes a copy of a solved Case is not solved. A solved Case that somehow becomes a copy of a different Case stays solved.")
        ruling("2024-02-02", "The triggered ability Case of the Shifting Visage has when it’s solved and the copy it creates will resolve before the spell that caused the ability to trigger.")
        ruling("2024-02-02", "Once a Case becomes solved, it stays solved until it leaves the battlefield.")
        ruling("2024-02-02", "Cases don’t lose their other abilities when they become solved.")
        ruling("2024-02-02", "“Solved — [Triggered ability]” means “[Triggered ability]. This ability triggers only if this Case is solved.” Triggered abilities use the word “when,” “whenever,” or “at.” They’re often written as “[Trigger condition], [effect].”")
        ruling("2024-02-02", "The meaning of “solved” differs based on what type of ability follows it. “Solved — [activated ability]” means “[Activated ability]. Activate only if this Case is solved.” Activated abilities contain a colon. They’re generally written “[Cost]: [Effect].” ")
        ruling("2024-02-02", "Any choices made when the spell resolves won’t have been made yet when it’s copied. Any such choices will be made separately when the copy resolves.")
    }
}
