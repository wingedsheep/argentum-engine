package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.afterlifeAbility
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AfterlifeInsurance = card("Afterlife Insurance") {
    manaCost = "{1}{W/B}"
    colorIdentity = "BW"
    typeLine = "Instant"
    oracleText = "Creatures you control gain afterlife 1 until end of turn. Draw a card. (When a creature with afterlife 1 dies, create a 1/1 white and black Spirit creature token with flying.)"

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.GrantTriggeredAbility(afterlifeAbility(1), EffectTarget.IterationEntity)
        ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "Elizabeth Peiró"
        flavorText = "As far as the Orzhov Syndicate is concerned, it is the height of irresponsibility not to have a plan for your own ghost."
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2fa47810-ba83-4a6e-9940-7315ee7e44a5.jpg?1783912578"
        ruling("2024-02-02", "Because blockers are chosen all at once, you can't block with a creature with afterlife, wait for it to die, then block with the resulting Spirit tokens.")
    }
}
