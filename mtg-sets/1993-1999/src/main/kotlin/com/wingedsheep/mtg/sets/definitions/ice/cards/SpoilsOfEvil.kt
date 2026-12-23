package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SpoilsOfEvil = card("Spoils of Evil") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "For each artifact or creature card in target opponent's graveyard, add {C} and you gain 1 life."

    spell {
        val opponent = target(Targets.Opponent)
        val count = DynamicAmounts.count(opponent.asPlayer, Zone.GRAVEYARD, GameObjectFilter.Artifact or GameObjectFilter.Creature)
        effect = Effects.AddColorlessMana(count) then Effects.GainLife(count)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "163"
        artist = "Quinton Hoover"
        flavorText = "\"Virtue has its rewards, as does its opposite.\"\n—Lim-Dûl, the Necromancer"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd368eb6-72f0-42d4-afa5-3daa7de949ff.jpg?1783947494"
        ruling("2004-10-04", "The text “for each artifact or creature” means the sum of cards which are either creature and/or artifact. Artifact creatures are not double counted.")
    }
}
