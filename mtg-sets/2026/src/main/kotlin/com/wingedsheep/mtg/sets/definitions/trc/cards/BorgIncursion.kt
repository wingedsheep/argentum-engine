package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BorgIncursion = card("Borg Incursion") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Create two 1/1 colorless Borg artifact creature tokens, then artifact creatures you control gain " +
        "protection from the color of your choice until end of turn. (They can't be blocked, targeted, " +
        "dealt damage, enchanted, or equipped by anything of that color.)"

    spell {
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Borg"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/6/6/662d060a-719c-42bf-8bee-cf602a045ff0.jpg?1793364924"
        ) then Effects.ChooseColorThen(
            Effects.ForEachInGroup(GroupFilter(GameObjectFilter.ArtifactCreature.youControl()), Effects.GrantProtectionFromChosenColor(EffectTarget.IterationEntity))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Pierre Loyvet"
        flavorText = "Federation shields are no match for Borg transporters."
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b7eed2d-8baa-4be2-a392-e218baaedd50.jpg?1793020848"
    }
}
