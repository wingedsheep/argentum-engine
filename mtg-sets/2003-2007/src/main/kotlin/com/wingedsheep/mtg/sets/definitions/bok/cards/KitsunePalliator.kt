package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KitsunePalliator = card("Kitsune Palliator") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Fox Cleric"
    power = 0
    toughness = 2
    oracleText = "{T}: Prevent the next 1 damage that would be dealt to each creature and each player this turn."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures,
            Effects.PreventNextDamage(1, EffectTarget.IterationEntity)
        ) then Effects.ForEachPlayer(Player.Each, Effects.PreventNextDamage(1, EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "14"
        artist = "Dave Dorman"
        flavorText = "\"Who am I to judge who is deserving and who is not? That is a question for lords, not healers.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb981f8b-4f03-4fd2-a255-b10635958bfd.jpg?1783944213"
        ruling("2005-02-01", "Kitsune Palliator's ability creates prevention shields for every creature and player when it resolves. It doesn't affect creatures that enter (or become creatures) later.")
    }
}
