package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WinterSky = card("Winter Sky") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Flip a coin. If you win the flip, Winter Sky deals 1 damage to each creature and each player. If " +
        "you lose the flip, each player draws a card."

    spell {
        effect = Effects.FlipCoin(
            wonEffect = Effects.ForEachInGroup(
                GroupFilter.AllCreatures,
                Effects.DealDamage(1, EffectTarget.IterationEntity)
            ) then Effects.ForEachPlayer(Player.Each, Effects.DealDamage(1, EffectTarget.Controller)),
            lostEffect = Effects.ForEachPlayer(Player.ActivePlayerFirst, Effects.DrawCards(1))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Mike Kimble"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af1035f3-3027-4a41-834c-55222b13c2bc.jpg?1783947282"
    }
}
