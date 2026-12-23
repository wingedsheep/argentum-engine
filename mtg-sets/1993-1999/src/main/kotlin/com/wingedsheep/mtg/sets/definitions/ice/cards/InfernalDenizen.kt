package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val InfernalDenizen = card("Infernal Denizen") {
    manaCost = "{7}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 5
    toughness = 7
    oracleText = "At the beginning of your upkeep, sacrifice two Swamps. If you can't, tap this creature, and an " +
        "opponent may gain control of a creature you control of their choice for as long as this creature " +
        "remains on the battlefield.\n" +
        "{T}: Gain control of target creature for as long as this creature remains on the battlefield."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val swamps = GameObjectFilter.Land.withSubtype(Subtype.SWAMP)
        val opponent = EffectTarget.PlayerRef(Player.ChosenOpponent)
        effect = Effects.If(
            condition = Conditions.YouControlAtLeast(2, swamps),
            then = Effects.SacrificeOwn(swamps, count = 2),
            otherwise = Effects.SacrificeOwn(swamps, count = 2) then Effects.Tap(EffectTarget.Self) then
                Effects.ChooseOpponent() then Effects.Pipeline {
                    val creatures = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Creature))
                    val chosen = chooseUpTo(
                        1, creatures, chooser = Chooser.ChosenOpponent, useTargetingUI = true,
                        prompt = "You may choose a creature to gain control of while Infernal Denizen remains on the battlefield."
                    )
                    ifNotEmpty(chosen) {
                        run(Effects.GiveControl(chosen.asTarget, opponent, Duration.WhileSourceOnBattlefield()))
                    }
                }
        )
    }

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.GainControl(creature, Duration.WhileSourceOnBattlefield())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "136"
        artist = "Drew Tucker"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b63ac9a6-aaa5-4659-97d1-c5f6b0d5ccfe.jpg?1783947501"
        ruling("2004-10-04", "You must sacrifice the Swamps if you can. You can’t choose not to pay if you have them.")
        ruling("2004-10-04", "You should always have one creature for your opponent to take (i.e. the Denizen). If by chance you have no creature for your opponent to take, then they don’t get one. Remember that taking a creature is optional so your opponent is not forced to take the Denizen.")
    }
}
