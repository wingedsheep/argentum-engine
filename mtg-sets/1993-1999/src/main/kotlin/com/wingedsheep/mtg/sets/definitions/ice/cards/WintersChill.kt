package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WintersChill = card("Winter's Chill") {
    manaCost = "{X}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Cast this spell only during combat before blockers are declared.\n" +
        "X can't be greater than the number of snow lands you control.\n" +
        "Choose X target attacking creatures. For each of those creatures, its controller may pay {1} or " +
        "{2}. If that player doesn't, destroy that creature at end of combat. If that player pays only " +
        "{1}, prevent all combat damage that would be dealt to and dealt by that creature this combat."

    spell {
        castOnlyIf(Conditions.IsInStep(Step.BEGIN_COMBAT, Step.DECLARE_ATTACKERS, yoursOnly = false))
        xMaximum = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.snow()).count()
        targets(TargetFilter.AttackingCreature, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(
            Effects.PayOrSuffer(
                cost = Costs.pay.Mana("{2}"),
                consequenceDescription = "choose whether to pay only {1} (it then deals and is dealt no combat " +
                    "damage) or have it destroyed at end of combat",
                player = EffectTarget.TargetController,
                suffer = Effects.PayOrSuffer(
                    cost = Costs.pay.Mana("{1}"),
                    consequenceDescription = "have this creature destroyed at end of combat",
                    player = EffectTarget.TargetController,
                    suffer = Effects.CreateDelayedTrigger(
                        step = Step.END_COMBAT,
                        effect = Effects.Destroy(EffectTarget.ContextTarget(0))
                    ),
                    onPaid = Effects.PreventDamage(
                        target = EffectTarget.ContextTarget(0),
                        direction = PreventionDirection.Both,
                        combatOnly = true,
                        duration = Duration.EndOfCombat
                    )
                )
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "107"
        artist = "Edward P. Beard, Jr."
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a779aca7-ff2c-48d8-9484-6ad04b2c6bcb.jpg?1783947507"
        ruling("2013-09-20", "If a turn has multiple combat phases, this spell can be cast during any of them as long as it’s before the beginning of that phase’s Declare Blockers Step.")
        ruling("2004-10-04", "The payments are made when the spell resolves. The three options are: pay {2} to let creature act as normal, pay {1} to have creature neither deal or receive damage, or pay nothing and the creature does deal and receive damage but it will be destroyed at end of combat.")
    }
}
