package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkySwallower = card("Sky Swallower") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Leviathan"
    power = 8
    toughness = 8
    oracleText = "Flying\n" +
        "When this creature enters, target opponent gains control of all other permanents you control."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val opponent = target(Targets.Opponent)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Permanent.youControl(), excludeSelf = true),
            Effects.GiveControl(EffectTarget.IterationEntity, opponent),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "rk post"
        flavorText = "Would you trade the world for such a pet?"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05189964-5ad0-48b7-a3af-67c7f46fe89e.jpg"
        ruling("2006-02-01", "Auras your opponent gains control of won't move from where they are.")
        ruling("2006-02-01", "The permanents don't return to your control when Sky Swallower leaves the battlefield.")
    }
}
