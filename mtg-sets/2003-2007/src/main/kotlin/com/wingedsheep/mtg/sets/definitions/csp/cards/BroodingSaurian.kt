package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BroodingSaurian = card("Brooding Saurian") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Lizard"
    power = 4
    toughness = 4
    oracleText = "At the beginning of each end step, each player gains control of all nontoken permanents they own."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Permanent.nontoken()),
            Effects.GiveControl(EffectTarget.IterationEntity, EffectTarget.PlayerRef(Player.OwnerOfIterationEntity))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "106"
        artist = "rk post"
        flavorText = "\"I have been trapped in the lizard's lair for days. It seems to regard me as its child and will not let me leave.\"\n—Aevar Borg, northern guide, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/252ef807-f861-4dcf-8e52-9260301c729a.jpg?1783943332"
        ruling("2006-07-15", "If a permanent is enchanted with an Aura such as Confiscate when Brooding Saurian’s ability resolves, the enchanted permanent’s owner will regain control of it. The Aura will not be removed. The Aura will still be controlled by its owner, but its effect will be overridden.")
    }
}
