package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NoctisHeirApparent = card("Noctis, Heir Apparent") {
    manaCost = "{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Human Noble"
    power = 2
    toughness = 3
    oracleText = "Whenever a creature you control enters during combat, you may attach target Equipment you control " +
        "to target creature you control.\n" +
        "Warp-Strike — {3}: Exile Noctis. Return it to the battlefield under its owner's control tapped " +
        "and attacking at the beginning of that player's next declare attackers step. It can't be blocked " +
        "that combat."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
        triggerRestriction = Conditions.IsInPhase(Phase.COMBAT, yoursOnly = false)
        val first = target(TargetFilter(GameObjectFilter.Artifact.youControl().withSubtype("Equipment")))
        val second = target(TargetFilter.CreatureYouControl)
        effect = Effects.May(Effects.AttachTargetEquipmentToCreature(first, second))
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.Pipeline {
            val card = gather(CardSource.Entity(EffectTarget.Self))
            exile(card)
            run(Effects.CreateDelayedTrigger(
                step = Step.DECLARE_ATTACKERS,
                fireOnPlayer = EffectTarget.PlayerRef(Player.OwnerOfSource),
                carry = listOf(card),
                effect = Effects.Move(card.asTarget, Zone.BATTLEFIELD, ZonePlacement.TappedAndAttacking, fromZone = Zone.EXILE) then
                    Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, card.asTarget, Duration.EndOfCombat)
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "460"
        artist = "Winona Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8c69ad3-e999-4beb-85f5-527a00f482da.jpg?1783904650"
        ruling("2025-10-02", "If Noctis is exiled with its last ability, it will return during its owner's next declare attackers step after that player has finished declaring attackers. It will return even if its owner declares no attackers.")
    }
}
