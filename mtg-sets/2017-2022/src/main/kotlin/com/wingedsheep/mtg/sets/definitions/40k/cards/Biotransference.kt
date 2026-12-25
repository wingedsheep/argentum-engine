package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Biotransference = card("Biotransference") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Creatures you control are artifacts in addition to their other types. The same is true for " +
        "creature spells you control and creature cards you own that aren't on the battlefield.\n" +
        "Whenever you cast an artifact spell, you lose 1 life and create a 2/2 black Necron Warrior " +
        "artifact creature token."

    staticAbility {
        ability = GrantCardType(
            cardType = "ARTIFACT", filter = GroupFilter.AllCreaturesYouControl,
            includeControlledSpells = true, includeOwnedCardsOutsideBattlefield = true
        )
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Artifact)
        effect = Effects.LoseLife(1, EffectTarget.Controller) then Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Necron", "Warrior"),
            colors = setOf(Color.BLACK),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/0/b/0b7f1064-04aa-4b32-adc5-f7733e056287.jpg?1783920661"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30★"
        artist = "Anthony Devine"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/1789c4ad-c258-469a-b875-f2d48976401d.jpg?1783920931"
        ruling("2022-10-07", "Replacement effects that modify artifacts as they enter the battlefield will apply after you apply Biotransference's effect. For example, if you control a Biotransference and there is an effect that says artifacts enter the battlefield tapped, creatures you control will enter the battlefield tapped.")
    }
}
