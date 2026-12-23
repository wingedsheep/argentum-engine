package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArcumsWhistle = card("Arcum's Whistle") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Choose target non-Wall creature the active player has controlled continuously since the " +
        "beginning of the turn. That player may pay {X}, where X is that creature's mana value. If they " +
        "don't pay, the creature attacks this turn if able, and at the beginning of the next end step, " +
        "destroy it if it didn't attack this turn. Activate only before attackers are declared."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val eligible = GameObjectFilter.Creature.notSubtype(Subtype.WALL).controlledByActivePlayer().controlledSinceTurnBegan()
        val creature = target(TargetFilter(eligible))
        val forceAttack = Effects.MarkMustAttackThisTurn(creature) then Effects.CreateDelayedTrigger(
            step = Step.END,
            watchedTarget = creature,
            effect = Effects.If(
                Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Any.didntAttackThisTurn()),
                then = Effects.Destroy(EffectTarget.TriggeringEntity)
            )
        )
        effect = Effects.MayPay(
            cost = Effects.PayDynamicMana(DynamicAmounts.manaValueOf(creature), payer = Player.ActivePlayer),
            decisionMaker = EffectTarget.PlayerRef(Player.ActivePlayer),
            then = Effects.Nothing,
            otherwise = forceAttack
        )
        restrictions = listOf(ActivationRestriction.BeforeStep(Step.DECLARE_ATTACKERS))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "311"
        artist = "Quinton Hoover"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73c07c87-0e44-4a5a-92b7-728350cd02de.jpg?1783947461"
        ruling("2013-09-20", "If a turn has multiple combat phases, the ability can only be activated before the beginning of the declare attackers step of the first combat phase in that turn.")
    }
}
