package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Tattermunge Witch
 * {1}{R/G}
 * Creature — Goblin Shaman
 * 2/1
 *
 * {R}{G}: Each blocked creature gets +1/+0 and gains trample until end of turn.
 *
 * "Each blocked creature" is every blocked attacker, whoever controls it.
 */
val TattermungeWitch = card("Tattermunge Witch") {
    manaCost = "{1}{R/G}"
    typeLine = "Creature — Goblin Shaman"
    power = 2
    toughness = 1
    oracleText = "{R}{G}: Each blocked creature gets +1/+0 and gains trample until end of turn."

    activatedAbility {
        cost = Costs.Mana("{R}{G}")
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.blocked()),
            Effects.ModifyStats(1, 0, EffectTarget.IterationEntity) then
                Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "220"
        artist = "Warren Mahy"
        flavorText = "The Tattermunge gang has no words for the spell that whips their instinctual rage into a frenzy. They only know they like it."
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4ee564d-d663-4ed7-afbd-713e90ba5c50.jpg?1783942719"
    }
}
