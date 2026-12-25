package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpawnbedProtector = card("Spawnbed Protector") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Creature — Eldrazi"
    power = 6
    toughness = 8
    oracleText = "At the beginning of your end step, return up to one target Eldrazi creature card from your " +
        "graveyard to your hand. Create two 1/1 colorless Eldrazi Scion creature tokens with \"Sacrifice " +
        "this token: Add {C}.\""

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val t = target(TargetFilter.CreatureInYourGraveyard.withSubtype("Eldrazi"), optional = true)
        effect = Effects.ReturnToHandFromGraveyard(t) then Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Eldrazi", "Scion"),
            activatedAbilities = listOf(
                ActivatedAbility(
                    cost = Costs.SacrificeSelf,
                    effect = Effects.AddColorlessMana(1),
                    isManaAbility = true,
                    timing = TimingRule.ManaAbility,
                )
            ),
            imageUri = "https://cards.scryfall.io/normal/front/b/9/b999a0fe-d2d0-4367-9abb-6ce5f3764f19.jpg?1783938121",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Maxime Minard"
        flavorText = "\"They are mere vestiges of the titan's true form. Their deaths are but a brief respite.\"\n—Ugin"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf2d8dab-71f3-4da7-a4b1-ed3309a4c756.jpg?1783911428"
        ruling("2024-06-07", "You do not have to choose a target for Spawnbed Protector's ability, and if you don't, you will still create Eldrazi Scion tokens. If you do choose a target but the target Eldrazi creature card is illegal as Spawnbed Protector's ability tries to resolve, it won't resolve and none of its effects will happen. You won't create Eldrazi Scion tokens.")
    }
}
