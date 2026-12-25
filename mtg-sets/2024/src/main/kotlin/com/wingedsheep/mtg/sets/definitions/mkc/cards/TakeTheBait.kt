package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ExtraPhaseAnchor
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TakeTheBait = card("Take the Bait") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Instant"
    oracleText = "Cast this spell only during combat on an opponent's turn.\n" +
        "Prevent all combat damage that would be dealt to you and planeswalkers you control this turn. " +
        "Untap all attacking creatures and goad them. After this phase, there is an additional combat phase."

    spell {
        castOnlyDuring(Phase.COMBAT)
        castOnlyIf(Conditions.IsOpponentsTurn)

        effect = Effects.PreventDamage(
            combatOnly = true, toGroup = GameObjectFilter.Planeswalker.youControl(), alsoToYou = true,
        ) then Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.attacking()),
            Effects.Untap(EffectTarget.IterationEntity) then Effects.Goad(EffectTarget.IterationEntity),
        ) then Effects.AddCombatPhaseAfter(ExtraPhaseAnchor.ThisPhase)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Johan Grenier"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97425844-dd1b-4f3c-985c-e198e8b9a16b.jpg?1783913039"
        ruling("2024-02-02", "Take the Bait doesn't give the opponent whose turn it is an additional main phase. They will move directly from the end of combat step of one combat phase to the beginning of combat step of the next one.")
        ruling("2024-02-02", "Untapping and goading the attacking creatures won't remove them from combat, even if they're attacking you.")
    }
}
