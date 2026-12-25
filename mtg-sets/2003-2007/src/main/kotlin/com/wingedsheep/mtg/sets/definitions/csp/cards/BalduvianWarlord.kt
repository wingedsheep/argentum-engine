package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Balduvian Warlord
 *
 * False Orders with a mandatory re-block. The attacker is chosen on resolution, not targeted, among
 * those attacking the blocker's side (the only ones it could block), its original attacker included.
 */
val BalduvianWarlord = card("Balduvian Warlord") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Barbarian"
    power = 3
    toughness = 2
    oracleText = "{T}: Remove target blocking creature from combat. Creatures it was blocking that hadn't become " +
        "blocked by another creature this combat become unblocked, then it blocks an attacking creature of your " +
        "choice. Activate only during the declare blockers step."

    activatedAbility {
        cost = Costs.Tap
        restrictions = listOf(ActivationRestriction.DuringStep(Step.DECLARE_BLOCKERS))
        val creature = target(TargetFilter.BlockingCreature)
        effect = Effects.RemoveFromCombat(creature, unblockSoleBlockedAttackers = true) then
            Effects.Pipeline {
                val attackers = gather(
                    CardSource.BattlefieldMatching(GameObjectFilter.Creature.attackingDefenderOf(creature))
                )
                val chosen = chooseExactly(
                    1, attackers,
                    prompt = "Choose an attacking creature for the creature to block.",
                    useTargetingUI = true
                )
                run(Effects.BecomeBlocking(creature, chosen.asTarget))
            }
        description = "{T}: Remove target blocking creature from combat. Creatures it was blocking that hadn't " +
            "become blocked by another creature this combat become unblocked, then it blocks an attacking creature " +
            "of your choice."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3286dbd-c8b8-45cb-98e4-d572289f2c14.jpg?1783943344"
        ruling("2006-07-15", "Balduvian Warlord’s ability may be activated during any player’s turn.")
        ruling(
            "2006-07-15",
            "The targeted creature that’s removed from combat may then block the attacking creature that it was " +
                "originally blocking. If so, that creature will no longer be unblocked."
        )
        ruling(
            "2006-07-15",
            "If an attacking creature becomes unblocked this way and remains unblocked, it will deal its combat " +
                "damage to the defending player. Abilities that say “When this creature attacks and isn’t blocked” " +
                "won’t trigger."
        )
        ruling(
            "2006-07-15",
            "If the targeted creature has a “When this creature blocks” ability, it will trigger when Balduvian " +
                "Warlord’s ability resolves and the creature blocks again."
        )
        ruling(
            "2006-07-15",
            "If an attacking creature has an ability that triggers “When this creature becomes blocked,” it triggers " +
                "when a creature blocks it due to the Warlord’s ability only if it was unblocked at that point."
        )
        ruling(
            "2006-07-15",
            "If an attacking creature has a “When this creature becomes blocked by [a creature]” ability, it triggers " +
                "when a creature blocks it due to the Warlord’s ability."
        )
        ruling(
            "2006-07-15",
            "The attacking creature will become unblocked only if the targeted creature was the only one that blocked " +
                "it this combat, even if all the other creatures that were blocking it are no longer on the " +
                "battlefield or are no longer blocking it (even those removed with other Balduvian Warlords’ abilities)."
        )
    }
}
