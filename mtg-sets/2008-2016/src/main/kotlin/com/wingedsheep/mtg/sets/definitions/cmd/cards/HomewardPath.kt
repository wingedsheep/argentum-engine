package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HomewardPath = card("Homeward Path") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{T}: Each player gains control of all creatures they own."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }
    activatedAbility {
        cost = Costs.Tap
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures,
            Effects.GiveControl(
                EffectTarget.IterationEntity,
                EffectTarget.PlayerRef(Player.OwnerOf("that creature", EffectTarget.IterationEntity))
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "277"
        artist = "Tomasz Jedruszek"
        flavorText = "\"Let your heels point you home.\"\n—Ancient blessing"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5fb67ed-f4ea-47d6-876a-2ad6a3fc9a18.jpg?1783941146"
        ruling("2011-09-22", "The owner of a card is the player who started the game with that card in their deck.")
        ruling("2011-09-22", "The owner of a token is the player under whose control the token was put onto the battlefield.")
    }
}
