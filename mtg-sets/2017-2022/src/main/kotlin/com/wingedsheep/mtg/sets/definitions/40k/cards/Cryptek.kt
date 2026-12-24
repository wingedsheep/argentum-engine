package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Cryptek = card("Cryptek") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Necron Wizard"
    power = 3
    toughness = 3
    oracleText = "{1}{B}, {T}: Choose another target artifact creature you control. When that creature dies this " +
        "turn, return it to the battlefield tapped under your control."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.Tap)
        val t = target(TargetFilter(GameObjectFilter.ArtifactCreature.youControl()).other())
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.self.dies(),
            watchedTarget = t,
            fireOnce = true,
            effect = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.TriggeringEntity, underYourControl = true, tapped = true)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33★"
        artist = "David Álvarez"
        flavorText = "There are those who draw false comparisons between the tech-magi of the Adeptus Mechanicus and the xenotechnologists of the necron race. There can be no mercy for such heretics."
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60c1f854-5826-4208-88fe-12a5dae8d18b.jpg?1783920927"
        ruling("2022-10-07", "All Cryptek's activated ability does when it resolves is set up a delayed triggered ability. If the target artifact creature isn't put into a graveyard this turn, that ability never triggers. If the targeted artifact creature is put into a graveyard this turn, that ability triggers and resolves like any other triggered ability.")
    }
}
