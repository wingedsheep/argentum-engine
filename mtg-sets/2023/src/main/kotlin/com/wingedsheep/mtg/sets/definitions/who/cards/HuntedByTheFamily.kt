package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HuntedByTheFamily = card("Hunted by The Family") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Choose up to four target creatures you don't control. For each of them, that creature's " +
        "controller faces a villainous choice — That creature becomes a 1/1 white Human creature and loses " +
        "all abilities, or you create a token that's a copy of it."

    spell {
        targets(TargetFilter.CreatureOpponentControls, count = 4, minCount = 0)
        effect = Effects.ForEachTarget(
            Effects.VillainousChoice(listOf(
            EffectChoice("Become a 1/1 white Human", Effects.SetBasePowerAndToughness(1, 1, EffectTarget.ContextTarget(0), Duration.Permanent) then
                    Effects.SetCreatureSubtypes(setOf("Human"), EffectTarget.ContextTarget(0)) then
                    Effects.ChangeColor(EffectTarget.ContextTarget(0), setOf(Color.WHITE), Duration.Permanent) then
                    Effects.RemoveAllAbilities(EffectTarget.ContextTarget(0), Duration.Permanent)),
            EffectChoice("Allow a copy", Effects.CreateTokenCopyOfTarget(EffectTarget.ContextTarget(0)))
        ), player = EffectTarget.TargetController)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Darren Tan"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04b0a2a9-ba95-4330-a8ab-9cb530eb4257.jpg?1783914670"
        ruling("2023-10-13", "When a player faces a villainous choice, they first choose one of the two options, then all actions in the chosen option are performed.")
        ruling("2023-10-13", "A player facing a villainous choice can always choose either option, even if one or both of the options are impossible. For example, if one of the options is to sacrifice a creature, a player who controls no creatures can still choose that option.")
        ruling("2023-10-13", "If a spell or ability requires multiple players to face a villainous choice, the result is a little different from other effects in Magic. In that case, the first player in turn order makes their choice and the action for that choice is performed before the next player makes their choice. Then each of the remaining players repeat this process in turn order.")
    }
}
