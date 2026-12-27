package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KharashaFoothills = card("Kharasha Foothills") {
    colorIdentity = ""
    typeLine = "Plane — Mongseng"
    oracleText = "Whenever a creature you control attacks a player, for each other opponent, you may create a token that's a copy of that creature, tapped and attacking that opponent. Exile those tokens at the beginning of the next end step.\nWhenever chaos ensues, you may sacrifice any number of creatures. If you do, Kharasha Foothills deals that much damage to target creature."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks(setOf(AttackPredicate.DefenderIsPlayer))
        val controller = EffectTarget.PlayerRef(Player.ControllerOfSource)
        effect = Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.If(
                Conditions.Not(Conditions.PlayerIs(Player.You, Player.DefendingPlayer)),
                Effects.May(
                    Effects.CreateTokenCopyOfTarget(
                        target = EffectTarget.TriggeringEntity,
                        tapped = true,
                        attacking = true,
                        attackedPlayer = EffectTarget.PlayerRef(Player.You),
                        controller = controller,
                        exileAtStep = Step.END
                    ),
                    decisionMaker = controller,
                    prompt = "Create a token copy attacking this opponent?"
                )
            )
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val creature = target(TargetFilter.Creature)
        effect = Effects.SacrificeAnyNumber(GameObjectFilter.Creature) then
            Effects.DealDamage(DynamicAmounts.permanentsSacrificedThisWay(), creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "149"
        artist = "Trevor Claxton"
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f9724517-9e6b-4cb3-a3f7-ea8706f49fe9.jpg?1783917216"
        ruling("2012-06-01", "You choose the target of the chaos ability as you put that ability on the stack. You don't sacrifice any creatures until that ability resolves.")
        ruling("2012-06-01", "As each token is created, it checks the printed values of the creature it's copying, as well as any copy effects that have been applied to it.")
        ruling("2012-06-01", "The copiable values of each token's characteristics are the same as the copiable values of the characteristics of the creature it's copying.")
        ruling("2012-06-01", "The first ability doesn't trigger when a creature attacks a planeswalker, and the token copies can't be put onto the battlefield attacking a planeswalker.")
    }
}
